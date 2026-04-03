# General Requirements for All Projects

**Precondition:** Mandatory passing of tests in Autocode according to the project description.

## Core Requirements
It is necessary to develop a Spring Boot application with a Front-End part, including the following:

### 1. Technologies to Use:
* **Spring Data JPA:**
    * Repositories.
    * Implementation of custom queries.
* **Spring Security:**
    * Authentication strategies: In-Memory Authentication and Database-backed Authentication.
    * Authorization & Access Control: Role-based access control (RBAC), Method-level security, and URL-based security.
    * Security implementation: Enforce strong password policies.
    * Security implementation: Enable/Disable CSRF protection and disable exposing stack traces & detailed error messages.
* **DTOs (Data Transfer Objects):**
    * Completeness depends on the domain.
* **SQL Scripts for Initial Data:**
    * Script-based, without using `ConsoleRunner`.

### 2. Features to Implement:
* **UI Internationalization:**
    * English and local language support.
    * Interface coverage in different languages.
    * Error message display considering the interface language.
* **Data Validation:**
    * Implementation of validation in Controllers.
    * Implementation of DTO validation rules, correctness, and data constraints.
    * Implementation of custom validation rules.
    * Highlighting of validation errors by form fields.
* **Exception Handling:**
    * Implementation of custom exceptions for specific handling or detailing.
    * Implementation of a global exception handler.
    * Error page setup.
* **Logging:**
    * Covers business logic events, errors, and security events.
    * Implementation of messages of various levels, including Debug.
* **Database Configuration:**
    * Embedded H2 or similar.
    * Implementation for testing stage (in-memory).
    * Implementation for production (any not in-memory).
* **Unit Testing:**
    * Cover Services.
    * Maximum code coverage with tests.
* **Order Management:**
    * Implementation of functional requirements.

## Nice to Have (Optional Implementation):
1. Searching, Pagination & Sorting.
2. Stateless authentication (JWT-based) to avoid session management issues.
3. Use BCrypt for password hashing (`BCryptPasswordEncoder`).
4. Unit Testing for Controllers.

---

# Tools & Recommendations (All Projects)

We suggest you use the following tools or frameworks to implement projects:
1. **Lombok**.
2. **ModelMapper**.
3. **AOP (Aspect-Oriented Programming)** for implementing logging.
4. **Thymeleaf** or another template engine for the front-end part.

### Recommended Spring Security Implementations

* **Authentication Strategies:**
    * Use In-Memory Authentication for quick setup/testing.
    * Support Database-backed Authentication (Store users in DB via Spring Security & JPA).
    * (Optional) Use OAuth2 for third-party authentication (Google, Facebook, etc.).
* **Authorization & Access Control:**
    * Role-based access control (RBAC) like ADMIN, EMPLOYEE, CUSTOMER.
    * Method-level security using `@PreAuthorize`, `@PostAuthorize`, `@Secured`.
    * URL-based security defined in `SecurityFilterChain`.
    * (Optional) Custom security expressions (e.g., checking ownership of an entity).
* **Password Security:**
    * Enforce strong password policies (Min length, special characters, etc.).
    * (Optional) Allow password reset functionality.
* **Session & Token Management (Optional):**
    * Set session timeouts and limits for non-JWT implementations.
    * Implement refresh tokens for long-lived authentication sessions.
* **Security Best Practices:**
    * Enable/Disable CSRF protection.
    * Disable exposing stack traces & detailed error messages.
    * (Optional) Use HTTPS for secure communication.
    * (Optional) Limit failed login attempts to prevent brute-force attacks.