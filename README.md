# Getting Started

## Running Code

### Normal Run
```bash
 mvn spring-boot:run
```

### CLI Tools in **tools** Directory
* Run Create User CLI Tool (Setup via pom.xml Profiles)
```bash
 mvn spring-boot:run -Pcreate-user 
```

* Run Change Password CLI Tool (Setup via pom.xml Profiles)
```bash
 mvn spring-boot:run -Pchange-password
```

# Authentication Overview

Client → AuthController.login() → AuthenticationManager → UserDetailsService → PermissionService.verifyPassword() → SecurityContext:

## Class Details

* AuthController: Receives login request, calls authentication
* AuthenticationManager (Spring): Orchestrates authentication process
* UserDetailsService: Loads user from database
* PermissionService.verifyPassword(): Validates password (if using custom password verification)
* SecurityContextHolder: Stores authenticated user after successful login

# Route Permission Overview

Client → Controller Method → PermissionAspect (intercepts) → PermissionService.hasPermission() → Method proceeds or throws exception

## Class Details

* PermissionAspect: Intercepts method calls with @RequiresPermission annotation
* PermissionService.hasPermission(): Checks if user has required permissions
* SecurityContextHolder: Provides current authenticated user
* UserRepository & OperationRepository: Fetch user roles and operation permissions from database

## Process Details

1. Client makes request to /user/add
1. Spring Security checks authentication (user must be logged in)
1. PermissionAspect intercepts the call before addUser() executes
1. Aspect extracts the @RequiresPermission("USER_CREATE") annotation
1. Aspect calls PermissionService.hasPermission() with:
* Current username from SecurityContextHolder
* Route path (/user/add)
* Required permission ("USER_CREATE")
1. PermissionService:
    *  Fetches user from database
    *  Checks if user has "ALL" permission → immediate grant
    *  Finds operation by route in operation table
    *  Gets all permissions required for that operation
    *  Checks user's roles against required permissions
1. If authorized: Method proceeds normally
1. If not authorized: SecurityException thrown, converted to 403 response

# Testing Authentication and Protected Routes

## Login and Save Session
```bash
BASE_URL="http://localhost:8080"
AUTH_USER="root"
AUTH_PASS="password"
# -c is to create cookie jar
# -b is to send existing cookie jar
echo "1. Logging in..."
curl -X POST $BASE_URL/auth/login \
-H "Content-Type: application/json" \
-d "{\"username\": \"$AUTH_USER\", \"password\": \"$AUTH_PASS\"}" \
-c cookies.txt -b cookies.txt -s
```

## Access protected endpoint
### Check current user
```bash
BASE_URL="http://localhost:8080"
AUTH_USER="root"
AUTH_PASS="password"
# -c is to create cookie jar
# -b is to send existing cookie jar
echo -e "Checking current user..."
curl -X GET "$BASE_URL/auth/current-user" \
  -u "$AUTH_USER:$AUTH_PASS"
# OR with cookies
curl -X GET "$BASE_URL/auth/current-user" \
  -c cookies.txt -b cookies.txt
```

## Logout

```bash
BASE_URL="http://localhost:8080"
AUTH_USER="root"
AUTH_PASS="password"
# -c is to create cookie jar
# -b is to send existing cookie jar
echo -e "Logging out..."
curl -v -b -X POST "$BASE_URL/auth/logout" \
-u "$AUTH_USER:$AUTH_PASS"
```

## Creating Roles With ALL Permissions
```bash
BASE_URL="http://localhost:8080"
AUTH_USER="root"
AUTH_PASS="password"
# -c is to create cookie jar
# -b is to send existing cookie jar
echo -e "Creating roles..."
echo -e "Creating role..."
curl -X POST "$BASE_URL/roles" \
-H "Content-Type: application/json" \
-u $AUTH_USER:$AUTH_PASS \
-d '{"name": "NEW_USERNAME", "permissionIds": [1]}' -s
```

## Create Role READ with USER_READ Permission
```bash
BASE_URL="http://localhost:8080"
AUTH_USER="root"
AUTH_PASS="password"
# -c is to create cookie jar
# -b is to send existing cookie jar
echo -e "Creating role..."
curl -X POST $BASE_URL/roles \
-H "Content-Type: application/json" \
-u $AUTH_USER:$AUTH_PASS \
-d '{"name": "READ", "permissionIds": [3]}' -s
```

## Creating Users
```bash
BASE_URL="http://localhost:8080"
AUTH_USER="root"
AUTH_PASS="password"
echo -e "Creating users..."
curl -X POST $BASE_URL/users/add \
-H "Content-Type: application/json" \
-u $AUTH_USER:$AUTH_PASS \
-d '{"username": "manager", "password": "manager123", "email": "somebody@somewhere.com", "roleIds": [6]}' -s
```