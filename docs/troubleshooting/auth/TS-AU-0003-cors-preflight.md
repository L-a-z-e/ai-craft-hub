# TS-AU-0003: CORS Preflight Blocked

**Severity:** medium | **Frequency:** high | **Category:** Authentication / Networking

## Summary

Browser blocks cross-origin API requests because the server does not respond correctly
to CORS preflight (OPTIONS) requests. This affects all frontend-to-backend communication
when the frontend and backend are on different origins.

**Error message (browser console):**
```
Access to fetch at 'https://api.ai-craft-hub.com/api/skills'
from origin 'https://ai-craft-hub.com' has been blocked by CORS policy:
Response to preflight request doesn't pass access control check:
No 'Access-Control-Allow-Origin' header is present on the requested resource.
```

## Triage & Severity

### Symptoms
- All or most API calls fail from the browser (but work in Postman/curl)
- Browser DevTools Network tab shows OPTIONS requests with `(blocked:mixed-content)` or no response
- Error only appears for non-simple requests (with `Authorization` header, `Content-Type: application/json`, etc.)
- Works locally but fails after deployment

### Impact
- **Service:** Frontend completely unable to communicate with backend — full outage for web users
- **Data:** No data loss; backend continues to work for non-browser clients

### Root Cause Analysis
1. **CORS not configured** — Spring Security blocks OPTIONS requests before CORS filter runs
2. **Wrong allowed origins** — Origin in config doesn't match actual frontend URL
3. **Missing allowed headers** — `Authorization` not listed in `Access-Control-Allow-Headers`
4. **Missing allowed methods** — `PUT`, `DELETE`, `PATCH` not allowed
5. **Credentials mode mismatch** — Frontend sends `credentials: 'include'` but server doesn't allow it
6. **Spring Security filter order** — Security filter rejects OPTIONS before CORS filter processes it

### Diagnostic Commands
```bash
# Test CORS preflight manually
curl -v -X OPTIONS \
  -H "Origin: https://ai-craft-hub.com" \
  -H "Access-Control-Request-Method: POST" \
  -H "Access-Control-Request-Headers: Authorization, Content-Type" \
  https://api.ai-craft-hub.com/api/skills 2>&1 | grep -i "access-control\|HTTP/"

# Check current CORS configuration
grep -r "cors\|allowedOrigins\|CorsConfiguration\|addCorsMappings" \
  server/src/main/kotlin/ --include="*.kt" -l

# Check Spring Security filter chain
grep -r "SecurityFilterChain\|HttpSecurity\|cors()" \
  server/src/main/kotlin/ --include="*.kt" -l

# Check if OPTIONS requests reach the server
grep "OPTIONS" server/logs/app.log | tail -10
```

## Mitigation

### Step 1: Configure CORS in Spring Security

```kotlin
// server/src/main/kotlin/.../config/SecurityConfig.kt
@Configuration
@EnableWebSecurity
class SecurityConfig {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http {
            // CORS must be configured BEFORE authorization rules
            cors { configurationSource = corsConfigurationSource() }
            csrf { disable() }
            authorizeHttpRequests {
                authorize("/api/auth/**", permitAll)
                authorize(HttpMethod.OPTIONS, "/**", permitAll)  // Allow all OPTIONS
                authorize(anyRequest, authenticated)
            }
            // ... rest of security config
        }
        return http.build()
    }

    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val configuration = CorsConfiguration().apply {
            allowedOrigins = listOf(
                "http://localhost:3000",           // local web dev
                "https://ai-craft-hub.com",        // production
                "https://staging.ai-craft-hub.com" // staging
            )
            allowedMethods = listOf("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
            allowedHeaders = listOf(
                "Authorization",
                "Content-Type",
                "X-Requested-With",
                "Accept",
                "Origin"
            )
            exposedHeaders = listOf("Authorization")
            allowCredentials = true
            maxAge = 3600L  // Cache preflight for 1 hour
        }
        return UrlBasedCorsConfigurationSource().apply {
            registerCorsConfiguration("/api/**", configuration)
        }
    }
}
```

### Step 2: Environment-specific origin configuration

```yaml
# server/src/main/resources/application.yml
app:
  cors:
    allowed-origins:
      - http://localhost:3000

# server/src/main/resources/application-prod.yml
app:
  cors:
    allowed-origins:
      - https://ai-craft-hub.com
      - https://www.ai-craft-hub.com
```

```kotlin
// Read from config
@ConfigurationProperties(prefix = "app.cors")
data class CorsProperties(
    val allowedOrigins: List<String>
)
```

### Step 3: Verify frontend fetch configuration

```typescript
// apps/web/lib/api/client.ts
const apiClient = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_URL,
  withCredentials: true,  // Must match server allowCredentials = true
  headers: {
    'Content-Type': 'application/json',
  },
});
```

> **Warning:** If `allowCredentials = true`, you CANNOT use `allowedOrigins = ["*"]`.
> You must specify exact origins.

## Validation

```bash
# 1. Test preflight response includes correct headers
curl -s -o /dev/null -w "%{http_code}" -X OPTIONS \
  -H "Origin: https://ai-craft-hub.com" \
  -H "Access-Control-Request-Method: POST" \
  -H "Access-Control-Request-Headers: Authorization, Content-Type" \
  https://api.ai-craft-hub.com/api/skills
# Expected: 200

# 2. Verify response headers
curl -v -X OPTIONS \
  -H "Origin: https://ai-craft-hub.com" \
  -H "Access-Control-Request-Method: POST" \
  -H "Access-Control-Request-Headers: Authorization, Content-Type" \
  https://api.ai-craft-hub.com/api/skills 2>&1 | grep "Access-Control"
# Expected:
# Access-Control-Allow-Origin: https://ai-craft-hub.com
# Access-Control-Allow-Methods: GET, POST, PUT, PATCH, DELETE, OPTIONS
# Access-Control-Allow-Headers: Authorization, Content-Type, ...
# Access-Control-Allow-Credentials: true
# Access-Control-Max-Age: 3600

# 3. Test actual API call with Origin header
curl -v -X GET \
  -H "Origin: https://ai-craft-hub.com" \
  -H "Authorization: Bearer <token>" \
  https://api.ai-craft-hub.com/api/skills 2>&1 | grep "Access-Control"

# 4. Run integration tests
cd server && ./gradlew test --tests "*Cors*"

# 5. Test from the frontend
cd apps/web && npm run dev
# Open browser DevTools > Network tab > verify no CORS errors
```

## Remediation

### Prevention
- **Never use `allowedOrigins = ["*"]` with credentials** — browsers reject this combination
- **Externalize origins:** Keep allowed origins in environment config, not hardcoded
- **Integration test:** Add a CORS integration test that verifies preflight responses:
  ```kotlin
  @Test
  fun `preflight request returns correct CORS headers`() {
      mockMvc.perform(options("/api/skills")
          .header("Origin", "https://ai-craft-hub.com")
          .header("Access-Control-Request-Method", "POST")
          .header("Access-Control-Request-Headers", "Authorization"))
          .andExpect(status().isOk)
          .andExpect(header().string("Access-Control-Allow-Origin", "https://ai-craft-hub.com"))
          .andExpect(header().exists("Access-Control-Allow-Methods"))
  }
  ```
- **Reverse proxy consideration:** If using nginx/ALB in front, ensure it doesn't strip or duplicate CORS headers
- **Mobile apps:** CORS only applies to browsers; mobile (Expo) apps make direct requests without CORS restrictions

### Common Pitfalls
| Pitfall | Solution |
|---------|----------|
| Security filter runs before CORS | Use `cors {}` in `HttpSecurity` DSL, not just `@CrossOrigin` |
| `@CrossOrigin` on controllers | Works but doesn't cover Spring Security-protected endpoints |
| Duplicate CORS headers (nginx + Spring) | Configure CORS in one layer only |
| `allowedOriginPatterns` vs `allowedOrigins` | Use `allowedOrigins` for exact match; `allowedOriginPatterns` for wildcards |
| Forgetting `exposedHeaders` | Custom response headers won't be visible to JS without this |

### Related
- `server/src/main/kotlin/.../config/SecurityConfig.kt` — Spring Security + CORS configuration
- `apps/web/next.config.ts` — Next.js rewrites (alternative to CORS for same-domain proxy)
- [MDN CORS Documentation](https://developer.mozilla.org/en-US/docs/Web/HTTP/CORS)
- [Spring Security CORS Reference](https://docs.spring.io/spring-security/reference/servlet/integrations/cors.html)
