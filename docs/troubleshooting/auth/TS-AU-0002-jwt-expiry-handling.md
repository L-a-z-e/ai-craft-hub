# TS-AU-0002: JWT Expiry / Refresh Failure

**Severity:** medium | **Frequency:** high | **Category:** Authentication

## Summary

Users experience unexpected logouts or 401 errors due to JWT access token expiration
combined with refresh token failures. This manifests as intermittent authentication failures,
especially during long sessions or after periods of inactivity.

**Error patterns:**
```
HTTP 401 Unauthorized — "Access token expired"
HTTP 401 Unauthorized — "Refresh token is invalid or expired"
Frontend: "AxiosError: Request failed with status code 401"
```

## Triage & Severity

### Symptoms
- Users are logged out unexpectedly during active sessions
- 401 errors spike in monitoring after access token TTL elapses
- Frontend console shows 401 on API calls, followed by failed refresh attempts
- Mobile users report more frequent logouts than web users

### Impact
- **Service:** Users must re-authenticate; degraded UX but no data loss
- **Data:** In-progress form data may be lost if frontend doesn't handle token refresh gracefully

### Root Cause Analysis
1. **Access token expired, refresh token also expired** — Token TTLs are too short
2. **Refresh token rotation failed** — Race condition when multiple tabs/requests try to refresh simultaneously
3. **Refresh token reuse detected** — Token rotation invalidated a reused token (security feature, but causes logout)
4. **Clock skew** — Server and client clocks differ, causing premature expiration
5. **Token not stored correctly** — Frontend loses token on page reload (in-memory only)

### Diagnostic Commands
```bash
# Check JWT configuration
grep -r "jwt\|token.*expir\|refresh" \
  server/src/main/resources/application*.yml | grep -v "#"

# Decode a JWT to check expiration (paste token)
echo "PASTE_TOKEN_HERE" | cut -d. -f2 | base64 -d 2>/dev/null | python3 -m json.tool

# Check refresh token failure rate in logs
grep -c "refresh.*fail\|invalid.*refresh\|expired.*refresh" server/logs/app.log

# Check token-related 401 responses
grep "401\|Unauthorized" server/logs/app.log | tail -20
```

## Mitigation

### Step 1: Review and adjust token TTLs

```yaml
# server/src/main/resources/application.yml
app:
  jwt:
    access-token-expiration: 30m    # Was: 15m (too short)
    refresh-token-expiration: 7d    # Was: 1d (too short for mobile)
    refresh-token-rotation: true
    refresh-token-reuse-window: 10s # Grace period for concurrent requests
```

Recommended TTLs:
| Token Type | Web | Mobile |
|------------|-----|--------|
| Access Token | 15-30 min | 30-60 min |
| Refresh Token | 7 days | 30 days |

### Step 2: Implement silent refresh on the frontend

```typescript
// apps/web/lib/api/interceptors.ts
let isRefreshing = false;
let failedQueue: Array<{ resolve: Function; reject: Function }> = [];

apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;

    if (error.response?.status === 401 && !originalRequest._retry) {
      if (isRefreshing) {
        // Queue the request while refresh is in progress
        return new Promise((resolve, reject) => {
          failedQueue.push({ resolve, reject });
        }).then((token) => {
          originalRequest.headers.Authorization = `Bearer ${token}`;
          return apiClient(originalRequest);
        });
      }

      originalRequest._retry = true;
      isRefreshing = true;

      try {
        const { accessToken } = await refreshTokenAPI();
        apiClient.defaults.headers.common.Authorization = `Bearer ${accessToken}`;
        failedQueue.forEach(({ resolve }) => resolve(accessToken));
        failedQueue = [];
        return apiClient(originalRequest);
      } catch (refreshError) {
        failedQueue.forEach(({ reject }) => reject(refreshError));
        failedQueue = [];
        // Redirect to login
        window.location.href = '/login?reason=session_expired';
        return Promise.reject(refreshError);
      } finally {
        isRefreshing = false;
      }
    }

    return Promise.reject(error);
  }
);
```

### Step 3: Handle refresh token rotation race conditions (backend)

```kotlin
// Allow a short reuse window for concurrent requests
@Transactional
fun refreshAccessToken(refreshToken: String): TokenPair {
    val storedToken = refreshTokenRepository.findByToken(refreshToken)
        ?: throw InvalidTokenException("Refresh token not found")

    if (storedToken.isExpired()) {
        throw InvalidTokenException("Refresh token expired")
    }

    // Grace period: allow reuse within 10 seconds of rotation
    if (storedToken.isRotated() && storedToken.rotatedAt.isAfter(Instant.now().minusSeconds(10))) {
        return storedToken.lastIssuedTokenPair
    }

    val newTokenPair = tokenService.generateTokenPair(storedToken.userId)
    storedToken.rotate(newTokenPair.refreshToken)
    refreshTokenRepository.save(storedToken)

    return newTokenPair
}
```

## Validation

```bash
# 1. Verify token configuration
cd server && ./gradlew test --tests "*JwtToken*"

# 2. Test refresh flow manually
# Get tokens
ACCESS=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"test1234"}' | jq -r '.accessToken')

REFRESH=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"test1234"}' | jq -r '.refreshToken')

# Use refresh token
curl -s -X POST http://localhost:8080/api/auth/refresh \
  -H "Content-Type: application/json" \
  -d "{\"refreshToken\":\"$REFRESH\"}" | jq .

# 3. Test concurrent refresh (race condition)
for i in {1..5}; do
  curl -s -X POST http://localhost:8080/api/auth/refresh \
    -H "Content-Type: application/json" \
    -d "{\"refreshToken\":\"$REFRESH\"}" &
done
wait

# 4. Frontend test
cd apps/web && npm run test -- --grep "token refresh"
```

## Remediation

### Prevention
- **Monitoring:** Alert on refresh token failure rate > 5% over 5 minutes
- **Token storage (web):**
  - Access token: in-memory (Zustand store)
  - Refresh token: `httpOnly` secure cookie (not localStorage)
- **Token storage (mobile):**
  - Access token: in-memory
  - Refresh token: SecureStore (Expo)
- **Proactive refresh:** Refresh access token when 80% of TTL has elapsed, not after expiration
  ```typescript
  // Schedule refresh before expiration
  const expiresIn = decoded.exp * 1000 - Date.now();
  setTimeout(silentRefresh, expiresIn * 0.8);
  ```
- **Logout on security events:** Invalidate all refresh tokens when user changes password
- **Rate limit refresh endpoint:** Prevent token refresh abuse (max 10 req/min per user)

### Related
- `server/src/main/kotlin/.../auth/JwtTokenProvider.kt` — token generation/validation
- `server/src/main/kotlin/.../auth/RefreshTokenService.kt` — refresh token logic
- `apps/web/lib/api/interceptors.ts` — frontend token refresh interceptor
- [OWASP JWT Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/JSON_Web_Token_for_Java_Cheat_Sheet.html)
