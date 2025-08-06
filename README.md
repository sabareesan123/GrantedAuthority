# F1 Guest Management System - Role-Based Access Control

This Spring Boot application demonstrates a comprehensive role-based access control (RBAC) system for guest management at F1 events.

## Features

- **Role-Based Access Control**: Four distinct roles (ADMIN, MANAGER, STAFF, GUEST)
- **User Management**: Complete user CRUD operations with role assignment
- **Guest Management**: Full guest lifecycle management with check-in/check-out
- **Security**: Spring Security with method-level and URL-level authorization
- **Database**: H2 in-memory database for development

## Role Hierarchy

| Role | Description | Access Level |
|------|-------------|--------------|
| **ADMIN** | Full system access | All endpoints |
| **MANAGER** | Elevated privileges | Most endpoints except admin-only |
| **STAFF** | Basic operational access | Guest management, limited reporting |
| **GUEST** | Limited access | Read-only access to public data |

## Models

### Role Entity
```java
@Entity
public class Role {
    private Long id;
    private RoleType name; // ROLE_ADMIN, ROLE_MANAGER, ROLE_STAFF, ROLE_GUEST
    private String description;
}
```

### User Entity
```java
@Entity
public class User implements UserDetails {
    private Long id;
    private String username;
    private String password;
    private String email;
    private String firstName;
    private String lastName;
    private boolean enabled;
    private Set<Role> roles; // Many-to-Many relationship
}
```

### Guest Entity
```java
@Entity
public class Guest {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private GuestStatus status; // PENDING, CHECKED_IN, CHECKED_OUT, CANCELLED
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private User createdBy; // Many-to-One relationship
}
```

## Repositories

### RoleRepository
- `findByName(RoleType name)`
- `existsByName(RoleType name)`

### UserRepository
- `findByUsername(String username)`
- `findByEmail(String email)`
- `existsByUsername(String username)`
- `existsByEmail(String email)`

### GuestRepository
- `findByStatus(GuestStatus status)`
- `findByEmailContainingIgnoreCase(String email)`
- `findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName, String lastName)`
- `findGuestsByCheckInDateRange(LocalDateTime startDate, LocalDateTime endDate)`
- `countByStatus(GuestStatus status)`
- `findByCreatedBy_Id(Long userId)`

## Security Configuration

### URL-Level Security
```java
.authorizeHttpRequests(authz -> authz
    .requestMatchers("/api/auth/**").permitAll()
    .requestMatchers("/api/admin/**").hasRole("ADMIN")
    .requestMatchers("/api/manager/**").hasAnyRole("ADMIN", "MANAGER")
    .requestMatchers("/api/staff/**").hasAnyRole("ADMIN", "MANAGER", "STAFF")
    .requestMatchers("/api/guests/**").hasAnyRole("ADMIN", "MANAGER", "STAFF", "GUEST")
    .anyRequest().authenticated()
)
```

### Method-Level Security
Using `@PreAuthorize` annotations:
- `@PreAuthorize("hasRole('ADMIN')")`
- `@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")`
- `@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")`

## Sample Endpoints

### Test Endpoints (Role-Based Access Demo)

| Endpoint | Method | Access | Description |
|----------|--------|--------|-------------|
| `/api/test/public` | GET | Public | No authentication required |
| `/api/test/authenticated` | GET | Any authenticated user | Shows user info and authorities |
| `/api/test/admin-only` | GET | ADMIN only | Restricted to admin users |
| `/api/test/manager-or-admin` | GET | ADMIN, MANAGER | Manager and admin access |
| `/api/test/staff-or-higher` | GET | ADMIN, MANAGER, STAFF | Staff and higher access |
| `/api/test/any-authenticated` | GET | All authenticated users | Any authenticated user |
| `/api/test/current-user-info` | GET | Any authenticated user | Current user details |

### Admin Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/admin/users` | GET | Get all users |
| `/api/admin/users/{userId}` | GET | Get user by ID |
| `/api/admin/users` | POST | Create new user |
| `/api/admin/users/{userId}` | PUT | Update user |
| `/api/admin/users/{userId}` | DELETE | Delete user |
| `/api/admin/users/{userId}/roles` | POST | Add role to user |
| `/api/admin/users/{userId}/roles` | DELETE | Remove role from user |
| `/api/admin/system-info` | GET | System information |

### Guest Management Endpoints

| Endpoint | Method | Access | Description |
|----------|--------|--------|-------------|
| `/api/guests` | POST | ADMIN, MANAGER, STAFF | Create guest |
| `/api/guests/{guestId}` | GET | ADMIN, MANAGER, STAFF | Get guest by ID |
| `/api/guests` | GET | ADMIN, MANAGER, STAFF | Get all guests |
| `/api/guests/{guestId}` | PUT | ADMIN, MANAGER, STAFF | Update guest |
| `/api/guests/{guestId}` | DELETE | ADMIN, MANAGER | Delete guest |
| `/api/guests/{guestId}/check-in` | POST | ADMIN, MANAGER, STAFF | Check in guest |
| `/api/guests/{guestId}/check-out` | POST | ADMIN, MANAGER, STAFF | Check out guest |
| `/api/guests/status/{status}` | GET | ADMIN, MANAGER, STAFF | Get guests by status |
| `/api/guests/search/email` | GET | ADMIN, MANAGER, STAFF | Search by email |
| `/api/guests/search/name` | GET | ADMIN, MANAGER, STAFF | Search by name |
| `/api/guests/count/{status}` | GET | ADMIN, MANAGER | Count by status |
| `/api/guests/date-range` | GET | ADMIN, MANAGER | Get by date range |
| `/api/guests/creator/{userId}` | GET | ADMIN, MANAGER | Get by creator |

## Sample Users (Auto-created)

| Username | Password | Role | Description |
|----------|----------|------|-------------|
| `admin` | `admin123` | ADMIN | Full system access |
| `manager` | `manager123` | MANAGER | Elevated privileges |
| `staff` | `staff123` | STAFF | Basic operational access |
| `guest` | `guest123` | GUEST | Limited access |

## Running the Application

1. **Clone and build**:
   ```bash
   mvn clean install
   ```

2. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

3. **Access the application**:
   - Application: http://localhost:8080
   - H2 Console: http://localhost:8080/h2-console
   - JDBC URL: `jdbc:h2:mem:testdb`
   - Username: `sa`
   - Password: `password`

## Testing Role-Based Access

### Using curl with Basic Authentication

1. **Test public endpoint**:
   ```bash
   curl http://localhost:8080/api/test/public
   ```

2. **Test admin-only endpoint (as admin)**:
   ```bash
   curl -u admin:admin123 http://localhost:8080/api/test/admin-only
   ```

3. **Test admin-only endpoint (as staff - should fail)**:
   ```bash
   curl -u staff:staff123 http://localhost:8080/api/test/admin-only
   ```

4. **Create a guest (as staff)**:
   ```bash
   curl -X POST -u staff:staff123 \
     -H "Content-Type: application/json" \
     -d '{"firstName":"John","lastName":"Doe","email":"john.doe@example.com","phoneNumber":"1234567890"}' \
     http://localhost:8080/api/guests
   ```

5. **Get all guests (as manager)**:
   ```bash
   curl -u manager:manager123 http://localhost:8080/api/guests
   ```

6. **Get system info (admin only)**:
   ```bash
   curl -u admin:admin123 http://localhost:8080/api/admin/system-info
   ```

## GrantedAuthority Implementation

The system uses Spring Security's `GrantedAuthority` interface:

```java
@Override
public Collection<? extends GrantedAuthority> getAuthorities() {
    return roles.stream()
            .map(role -> new SimpleGrantedAuthority(role.getName().name()))
            .collect(Collectors.toList());
}
```

This converts role names to `SimpleGrantedAuthority` objects that Spring Security uses for authorization decisions.

## Key Features

1. **Method-Level Security**: Using `@PreAuthorize` annotations for fine-grained control
2. **URL-Level Security**: Global security rules in `SecurityConfig`
3. **Role Hierarchy**: Logical progression from GUEST to ADMIN
4. **Audit Trail**: Guest records include creation timestamp and creator
5. **Flexible Search**: Multiple search options for guests
6. **Status Management**: Complete guest lifecycle management
7. **User Management**: Full CRUD operations with role assignment

## Security Best Practices

1. **Password Encryption**: BCrypt password encoder
2. **Role-Based Authorization**: Both method and URL level
3. **Input Validation**: Repository-level validation
4. **Audit Logging**: Creation and modification timestamps
5. **Principle of Least Privilege**: Users only get necessary permissions
