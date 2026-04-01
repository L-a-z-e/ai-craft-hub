# TS-AU-0001: OAuth Redirect URI Mismatch

**Severity:** high | **Frequency:** medium | **Category:** Authentication

## Summary

OAuth login fails because the `redirect_uri` sent in the authorization request does not match
any URI registered in the OAuth provider's console (Google, Kakao, etc.).
Users see a provider error page and cannot complete login.

**Error messages:**
```
Google:  "Error 400: redirect_uri_mismatch"
Kakao:   "KOE006: redirect_uri is mismatched"
GitHub:  "The redirect_uri MUST match the registered callback URL"
```

## Triage & Severity

### Symptoms
- Social login button redirects to provider error page
- Server logs show `OAuth2AuthenticationException: redirect_uri_mismatch`
- Only specific providers fail (others may work fine)
- Works in local but fails in staging/production (or vice versa)

### Impact
- **Service:** Users cannot log in via affected OAuth provider
- **Data:** No data loss; existing sessions unaffected

### Root Cause Analysis
1. New environment deployed without updating OAuth provider console
2. URI scheme mismatch (`http` vs `https`)
3. Port mismatch (local `:8080` vs deployed `:443`)
4. Path mismatch (`/login/oauth2/code/google` vs `/api/auth/callback/google`)
5. Trailing slash difference (`/callback` vs `/callback/`)
6. Domain change not reflected in provider console

### Diagnostic Commands
```bash
# Check current Spring Security OAuth2 configuration
grep -r "redirect-uri\|registration\|provider" \
  server/src/main/resources/application*.yml | head -30

# Check the actual redirect_uri being sent (from browser network tab)
# Or check server logs
grep -i "redirect_uri\|oauth2\|authorization_request" server/logs/app.log | tail -20

# List registered URIs (provider-specific — check manually)
echo "Google: https://console.cloud.google.com/apis/credentials"
echo "Kakao:  https://developers.kakao.com/console/app/{app-id}/config/platform"
echo "GitHub: https://github.com/settings/developers"
```

## Mitigation

### Step 1: Identify the expected redirect URI

Check the Spring Security configuration:
```yaml
# server/src/main/resources/application.yml
spring:
  security:
    oauth2:
      client:
        registration:
          google:
            redirect-uri: "{baseUrl}/login/oauth2/code/{registrationId}"
          kakao:
            redirect-uri: "{baseUrl}/login/oauth2/code/{registrationId}"
```

The `{baseUrl}` resolves to:
| Environment | baseUrl |
|-------------|---------|
| Local | `http://localhost:8080` |
| Staging | `https://staging-api.ai-craft-hub.com` |
| Production | `https://api.ai-craft-hub.com` |

Full redirect URI example:
```
https://api.ai-craft-hub.com/login/oauth2/code/google
```

### Step 2: Update the OAuth provider console

**Google Cloud Console:**
1. Go to [APIs & Services > Credentials](https://console.cloud.google.com/apis/credentials)
2. Edit the OAuth 2.0 Client ID
3. Add the redirect URI under "Authorized redirect URIs"
4. Save (changes take effect immediately)

**Kakao Developers:**
1. Go to [App Settings > Platform](https://developers.kakao.com/console/app)
2. Under "Redirect URI", add the URI
3. Also verify "Site Domain" includes the correct domain

**GitHub:**
1. Go to [Developer Settings > OAuth Apps](https://github.com/settings/developers)
2. Update "Authorization callback URL"
3. Note: GitHub only allows ONE callback URL per app — use separate apps per environment

### Step 3: Verify environment-specific configuration

```bash
# Check environment variables for production overrides
env | grep -i oauth
env | grep -i redirect

# If using Spring profiles, check the profile-specific config
cat server/src/main/resources/application-prod.yml | grep -A5 redirect
```

## Validation

```bash
# 1. Test the OAuth flow end-to-end
# Open in browser and verify redirect works:
# https://api.ai-craft-hub.com/oauth2/authorization/google

# 2. Check server logs for successful OAuth callback
grep "OAuth2LoginAuthenticationFilter\|Authentication success" server/logs/app.log | tail -5

# 3. Verify with curl (should get 302 redirect to provider)
curl -v "https://api.ai-craft-hub.com/oauth2/authorization/google" 2>&1 | grep "Location:"

# 4. Run integration tests
cd server && ./gradlew test --tests "*OAuth*"
```

## Remediation

### Prevention
- **Environment checklist:** When adding a new environment, document all OAuth provider URIs that need registration
- **Configuration table:** Maintain a table of all redirect URIs per environment:
  ```
  | Provider | Local | Staging | Production |
  |----------|-------|---------|------------|
  | Google   | http://localhost:8080/login/oauth2/code/google | https://staging-api.../code/google | https://api.../code/google |
  | Kakao    | http://localhost:8080/login/oauth2/code/kakao  | https://staging-api.../code/kakao  | https://api.../code/kakao  |
  ```
- **Startup validation:** Add a health check that verifies OAuth configuration on application startup
- **Separate OAuth apps per environment** to avoid URI collision
- **CI/CD:** Include OAuth redirect URI verification as a deployment checklist item

### Common Pitfalls
| Pitfall | Solution |
|---------|----------|
| `http` in production | Always use `https` in non-local environments |
| Trailing slash mismatch | Standardize: no trailing slash |
| Wildcard URIs not supported (Google) | Register each exact URI |
| Kakao requires "Site Domain" too | Register both domain and redirect URI |
| Proxy strips original scheme | Set `server.forward-headers-strategy=native` |

### Related
- `server/src/main/resources/application.yml` — OAuth2 client configuration
- `server/src/main/kotlin/.../config/SecurityConfig.kt` — Spring Security config
- [Spring Security OAuth2 Login Reference](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/index.html)
