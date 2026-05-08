# Spring Boot Demo Project Report

## Project Overview

This is a complete Spring Boot application demonstrating modern Java development practices with JWT authentication, service layer architecture, and containerized deployment. The project serves as a starter template for building secure REST APIs with user management and task tracking functionality.

### Key Features
- **JWT Authentication**: Secure token-based authentication system
- **Service Layer Pattern**: Clean separation of business logic
- **PostgreSQL Database**: Relational data persistence with JPA
- **Docker Compose**: Containerized development environment
- **Data Seeding**: Automatic sample data population
- **RESTful API**: Well-structured HTTP endpoints

## Architecture & Design Decisions

### Why Spring Boot?
Spring Boot was chosen for its:
- **Convention over Configuration**: Reduces boilerplate code
- **Embedded Server**: No need for external Tomcat/Jetty setup
- **Auto-configuration**: Automatic dependency injection and component scanning
- **Production Ready**: Built-in health checks, metrics, and monitoring
- **Ecosystem**: Rich ecosystem of starters and libraries

### Layered Architecture
The application follows a clean layered architecture:

```
Controller Layer → Service Layer → Repository Layer → Database
     ↓              ↓              ↓
   REST API    Business Logic    Data Access
```

#### Why Layered Architecture?
- **Separation of Concerns**: Each layer has a single responsibility
- **Testability**: Easy to unit test individual layers
- **Maintainability**: Changes in one layer don't affect others
- **Scalability**: Can scale individual layers independently

## Code Structure & Logic Explanation

### 1. Entity Layer (`src/main/java/com/example/demo/entity/`)

#### User Entity - Detailed Code Analysis

```java
package com.example.demo.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Entity  // Marks this class as a JPA entity - tells Hibernate this represents a database table
@Table(name = "users")  // Specifies the exact table name in database
public class User {

    @Id  // Primary key annotation
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // Auto-increment ID
    private Long id;

    @NotBlank  // Validation: field cannot be null, empty, or whitespace-only
    @Column(unique = true)  // Database constraint: unique index on username column
    private String username;

    @NotBlank
    @Email  // Validation: must be valid email format
    @Column(unique = true)
    private String email;

    @NotBlank
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)  // Security: password only for input, never in JSON output
    private String password;

    @Enumerated(EnumType.STRING)  // Store enum as string in DB (not ordinal number)
    private Role role;

    // Default constructor required by JPA
    public User() {
    }

    // Constructor for creating users programmatically
    public User(String username, String email, String password, Role role) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // Getters and setters...
}
```

**Detailed Logic Breakdown:**

1. **Package Declaration**: `com.example.demo.entity`
   - Follows Java package naming conventions
   - Groups related entity classes together

2. **Imports**:
   - `jakarta.persistence.*`: JPA annotations for ORM
   - `jakarta.validation.*`: Bean validation annotations
   - `com.fasterxml.jackson.annotation.*`: JSON serialization control

3. **@Entity Annotation**:
   - Registers class with JPA as database table representation
   - Enables automatic CRUD operations
   - Allows relationship mapping

4. **@Table(name = "users")**:
   - Explicit table name (defaults to class name in lowercase)
   - Allows custom table naming strategy

5. **Primary Key Setup**:
   ```java
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;
   ```
   - `@Id`: Marks field as primary key
   - `@GeneratedValue`: Auto-generates ID values
   - `GenerationType.IDENTITY`: Uses database auto-increment

6. **Field Validations**:
   - `@NotBlank`: Ensures non-null, non-empty, non-whitespace values
   - `@Email`: Validates email format using regex
   - `@Column(unique = true)`: Database-level uniqueness constraint

7. **Security Consideration**:
   ```java
   @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
   private String password;
   ```
   - Password only accepted in input (registration/login)
   - Never included in JSON responses (prevents data leakage)

8. **Enum Handling**:
   ```java
   @Enumerated(EnumType.STRING)
   private Role role;
   ```
   - Stores "ROLE_USER" or "ROLE_ADMIN" as strings
   - More readable than storing ordinal numbers (0, 1, etc.)

**Why This Design?**
- **Data Integrity**: Multiple validation layers (JPA + Bean Validation)
- **Security**: Password never exposed in API responses
- **Database Constraints**: Unique constraints prevent duplicates
- **Type Safety**: Enum prevents invalid role values
- **ORM Benefits**: Automatic SQL generation and relationship handling

#### Task Entity - Detailed Code Analysis

```java
package com.example.demo.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})  // Prevents Hibernate proxy serialization
@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank  // Title is required
    private String title;

    private String description;  // Optional field

    @ManyToOne(fetch = FetchType.LAZY)  // Lazy loading for performance
    @JoinColumn(name = "user_id")  // Foreign key column name
    private User owner;

    public Task() {
    }

    public Task(String title, String description, User owner) {
        this.title = title;
        this.description = description;
        this.owner = owner;
    }

    // Getters and setters...
}
```

**Detailed Logic Breakdown:**

1. **JSON Serialization Fix**:
   ```java
   @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
   ```
   - Prevents Jackson from trying to serialize Hibernate proxy objects
   - Avoids "could not initialize proxy" errors in JSON responses

2. **Relationship Mapping**:
   ```java
   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "user_id")
   private User owner;
   ```
   - `@ManyToOne`: Many tasks can belong to one user
   - `fetch = FetchType.LAZY`: Load owner only when accessed (performance)
   - `@JoinColumn`: Specifies foreign key column name

3. **Field Design**:
   - `title`: Required field with validation
   - `description`: Optional field (can be null)
   - `owner`: Relationship to User entity

**Why Lazy Loading?**
- **Performance**: Don't load user data unless needed
- **Memory Efficiency**: Reduces initial query size
- **N+1 Problem Prevention**: Careful lazy loading prevents excessive queries

#### Role Enum - Detailed Analysis

```java
package com.example.demo.entity;

public enum Role {
    ROLE_USER,    // Standard user permissions
    ROLE_ADMIN    // Administrative permissions
}
```

**Logic & Purpose:**
- **Type Safety**: Compile-time checking prevents invalid roles
- **Spring Security Integration**: Roles prefixed with "ROLE_" by convention
- **Database Storage**: `@Enumerated(EnumType.STRING)` stores as text
- **Extensibility**: Easy to add new roles (ROLE_MODERATOR, etc.)

### 2. Repository Layer - Deep Technical Analysis

#### UserRepository Interface

```java
package com.example.demo.repository;

import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // Inherited methods from JpaRepository:
    // save(), findById(), findAll(), delete(), count(), existsById()

    // Custom query methods:
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByUsernameOrEmail(String username, String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
```

**How Spring Data JPA Works:**

1. **Interface Declaration**:
   ```java
   public interface UserRepository extends JpaRepository<User, Long>
   ```
   - `JpaRepository<User, Long>`: Generic type parameters
   - `User`: Entity type
   - `Long`: Primary key type

2. **Automatic Query Generation**:
   - `findByUsername(String username)` → `SELECT * FROM users WHERE username = ?`
   - `findByEmail(String email)` → `SELECT * FROM users WHERE email = ?`
   - `existsByUsername(String username)` → `SELECT COUNT(*) > 0 FROM users WHERE username = ?`

3. **Custom Query Logic**:
   ```java
   Optional<User> findByUsernameOrEmail(String username, String email);
   ```
   - Generated SQL: `SELECT * FROM users WHERE username = ? OR email = ?`
   - Enables flexible login (username OR email)

4. **Optional Return Types**:
   - Prevents `null` returns
   - Forces null checking with `.isPresent()`, `.orElse()`, etc.
   - Follows functional programming patterns

**Why Optional?**
- **Null Safety**: Eliminates null pointer exceptions
- **Explicit Intent**: Code clearly shows nullable results
- **Functional Style**: Enables method chaining with `map()`, `filter()`, etc.

#### TaskRepository Interface

```java
package com.example.demo.repository;

import com.example.demo.entity.Task;
import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByOwner(User owner);
}
```

**Query Method Analysis**:
```java
List<Task> findByOwner(User owner);
```
- Generated SQL: `SELECT * FROM tasks WHERE user_id = ?`
- Returns all tasks for a specific user
- `List<Task>`: Can return empty list (never null)

**Security Logic**:
- Ensures users can only query their own tasks
- Prevents data leakage between users
- Relationship-based access control

### 3. Service Layer - Business Logic Deep Dive

#### AuthService - Authentication & Registration Logic

```java
package com.example.demo.service;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.SignupRequest;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtTokenProvider;
import com.example.demo.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service  // Registers as Spring bean, enables dependency injection
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection - Spring automatically provides dependencies
    public AuthService(AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider,
                       UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // LOGIN METHOD - Step by step analysis
    public String authenticateUser(LoginRequest loginRequest) {
        // Step 1: Create authentication token
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsernameOrEmail(),  // Can be username or email
                        loginRequest.getPassword()           // Plain text password
                )
        );

        // Step 2: Extract authenticated user details
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

        // Step 3: Generate JWT token
        return tokenProvider.generateToken(principal);
    }

    // REGISTRATION METHOD - Step by step analysis
    public User registerUser(SignupRequest signupRequest) {
        // Step 1: Create new user with encoded password
        User user = new User(
                signupRequest.getUsername(),
                signupRequest.getEmail(),
                passwordEncoder.encode(signupRequest.getPassword()),  // Hash password
                Role.ROLE_USER  // Default role for new users
        );

        // Step 2: Save to database
        return userRepository.save(user);
    }
}
```

**Authentication Flow Logic:**

1. **Token Creation**:
   ```java
   new UsernamePasswordAuthenticationToken(
       loginRequest.getUsernameOrEmail(),
       loginRequest.getPassword()
   )
   ```
   - Creates Spring Security authentication object
   - Contains credentials for verification

2. **Authentication Manager**:
   ```java
   authenticationManager.authenticate(token)
   ```
   - Validates credentials against database
   - Throws exception if invalid
   - Returns authenticated object if valid

3. **Principal Extraction**:
   ```java
   UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
   ```
   - Gets authenticated user details
   - Contains user ID, username, roles

4. **Token Generation**:
   ```java
   return tokenProvider.generateToken(principal);
   ```
   - Creates signed JWT with user claims
   - Includes expiration time

**Registration Flow Logic:**

1. **Password Encoding**:
   ```java
   passwordEncoder.encode(signupRequest.getPassword())
   ```
   - Uses BCrypt hashing algorithm
   - Includes salt for security
   - One-way encryption (cannot be decrypted)

2. **Default Role Assignment**:
   ```java
   Role.ROLE_USER
   ```
   - New users get basic permissions
   - Admins created via data seeder or direct DB access

3. **Database Persistence**:
   ```java
   return userRepository.save(user);
   ```
   - JPA handles SQL INSERT/UPDATE
   - Returns saved entity with generated ID

**Why Service Layer for Auth?**
- **Security**: Centralized authentication logic
- **Reusability**: Can be used by multiple controllers
- **Testing**: Easy to mock dependencies
- **Transaction Management**: Ensures atomic operations

#### UserService - User Management Logic

```java
package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User save(User user) {
        return userRepository.save(user);
    }
}
```

**Logic & Purpose:**
- **Abstraction Layer**: Controllers don't access repositories directly
- **Business Logic Placeholder**: Ready for additional validation, caching, etc.
- **Consistent API**: All user operations go through service layer

#### TaskService - Task Management Logic

```java
package com.example.demo.service;

import com.example.demo.entity.Task;
import com.example.demo.entity.User;
import com.example.demo.repository.TaskRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> findTasksForUser(User owner) {
        return taskRepository.findByOwner(owner);
    }

    public Task createTask(Task task) {
        return taskRepository.save(task);
    }
}
```

**Logic & Purpose:**
- **Ownership Enforcement**: Ensures tasks are properly assigned
- **Business Rules**: Can add validation (max tasks per user, etc.)
- **Data Consistency**: Centralized task operations

#### DataSeeder - Database Initialization Logic

```java
package com.example.demo.service;

import com.example.demo.entity.Role;
import com.example.demo.entity.Task;
import com.example.demo.entity.User;
import com.example.demo.repository.TaskRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.List;

@Component  // Registers as Spring component
public class DataSeeder implements CommandLineRunner {  // Runs on application startup

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      TaskRepository taskRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Only seed if database is empty
        if (userRepository.count() == 0) {
            // Create admin user
            User admin = new User("admin", "admin@example.com",
                                passwordEncoder.encode("admin123"), Role.ROLE_ADMIN);

            // Create regular user
            User user = new User("user", "user@example.com",
                               passwordEncoder.encode("user123"), Role.ROLE_USER);

            // Save users
            userRepository.saveAll(List.of(admin, user));

            // Create sample tasks
            taskRepository.saveAll(List.of(
                    new Task("Prepare Demo Day slides", "Finalize architecture and JWT flow slides.", admin),
                    new Task("Review service layer", "Verify the service layer handles business logic cleanly.", user)
            ));
        }
    }
}
```

**Initialization Logic:**

1. **Conditional Seeding**:
   ```java
   if (userRepository.count() == 0)
   ```
   - Only runs if database is empty
   - Prevents duplicate data on restarts

2. **Password Encoding**:
   ```java
   passwordEncoder.encode("admin123")
   ```
   - Same encoding as registration
   - Ensures consistent password verification

3. **Sample Data Creation**:
   - Admin user for testing admin features
   - Regular user for testing user features
   - Sample tasks to demonstrate relationships

**Why CommandLineRunner?**
- **Automatic Execution**: Runs after Spring context initialization
- **Timing**: Executes after beans are created but before app fully starts
- **Database Ready**: Ensures database connections are available

### 4. Controller Layer - HTTP Request Handling

#### AuthController - Authentication Endpoints

```java
package com.example.demo.controller;

import com.example.demo.dto.ApiResponse;
import com.example.demo.dto.JwtResponse;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.SignupRequest;
import com.example.demo.entity.User;
import com.example.demo.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController  // Combines @Controller + @ResponseBody
@RequestMapping("/api/auth")  // Base path for all auth endpoints
public class AuthController {

    private final AuthService authService;

    public AuthService(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")  // POST /api/auth/login
    public ResponseEntity<JwtResponse> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        String token = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok(new JwtResponse(token));
    }

    @PostMapping("/signup")  // POST /api/auth/signup
    public ResponseEntity<ApiResponse> registerUser(@Valid @RequestBody SignupRequest signupRequest) {
        User user = authService.registerUser(signupRequest);
        return ResponseEntity.ok(new ApiResponse(true, "User " + user.getUsername() + " registered successfully."));
    }
}
```

**HTTP Method Analysis:**

1. **Login Endpoint**:
   ```java
   @PostMapping("/login")
   public ResponseEntity<JwtResponse> authenticateUser(@Valid @RequestBody LoginRequest loginRequest)
   ```
   - `POST`: Idempotent operation (multiple calls OK)
   - `@Valid`: Validates request body
   - `@RequestBody`: Deserializes JSON to LoginRequest
   - Returns: JWT token in structured response

2. **Signup Endpoint**:
   ```java
   @PostMapping("/signup")
   public ResponseEntity<ApiResponse> registerUser(@Valid @RequestBody SignupRequest signupRequest)
   ```
   - Creates new user account
   - Returns success message with username

**Why ResponseEntity?**
- **HTTP Status Control**: Can return different status codes
- **Headers**: Can add custom headers
- **Body**: Flexible response content
- **Type Safety**: Generic type ensures correct return type

#### UserController - User Profile Endpoints

```java
package com.example.demo.controller;

import com.example.demo.dto.UserProfile;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.UserPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/me")  // GET /api/users/me
    public ResponseEntity<UserProfile> getCurrentUser(@AuthenticationPrincipal UserPrincipal currentUser) {
        return userRepository.findById(currentUser.getId())
                .map(user -> ResponseEntity.ok(new UserProfile(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getRole()
                )))
                .orElse(ResponseEntity.notFound().build());
    }
}
```

**Security & Data Flow:**

1. **Authentication Principal**:
   ```java
   @AuthenticationPrincipal UserPrincipal currentUser
   ```
   - Injects authenticated user from JWT token
   - Available due to JwtAuthenticationFilter

2. **Data Protection**:
   ```java
   new UserProfile(user.getId(), user.getUsername(), user.getEmail(), user.getRole())
   ```
   - Returns UserProfile (no password)
   - Prevents sensitive data exposure

3. **Error Handling**:
   ```java
   .orElse(ResponseEntity.notFound().build())
   ```
   - Returns 404 if user not found
   - Handles edge cases gracefully

#### TaskController - Task Management Endpoints

```java
package com.example.demo.controller;

import com.example.demo.dto.TaskRequest;
import com.example.demo.entity.Task;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.UserPrincipal;
import com.example.demo.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;
    private final UserRepository userRepository;

    public TaskController(TaskService taskService, UserRepository userRepository) {
        this.taskService = taskService;
        this.userRepository = userRepository;
    }

    @GetMapping  // GET /api/tasks
    public ResponseEntity<List<Task>> getMyTasks(@AuthenticationPrincipal UserPrincipal currentUser) {
        return userRepository.findById(currentUser.getId())
                .map(taskService::findTasksForUser)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping  // POST /api/tasks
    public ResponseEntity<Task> createTask(@AuthenticationPrincipal UserPrincipal currentUser,
                                           @Valid @RequestBody TaskRequest request) {
        return userRepository.findById(currentUser.getId())
                .map(owner -> {
                    Task task = new Task(request.getTitle(), request.getDescription(), owner);
                    return ResponseEntity.ok(taskService.createTask(task));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
```

**Authorization Logic:**

1. **User Verification**:
   ```java
   userRepository.findById(currentUser.getId())
   ```
   - Confirms authenticated user exists
   - Prevents operations for deleted users

2. **Automatic Ownership**:
   ```java
   Task task = new Task(request.getTitle(), request.getDescription(), owner);
   ```
   - Tasks automatically assigned to creator
   - No need to specify owner in request

3. **Method Reference**:
   ```java
   .map(taskService::findTasksForUser)
   ```
   - Functional programming style
   - Equivalent to: `.map(owner -> taskService.findTasksForUser(owner))`

### 5. Security Configuration - Authentication & Authorization

#### JwtTokenProvider - Token Management Logic

```java
package com.example.demo.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;

@Component
public class JwtTokenProvider {

    private final Key key;
    private final long jwtExpirationMs;

    public JwtTokenProvider(@Value("${app.jwt.secret}") String jwtSecret,
                            @Value("${app.jwt.expiration-ms}") long jwtExpirationMs) {
        this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
        this.jwtExpirationMs = jwtExpirationMs;
    }

    public String generateToken(UserPrincipal userPrincipal) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .setSubject(userPrincipal.getUsername())  // Username as subject
                .setIssuedAt(now)                         // Token creation time
                .setExpiration(expiryDate)                // Token expiration time
                .signWith(key, SignatureAlgorithm.HS256)  // Sign with secret key
                .compact();                               // Build final token
    }

    public String getUsernameFromToken(String token) {
        Jws<Claims> claimsJws = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
        return claimsJws.getBody().getSubject();
    }

    public boolean validateToken(String authToken) {
        try {
            Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parse(authToken);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
```

**JWT Token Structure:**

1. **Header**: Algorithm & token type
   ```json
   {
     "alg": "HS256",
     "typ": "JWT"
   }
   ```

2. **Payload**: Claims (data)
   ```json
   {
     "sub": "username",
     "iat": 1640000000,
     "exp": 1640000000
   }
   ```

3. **Signature**: HMAC hash of header + payload

**Token Generation Logic:**

1. **Key Creation**:
   ```java
   this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
   ```
   - Creates HMAC-SHA256 key from secret string
   - Same key used for signing and verification

2. **Claims Setting**:
   ```java
   .setSubject(userPrincipal.getUsername())
   .setIssuedAt(now)
   .setExpiration(expiryDate)
   ```
   - Subject: Username for identification
   - Issued At: Token creation timestamp
   - Expiration: Token expiry timestamp

3. **Signing**:
   ```java
   .signWith(key, SignatureAlgorithm.HS256)
   ```
   - Creates cryptographic signature
   - Prevents token tampering

**Token Validation Logic:**

1. **Signature Verification**:
   ```java
   Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token)
   ```
   - Verifies signature matches expected key
   - Throws exception if signature invalid

2. **Expiration Check**:
   - Automatic in JJWT library
   - Throws exception if token expired

3. **Claims Extraction**:
   ```java
   claimsJws.getBody().getSubject()
   ```
   - Extracts username from validated token

#### JwtAuthenticationFilter - Request Interception

```java
package com.example.demo.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider, UserDetailsService userDetailsService) {
        this.tokenProvider = tokenProvider;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String token = getJwtFromRequest(request);

        if (StringUtils.hasText(token) && tokenProvider.validateToken(token)) {
            String username = tokenProvider.getUsernameFromToken(token);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());

            authentication.setDetails(
                new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
```

**Filter Chain Logic:**

1. **Request Interception**:
   ```java
   protected void doFilterInternal(HttpServletRequest request, ...)
   ```
   - Executes on every HTTP request
   - Runs before controller methods

2. **Token Extraction**:
   ```java
   private String getJwtFromRequest(HttpServletRequest request) {
       String bearerToken = request.getHeader("Authorization");
       if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
           return bearerToken.substring(7);  // Remove "Bearer " prefix
       }
       return null;
   }
   ```

3. **Token Validation**:
   ```java
   if (StringUtils.hasText(token) && tokenProvider.validateToken(token))
   ```
   - Checks token exists and is valid
   - Proceeds only if both conditions true

4. **User Loading**:
   ```java
   UserDetails userDetails = userDetailsService.loadUserByUsername(username);
   ```
   - Loads full user details from database
   - Includes roles and permissions

5. **Security Context Setup**:
   ```java
   UsernamePasswordAuthenticationToken authentication =
       new UsernamePasswordAuthenticationToken(
           userDetails, null, userDetails.getAuthorities());

   SecurityContextHolder.getContext().setAuthentication(authentication);
   ```
   - Creates Spring Security authentication object
   - Stores in thread-local security context
   - Makes user available to controllers via `@AuthenticationPrincipal`

6. **Request Continuation**:
   ```java
   filterChain.doFilter(request, response);
   ```
   - Passes request to next filter or controller
   - Authentication now available downstream

**Why OncePerRequestFilter?**
- **Single Execution**: Runs only once per request
- **Performance**: Avoids duplicate processing
- **Thread Safety**: Each request has its own context

#### SecurityConfig - Security Rules Configuration

```java
package com.example.demo.config;

import com.example.demo.security.CustomUserDetailsService;
import com.example.demo.security.JwtAuthenticationEntryPoint;
import com.example.demo.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationEntryPoint unauthorizedHandler;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(CustomUserDetailsService userDetailsService,
                          JwtAuthenticationEntryPoint unauthorizedHandler,
                          JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.userDetailsService = userDetailsService;
        this.unauthorizedHandler = unauthorizedHandler;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors().and()  // Enable CORS
                .csrf().disable()  // Disable CSRF for stateless API
                .exceptionHandling().authenticationEntryPoint(unauthorizedHandler).and()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/auth/**").permitAll()  // Public auth endpoints
                        .anyRequest().authenticated()  // All other endpoints require auth
                );

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
```

**Security Configuration Logic:**

1. **Stateless Sessions**:
   ```java
   .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
   ```
   - No server-side session storage
   - Each request must include JWT

2. **CSRF Disabled**:
   ```java
   .csrf().disable()
   ```
   - Not needed for stateless JWT
   - CSRF requires session state

3. **Public Endpoints**:
   ```java
   .requestMatchers("/api/auth/**").permitAll()
   ```
   - Login and signup don't require authentication
   - Allows user registration

4. **Protected Endpoints**:
   ```java
   .anyRequest().authenticated()
   ```
   - All other requests need valid JWT

5. **Filter Ordering**:
   ```java
   http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
   ```
   - JWT filter runs before username/password filter
   - JWT takes precedence for authentication

**Why @EnableMethodSecurity?**
- Enables `@PreAuthorize`, `@PostAuthorize` annotations
- Allows method-level security rules
- Extends beyond URL-based security

### 6. DTOs - Data Transfer Objects

#### Why DTOs?
- **API Contract Definition**: Clear request/response structure
- **Data Protection**: Prevent over-posting and data leakage
- **Validation**: Input validation at API boundaries
- **Versioning**: Can evolve independently of entities

#### LoginRequest
```java
public class LoginRequest {
    @NotBlank
    private String usernameOrEmail;

    @NotBlank
    private String password;

    // Getters and setters
}
```

**Validation Logic:**
- `@NotBlank`: Ensures fields are provided
- Allows login with username OR email

#### SignupRequest
```java
public class SignupRequest {
    @NotBlank
    @Size(min = 3, max = 40)
    private String username;

    @NotBlank
    @Size(max = 40)
    @Email
    private String email;

    @NotBlank
    @Size(min = 6, max = 100)
    private String password;

    // Getters and setters
}
```

**Validation Logic:**
- `@Size`: Length constraints for security
- `@Email`: Format validation
- Comprehensive input validation

#### JwtResponse
```java
public class JwtResponse {
    private String token;
    private String type = "Bearer";

    public JwtResponse(String token) {
        this.token = token;
    }

    // Getters and setters
}
```

**Response Structure:**
- Standard JWT response format
- Includes token type for clarity

#### UserProfile
```java
public class UserProfile {
    private Long id;
    private String username;
    private String email;
    private Role role;

    public UserProfile(Long id, String username, String email, Role role) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
    }

    // Getters and setters
}
```

**Security Logic:**
- Excludes password field
- Safe for API responses
- Includes necessary user information

#### TaskRequest
```java
public class TaskRequest {
    @NotBlank
    private String title;

    private String description;

    // Getters and setters
}
```

**Validation Logic:**
- Title required, description optional
- Simple, focused on task creation

### 7. Application Configuration

#### application.yml - Configuration Logic

```yaml
spring:
  datasource:
    url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5432/demo}
    username: ${SPRING_DATASOURCE_USERNAME:demo}
    password: ${SPRING_DATASOURCE_PASSWORD:demo}
  jpa:
    hibernate:
      ddl-auto: update  # Auto-create/update tables
    show-sql: true     # Log SQL statements
    properties:
      hibernate:
        format_sql: true  # Pretty-print SQL
server:
  port: 8080
app:
  jwt:
    secret: ${APP_JWT_SECRET:change-me-in-production}
    expiration-ms: ${APP_JWT_EXPIRATION_MS:86400000}
```

**Configuration Logic:**

1. **Environment Variables**:
   - Allows different settings per environment
   - Defaults provided for development

2. **DDL Auto**:
   - `update`: Creates tables if missing
   - Modifies schema for entity changes
   - Convenient for development

3. **SQL Logging**:
   - `show-sql: true`: Logs all SQL statements
   - `format_sql: true`: Pretty-prints SQL
   - Helpful for debugging

4. **JWT Configuration**:
   - Secret key for token signing
   - Token expiration time (24 hours default)

#### Docker Compose - Container Orchestration

```yaml
version: '3.9'
services:
  app:
    build: .
    ports:
      - 8080:8080
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://db:5432/demo
      SPRING_DATASOURCE_USERNAME: demo
      SPRING_DATASOURCE_PASSWORD: demo
    depends_on:
      - db
  db:
    image: postgres:15-alpine
    restart: unless-stopped
    environment:
      POSTGRES_DB: demo
      POSTGRES_USER: demo
      POSTGRES_PASSWORD: demo
    ports:
      - 5432:5432
    volumes:
      - pgdata:/var/lib/postgresql/data

volumes:
  pgdata:
```

**Container Logic:**

1. **Service Dependencies**:
   ```yaml
   depends_on:
     - db
   ```
   - Ensures database starts before app
   - Prevents connection failures

2. **Environment Variables**:
   - App connects to `db` service (not localhost)
   - Database credentials for both services

3. **Volume Persistence**:
   ```yaml
   volumes:
     - pgdata:/var/lib/postgresql/data
   ```
   - Data survives container restarts
   - Named volume for data persistence

4. **Port Mapping**:
   - App: `8080:8080` (host:container)
   - DB: `5432:5432` (for external access)

### 8. Build Configuration

#### pom.xml - Dependency Management

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.example</groupId>
    <artifactId>spring-boot-demo</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <packaging>jar</packaging>

    <properties>
        <java.version>17</java.version>
        <spring.boot.version>3.2.3</spring.boot.version>
        <jjwt.version>0.11.5</jjwt.version>
    </properties>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-dependencies</artifactId>
                <version>${spring.boot.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <dependencies>
        <!-- Spring Boot Starters -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <!-- Database -->
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
        </dependency>

        <!-- JWT -->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>${jjwt.version}</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>

        <!-- Testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

**Dependency Analysis:**

1. **Spring Boot Starters**:
   - `spring-boot-starter-web`: REST API support
   - `spring-boot-starter-data-jpa`: Database access
   - `spring-boot-starter-security`: Authentication
   - `spring-boot-starter-validation`: Input validation

2. **Database Driver**:
   - `postgresql`: JDBC driver for PostgreSQL

3. **JWT Dependencies**:
   - `jjwt-api`: Main JWT library
   - `jjwt-impl`: Runtime implementation
   - `jjwt-jackson`: JSON support

4. **Build Plugin**:
   - `spring-boot-maven-plugin`: Creates executable JAR

**Version Management:**
- Properties centralize version numbers
- Easy to update all related dependencies
- Dependency management ensures compatibility

#### Dockerfile - Container Build Logic

```dockerfile
FROM eclipse-temurin:17-jdk-alpine  # Base image with Java 17

ARG JAR_FILE=target/spring-boot-demo-0.0.1-SNAPSHOT.jar
COPY ${JAR_FILE} app.jar  # Copy built JAR

EXPOSE 8080  # Expose application port
ENTRYPOINT ["java","-jar","/app.jar"]  # Run application
```

**Docker Build Logic:**

1. **Base Image**:
   - `eclipse-temurin:17-jdk-alpine`: Official Java 17 image
   - Alpine Linux for small size

2. **JAR Copy**:
   - `ARG JAR_FILE`: Build argument for JAR location
   - `COPY`: Copies JAR into container

3. **Port Exposure**:
   - `EXPOSE 8080`: Documents container port

4. **Entry Point**:
   - `ENTRYPOINT`: Defines how container starts
   - Runs Spring Boot application

### 9. Maven Wrapper - Build Tool Independence

#### mvnw.cmd - Windows Wrapper Script

```batch
@echo off
setlocal

set DIR=%~dp0
set MAVEN_PROJECTBASEDIR=%DIR:~0,-1%  # Remove trailing backslash

set JAVA_CMD=%JAVA_HOME%\bin\java.exe
if not defined JAVA_HOME (
  set JAVA_CMD=C:\Program Files\Java\jdk-17\bin\java.exe  # Fallback to known location
)

"%JAVA_CMD%" -Dmaven.multiModuleProjectDirectory="%MAVEN_PROJECTBASEDIR%" -cp "%DIR%\.mvn\wrapper\maven-wrapper.jar" org.apache.maven.wrapper.MavenWrapperMain %*
```

**Wrapper Logic:**

1. **Directory Detection**:
   ```batch
   set DIR=%~dp0
   set MAVEN_PROJECTBASEDIR=%DIR:~0,-1%
   ```
   - `%~dp0`: Script directory
   - Removes trailing backslash for property

2. **Java Detection**:
   ```batch
   set JAVA_CMD=%JAVA_HOME%\bin\java.exe
   if not defined JAVA_HOME (
     set JAVA_CMD=C:\Program Files\Java\jdk-17\bin\java.exe
   )
   ```
   - Uses JAVA_HOME if set
   - Falls back to known Java 17 location

3. **Maven Execution**:
   - Downloads Maven if not present
   - Runs with project-specific classpath
   - Passes all arguments to Maven

**Why Maven Wrapper?**
- **No Global Installation**: Works without Maven installed
- **Version Consistency**: Uses specific Maven version
- **Cross-Platform**: Works on Windows, Linux, macOS
- **Project-Specific**: Each project can use different Maven version

## Summary

This Spring Boot demo project demonstrates production-ready patterns:

### **Code Logic Highlights:**
- **Layered Architecture**: Clear separation of concerns
- **JWT Security**: Stateless authentication with proper validation
- **Entity Relationships**: JPA mappings with lazy loading
- **Service Abstraction**: Business logic centralization
- **REST API Design**: Proper HTTP methods and status codes
- **Data Validation**: Multi-layer input validation
- **Error Handling**: Graceful exception management
- **Configuration Management**: Environment-based settings

### **Security Logic:**
- Password hashing with BCrypt
- JWT token signing and validation
- Role-based access control
- Data exposure prevention
- SQL injection prevention via JPA

### **Performance Logic:**
- Lazy loading for relationships
- Database query optimization
- Stateless architecture
- Container optimization

### **Maintainability Logic:**
- Dependency injection
- Interface-based design
- Configuration externalization
- Comprehensive documentation

This codebase serves as an excellent template for building secure, scalable REST APIs with Spring Boot.
- **Foreign Key**: `@JoinColumn` establishes relationship with User
- **JSON Serialization**: `@JsonIgnoreProperties` prevents Hibernate proxy serialization issues

#### Role Enum
```java
public enum Role {
    ROLE_USER,
    ROLE_ADMIN
}
```

**Logic & Purpose:**
- **Type Safety**: Prevents invalid role assignments
- **Spring Security Integration**: Used by `@Enumerated` for database storage

### 2. Repository Layer (`src/main/java/com/example/demo/repository/`)

#### UserRepository
```java
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByUsernameOrEmail(String username, String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
```

**Logic & Purpose:**
- **Spring Data JPA**: Provides CRUD operations without implementation
- **Custom Queries**: `findByUsernameOrEmail` enables flexible authentication
- **Existence Checks**: `existsByUsername/Email` validate uniqueness before creation
- **Optional Returns**: Prevents null pointer exceptions

#### TaskRepository
```java
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByOwner(User owner);
}
```

**Logic & Purpose:**
- **Relationship Queries**: `findByOwner` retrieves tasks for specific users
- **Security**: Ensures users can only access their own tasks

### 3. Service Layer (`src/main/java/com/example/demo/service/`)

#### Why Service Layer?
- **Business Logic Centralization**: All business rules in one place
- **Transaction Management**: `@Transactional` ensures data consistency
- **Reusability**: Services can be used by multiple controllers
- **Testing**: Easy to mock dependencies for unit testing

#### AuthService
```java
@Service
public class AuthService {
    public String authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsernameOrEmail(),
                        loginRequest.getPassword()
                )
        );
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        return tokenProvider.generateToken(principal);
    }

    public User registerUser(SignupRequest signupRequest) {
        User user = new User(
                signupRequest.getUsername(),
                signupRequest.getEmail(),
                passwordEncoder.encode(signupRequest.getPassword()),
                Role.ROLE_USER
        );
        return userRepository.save(user);
    }
}
```

**Logic & Purpose:**
- **Authentication**: Uses Spring Security's `AuthenticationManager`
- **Token Generation**: Creates JWT tokens for authenticated users
- **Password Encoding**: `BCryptPasswordEncoder` securely hashes passwords
- **User Registration**: Creates new users with default ROLE_USER

#### UserService
```java
@Service
public class UserService {
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    // Additional user-related business logic
}
```

**Logic & Purpose:**
- **Data Access Abstraction**: Controllers don't directly access repositories
- **Business Rules**: Can add validation, caching, or transformation logic
- **Error Handling**: Centralized exception management

#### TaskService
```java
@Service
public class TaskService {
    public List<Task> findTasksForUser(User owner) {
        return taskRepository.findByOwner(owner);
    }

    public Task createTask(Task task) {
        return taskRepository.save(task);
    }
}
```

**Logic & Purpose:**
- **Authorization**: Ensures tasks are created with correct ownership
- **Business Validation**: Can add task-specific rules (e.g., max tasks per user)

#### DataSeeder
```java
@Component
public class DataSeeder implements CommandLineRunner {
    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            // Create sample users and tasks
        }
    }
}
```

**Logic & Purpose:**
- **Database Initialization**: Populates sample data on startup
- **Demo Ready**: Provides test accounts and data
- **Conditional Seeding**: Only runs if database is empty

### 4. Controller Layer (`src/main/java/com/example/demo/controller/`)

#### Why Controllers?
- **HTTP Mapping**: Convert HTTP requests to method calls
- **Response Formatting**: Structure API responses
- **Validation**: `@Valid` ensures request data integrity
- **Error Handling**: Centralized exception management

#### AuthController
```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @PostMapping("/login")
    public ResponseEntity<JwtResponse> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        String token = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok(new JwtResponse(token));
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse> registerUser(@Valid @RequestBody SignupRequest signupRequest) {
        User user = authService.registerUser(signupRequest);
        return ResponseEntity.ok(new ApiResponse(true, "User registered successfully."));
    }
}
```

**Logic & Purpose:**
- **Public Endpoints**: No authentication required for login/signup
- **Token Response**: Returns JWT for successful authentication
- **Validation**: `@Valid` ensures proper request format

#### UserController
```java
@RestController
@RequestMapping("/api/users")
public class UserController {
    @GetMapping("/me")
    public ResponseEntity<UserProfile> getCurrentUser(@AuthenticationPrincipal UserPrincipal currentUser) {
        return userRepository.findById(currentUser.getId())
                .map(user -> ResponseEntity.ok(new UserProfile(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getRole()
                )))
                .orElse(ResponseEntity.notFound().build());
    }
}
```

**Logic & Purpose:**
- **Protected Endpoint**: Requires authentication
- **Current User**: `@AuthenticationPrincipal` injects authenticated user
- **Data Protection**: Returns `UserProfile` (no password) instead of full `User`

#### TaskController
```java
@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    @GetMapping
    public ResponseEntity<List<Task>> getMyTasks(@AuthenticationPrincipal UserPrincipal currentUser) {
        return userRepository.findById(currentUser.getId())
                .map(taskService::findTasksForUser)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Task> createTask(@AuthenticationPrincipal UserPrincipal currentUser,
                                           @Valid @RequestBody TaskRequest request) {
        return userRepository.findById(currentUser.getId())
                .map(owner -> {
                    Task task = new Task(request.getTitle(), request.getDescription(), owner);
                    return ResponseEntity.ok(taskService.createTask(task));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
```

**Logic & Purpose:**
- **Authorization**: Only authenticated users can access tasks
- **Ownership**: Tasks automatically assigned to current user
- **Validation**: `@Valid` ensures task data is valid

### 5. Security Configuration (`src/main/java/com/example/demo/security/`)

#### Why JWT Authentication?
- **Stateless**: No server-side session storage
- **Scalable**: Works with multiple application instances
- **Secure**: Cryptographically signed tokens
- **Flexible**: Can contain user claims and expiration

#### JwtTokenProvider
```java
@Component
public class JwtTokenProvider {
    public String generateToken(UserPrincipal userPrincipal) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .setSubject(userPrincipal.getUsername())
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String getUsernameFromToken(String token) {
        // Extract username from JWT
    }

    public boolean validateToken(String authToken) {
        // Verify token signature and expiration
    }
}
```

**Logic & Purpose:**
- **Token Creation**: Generates signed JWT with user info and expiration
- **Token Validation**: Verifies signature and checks expiration
- **Username Extraction**: Gets username from valid tokens

#### JwtAuthenticationFilter
```java
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = getJwtFromRequest(request);

        if (StringUtils.hasText(token) && tokenProvider.validateToken(token)) {
            String username = tokenProvider.getUsernameFromToken(token);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }
}
```

**Logic & Purpose:**
- **Request Interception**: Checks every HTTP request for JWT
- **Token Extraction**: Gets Bearer token from Authorization header
- **Authentication Setup**: Creates Spring Security authentication context
- **Security Context**: Makes authenticated user available to controllers

#### SecurityConfig
```java
@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors().and()
                .csrf().disable()
                .exceptionHandling().authenticationEntryPoint(unauthorizedHandler).and()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/auth/**").permitAll()
                        .anyRequest().authenticated()
                );

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
```

**Logic & Purpose:**
- **Stateless Sessions**: No server-side session storage
- **CORS Support**: Allows cross-origin requests
- **CSRF Disabled**: Not needed for stateless JWT
- **Public Auth Endpoints**: Login/signup don't require authentication
- **Filter Chain**: JWT filter runs before username/password authentication

### 6. DTOs (`src/main/java/com/example/demo/dto/`)

#### Why DTOs?
- **Data Transfer**: Safe data exchange between layers
- **API Contract**: Defines exact API request/response structure
- **Security**: Prevents over-posting and data leakage
- **Validation**: Request validation at API boundaries

#### LoginRequest
```java
public class LoginRequest {
    @NotBlank
    private String usernameOrEmail;
    @NotBlank
    private String password;
}
```

#### SignupRequest
```java
public class SignupRequest {
    @NotBlank
    @Size(min = 3, max = 40)
    private String username;
    // ... other fields with validation
}
```

#### JwtResponse
```java
public class JwtResponse {
    private String token;
    private String type = "Bearer";
}
```

#### UserProfile
```java
public class UserProfile {
    private Long id;
    private String username;
    private String email;
    private Role role;
}
```

## Technology Stack & Dependencies

### Core Dependencies (pom.xml)
```xml
<!-- Spring Boot Starters -->
<spring-boot-starter-web> - REST API support
<spring-boot-starter-data-jpa> - Database access
<spring-boot-starter-security> - Authentication & authorization
<spring-boot-starter-validation> - Request validation

<!-- Database -->
<postgresql> - PostgreSQL JDBC driver

<!-- JWT -->
<jjwt-api>, <jjwt-impl>, <jjwt-jackson> - JWT token handling
```

### Why These Dependencies?
- **Spring Boot Starters**: Pre-configured dependency bundles
- **PostgreSQL**: Robust, open-source relational database
- **JJWT**: Industry-standard JWT library
- **Validation**: Bean validation for request data

## Configuration & Environment

### application.yml
```yaml
spring:
  datasource:
    url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5432/demo}
    username: ${SPRING_DATASOURCE_USERNAME:demo}
    password: ${SPRING_DATASOURCE_PASSWORD:demo}
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true

app:
  jwt:
    secret: ${APP_JWT_SECRET:change-me-in-production}
    expiration-ms: ${APP_JWT_EXPIRATION_MS:86400000}
```

**Logic & Purpose:**
- **Environment Variables**: Configurable for different environments
- **DDL Auto**: `update` creates/modifies tables automatically
- **SQL Logging**: `show-sql: true` for development debugging
- **JWT Config**: Secret key and expiration time

### Docker Compose
```yaml
version: '3.9'
services:
  app:
    build: .
    ports:
      - 8080:8080
    environment:
      # Environment variables for database and JWT
    depends_on:
      - db
  db:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: demo
      POSTGRES_USER: demo
      POSTGRES_PASSWORD: demo
```

**Logic & Purpose:**
- **Multi-container**: Separate app and database containers
- **Port Mapping**: Exposes app on host port 8080
- **Dependencies**: Ensures database starts before app
- **Environment**: Configurable via environment variables

## API Documentation

### Authentication Endpoints
- `POST /api/auth/signup` - User registration
- `POST /api/auth/login` - User authentication (returns JWT)

### Protected Endpoints
- `GET /api/users/me` - Get current user profile
- `GET /api/tasks` - List user's tasks
- `POST /api/tasks` - Create new task

### Sample API Usage
```bash
# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"usernameOrEmail":"admin","password":"admin123"}'

# Use returned token for authenticated requests
curl -H "Authorization: Bearer <token>" \
  http://localhost:8080/api/tasks
```

## Development & Deployment

### Local Development
1. **Prerequisites**: Java 17, Maven/Docker
2. **Build**: `./mvnw clean package`
3. **Run**: `docker compose up --build`
4. **Test**: Use provided API endpoints

### Production Deployment
1. **Environment Variables**: Set secure JWT secret and database credentials
2. **Database**: Use production PostgreSQL instance
3. **SSL/TLS**: Enable HTTPS in production
4. **Monitoring**: Add health checks and metrics

## Demo Day Content

### Project Showcase Points
1. **Clean Architecture**: Demonstrate layered separation
2. **Security Implementation**: JWT authentication flow
3. **Database Design**: Entity relationships and constraints
4. **API Design**: RESTful endpoint structure
5. **Containerization**: Docker Compose setup
6. **Data Seeding**: Automatic sample data population

### Live Demo Script
1. **Setup**: Start Docker Compose
2. **Registration**: Create new user account
3. **Authentication**: Login and receive JWT
4. **Task Management**: Create and list tasks
5. **Security**: Show protected endpoints require authentication

### Key Learning Outcomes
- Spring Boot application structure
- JWT authentication implementation
- Service layer pattern benefits
- JPA entity relationships
- Docker containerization
- REST API design principles

## Conclusion

This Spring Boot demo project demonstrates industry-standard practices for building secure, scalable REST APIs. The combination of JWT authentication, service layer architecture, and containerized deployment provides a solid foundation for real-world applications.

The project is intentionally kept simple for educational purposes while maintaining production-ready patterns and security practices.