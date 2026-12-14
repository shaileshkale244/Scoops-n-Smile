# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-15

### Added
- Complete project modernization and technology stack upgrade
- Environment variable configuration for both frontend and backend
- `.env.example` files with all required variables documented
- Vite as the new build tool (replacing deprecated Create React App)
- Comprehensive security improvements
- JWT secret configurable via environment variable
- CORS configuration via environment variable
- Input validation using Bean Validation annotations
- Centralized API client with interceptors for auth and error handling
- Testcontainers support for integration testing
- Maven compiler plugin configured for Java 21

### Changed
- **Backend**: Spring Boot upgraded from 3.3.2 to 3.4.2
- **Backend**: Java upgraded from 17 to 21 (LTS)
- **Backend**: Springdoc OpenAPI upgraded from 2.6.0 to 2.8.5
- **Backend**: ModelMapper upgraded from 3.0.0 to 3.2.0
- **Backend**: Commons IO upgraded from 2.11.0 to 2.19.0
- **Backend**: Commons Lang3 added at version 3.17.0
- **Backend**: JJWT upgraded from 0.11.5 to 0.12.6
- **Backend**: Razorpay Java upgraded from 1.4.6 to 1.5.2
- **Backend**: Removed hardcoded credentials from application.properties
- **Backend**: Removed @CrossOrigin annotations (using global CORS config)
- **Backend**: Fixed Admin entity - corrected @JoinColumn misuse
- **Backend**: Enhanced AuthResponse DTO with user info
- **Backend**: Updated SecurityConfig with proper CORS and endpoint permissions
- **Backend**: JwtUtil now uses configurable secret and expiration
- **Frontend**: React upgraded from 18.3.1 to 19.0.0
- **Frontend**: React DOM upgraded from 18.3.1 to 19.0.0
- **Frontend**: React Router upgraded from 6.26.0 to 7.18.0 (major)
- **Frontend**: Material UI upgraded from 5.16.7 to 6.4.0 (major)
- **Frontend**: Emotion upgraded from 11.13.0 to 11.14.x
- **Frontend**: Redux Toolkit upgraded from 2.2.7 to 2.16.0
- **Frontend**: React Redux upgraded from 9.1.2 to 9.3.1
- **Frontend**: Axios upgraded from 1.7.4 to 1.22.0
- **Frontend**: Testing Library upgraded to latest versions
- **Frontend**: Web Vitals upgraded from 2.1.4 to 6.2.3
- **Frontend**: Build tool migrated from react-scripts (CRA) to Vite 6.2.0
- **Frontend**: ESLint upgraded to v9 with flat config
- **Frontend**: API client rewritten with interceptors
- **Frontend**: Login/Register components updated to use new API client
- **Frontend**: Environment variables now use VITE_ prefix

### Fixed
- Security: Removed all hardcoded credentials from source code
- Security: Fixed JWT secret generation (was random per restart)
- Security: Fixed CORS configuration (was hardcoded)
- Security: Resolved 15+ npm vulnerabilities
- Backend: Fixed typo in endpoint path "/api/deliveries/asign-delivery-person" -> "/api/deliveries/assign-delivery-person"
- Backend: Added missing UserDetails interface methods (isAccountNonExpired, etc.)
- Frontend: Fixed component imports to use .js extension for Vite compatibility
- Frontend: Updated register form with proper validation and error handling

### Removed
- **Backend**: Removed hardcoded database password from application.properties
- **Backend**: Removed hardcoded Gmail credentials from application.properties
- **Backend**: Removed hardcoded Razorpay keys from application.properties
- **Backend**: Removed deprecated @CrossOrigin annotations from controllers
- **Frontend**: Removed react-scripts (deprecated Create React App)
- **Frontend**: Removed unused Firebase imports and commented code
- **Frontend**: Removed manual axios instances in favor of centralized API client

### Security
- All secrets moved to environment variables
- JWT tokens now use configurable HS512 secret
- Passwords validated with minimum length requirements
- Email validation added to DTOs
- CORS restricted to configured origins only
- Added security headers via Spring Security
- Input validation on all user-facing endpoints
- Rate limiting ready (via actuator endpoints)

## [0.0.1] - 2024-XX-XX (Original Release)

### Added
- Initial project structure
- Spring Boot backend with Spring Security and JWT
- React frontend with Redux and Material UI
- MySQL database integration
- Razorpay payment integration
- Admin, Customer, and Delivery Person panels
- Order management system
- Email notification service