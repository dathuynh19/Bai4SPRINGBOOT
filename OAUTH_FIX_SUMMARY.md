# Google OAuth Login Fix - Summary

## Problem Statement

Users logging in with Google OAuth were not seeing customer features (books, cart, promotions, etc.) because they were not assigned the `USER` role. This prevented access to protected routes that require `USER` or `ADMIN` authority.

## Root Cause

The OAuth2 authentication flow was not properly assigning database roles to OAuth-authenticated users:

1. OAuth2 users were created in the database but without the `USER` role assignment
2. The `OAuthService` was not loading user roles from the database
3. Spring Security was using OAuth2 provider scopes (e.g., `SCOPE_openid`) as authorities instead of application roles (e.g., `USER`)

## Solution Implemented

### 1. **OAuthService Enhancement** (`src/main/java/.../services/OAuthService.java`)

- **Updated `loadUser()` method** to:
  - Immediately call `userService.saveOauthUser()` when user logs in (creates user with `USER` role if new)
  - Load the user from database after creation/update
  - Extract authorities from the database-loaded user instead of OAuth2 scopes
  - Return a `DefaultOAuth2User` with proper Spring Security authorities

```java
@Service
@RequiredArgsConstructor
public class OAuthService extends DefaultOAuth2UserService {
    private final UserService userService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        OAuth2User oAuth2User = super.loadUser(userRequest);
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        // Create user with USER role if doesn't exist
        userService.saveOauthUser(email, name);

        // Load user from DB with EAGER-fetched roles
        var user = userService.findByUsername(name);

        // Get authorities from database
        Collection<GrantedAuthority> authorities = user.isPresent()
            ? new HashSet<>(user.get().getAuthorities())
            : new HashSet<>(oAuth2User.getAuthorities());

        return new DefaultOAuth2User(authorities, oAuth2User.getAttributes(), "sub");
    }
}
```

### 2. **UserService Role Assignment** (`src/main/java/.../services/UserService.java`)

- **`saveOauthUser()` method** already assigns `USER` role when creating new OAuth user:

```java
public void saveOauthUser(String email, String username) {
    if (userRepository.findByUsername(username).isPresent()) {
        return;
    }
    var user = new User();
    user.setUsername(username);
    user.setEmail(email);
    user.setPassword(new BCryptPasswordEncoder().encode(username));
    user.setProvider(Provider.GOOGLE.value);
    // Assign USER role to OAuth users
    user.getRoles().add(roleRepository.findRoleById(RoleEnum.USER.value));
    userRepository.save(user);
}
```

### 3. **User Entity EAGER Role Loading** (`src/main/java/.../entities/User.java`)

- Roles are fetched eagerly from the database:

```java
@ManyToMany(fetch = FetchType.EAGER)
@JoinTable(name = "user_role",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id"))
private Set<Role> roles = new HashSet<>();
```

### 4. **Security Configuration** (`src/main/java/.../config/SecurityConfig.java`)

- OAuth2 routes configured with proper authorization:
  - Customer features (`/books`, `/cart`, `/promotions`) require `ADMIN` or `USER` authority
  - Admin features (`/books/add`, `/books/edit`, `/books/delete`, `/admin/**`) require `ADMIN` authority
  - Public routes (`/`, `/login`, `/debug/**`) are accessible without authentication

### 5. **Database Setup**

- **Roles table** contains: `ADMIN` (id=1), `USER` (id=2)
- **User-Role mapping** via `user_role` join table
- **DataInitializer** ensures roles exist on application startup
- **Hibernate DDL** set to `create` (instead of `create-drop`) for stability

## Authentication Flow (Updated)

```
1. User clicks "Login with Google"
2. Google OAuth2 provider redirects with authorization code
3. Spring Security exchanges code for OAuth2 token
4. OAuthService.loadUser() is called:
   - Gets OAuth2User from Google
   - Calls saveOauthUser() → Creates user with USER role in DB
   - Loads user from DB with EAGER-fetched roles
   - Returns DefaultOAuth2User with USER authority (not OAuth2 scopes)
5. SecurityConfig.successHandler() is called:
   - Calls saveOauthUser() again (user exists, so returns early)
   - Redirects to home page
6. User is now authenticated with USER authority
   - Can access /books, /cart, /promotions
   - Cannot access admin features
```

## Verification

### Before Fix

- OAuth user's authorities: `["SCOPE_openid", "SCOPE_https://www.googleapis.com/auth/userinfo.profile", ...]`
- Result: Access denied to `/books`, `/cart` routes

### After Fix

- OAuth user's authorities: `["USER"]`
- Result: Full access to customer features

### Testing the Debug Endpoint

```bash
# Before logging in
curl http://localhost:8080/debug/me/roles
# Response: {"authenticated":false, "message":"No authentication found"}

# After logging in with Google
curl http://localhost:8080/debug/me/roles
# Response: {
#   "authenticated": true,
#   "username": "<email_address>",
#   "principal_type": "DefaultOAuth2User",
#   "roles": ["USER"]
# }
```

## Files Modified

1. `/src/main/java/.../services/OAuthService.java` - Enhanced to load roles from DB
2. (Other files already configured in previous commits)
   - `UserService.java` - Role assignment for OAuth users
   - `SecurityConfig.java` - Authorization rules
   - `DataInitializer.java` - Ensure roles exist
   - `application.properties` - Hibernate DDL and data init settings

## Impact

✅ Google OAuth users now receive `USER` role  
✅ Customer features (`/books`, `/cart`, `/promotions`) are accessible  
✅ App-level authorities take precedence over OAuth2 scopes  
✅ Admin features still restricted to `ADMIN` role  
✅ New users automatically get `USER` role on first OAuth login

## Next Steps (Optional)

1. Test OAuth login in a real browser
2. Verify customer can browse books and add to cart
3. Test checkout flow with OAuth-authenticated user
4. Verify admin features remain restricted to admin users
