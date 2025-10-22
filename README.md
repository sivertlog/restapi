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

## Login
```bash
# -c is to create cookie jar
curl -v -c cookies.txt -X POST http://localhost:8080/auth/login \
-H "Content-Type: application/json" \
-d '{"username":"user","password":"password"}'
```

## Access protected endpoint
```bash
# -b is to use cookie jar
curl -v -b cookies.txt -X GET http://localhost:8080/user/all \
-u 'user:password'
```

## Check current user
```bash
# -b is to use cookie jar
curl -v -b cookies.txt http://localhost:8080/auth/current-user \
-u 'user:password'
```

## Logout
```bash
# -b is to use cookie jar
curl -v -b -X POST http://localhost:8080/auth/logout \
-u 'user:password'
```

