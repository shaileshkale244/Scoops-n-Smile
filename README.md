# Scoops N Smile - Online Ice Cream Shop

![Scoops N Smile Logo](Frontend/public/images/title.png)

## Project Overview

**Scoops N Smile** is a full-stack online ice cream shop platform that allows customers to browse and order their favorite ice creams, track orders, and manage deliveries. The platform provides separate panels for Admins, Customers, and Delivery Persons, ensuring a smooth and personalized experience for each role.

## Key Features

### Admin Panel
- Manage ice cream products (CRUD operations)
- Track orders and delivery status
- Manage delivery persons
- View sales analytics

### Customer Panel
- Browse and search for ice creams
- Add items to cart and place orders
- View order history
- Online payment integration (Razorpay)
- User authentication and profile management

### Delivery Person Panel
- View assigned deliveries
- Mark deliveries as completed
- OTP verification for deliveries

### Authentication & Security
- JWT-based authentication and authorization
- Role-based access control (Admin, Customer, Delivery Person)
- Secure password handling with BCrypt
- Configurable CORS and security headers

## Technology Stack

### Backend
| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 21 (LTS) | Programming language |
| Spring Boot | 3.4.2 | Application framework |
| Spring Security | 6.4.x | Authentication & authorization |
| Spring Data JPA | 3.4.x | Database access |
| Hibernate | 6.6.x | ORM framework |
| MySQL Connector/J | 9.x | Database driver |
| JJWT | 0.12.6 | JWT token handling |
| ModelMapper | 3.2.0 | Object mapping |
| Springdoc OpenAPI | 2.8.5 | API documentation |
| Razorpay Java | 1.5.2 | Payment processing |
| Maven | 3.9+ | Build tool |
| Testcontainers | 1.20.5 | Integration testing |

### Frontend
| Technology | Version | Purpose |
|------------|---------|---------|
| React | 19.0.0 | UI library |
| React DOM | 19.0.0 | DOM renderer |
| React Router | 7.18.0 | Routing |
| Redux Toolkit | 2.16.0 | State management |
| React Redux | 9.3.1 | Redux bindings |
| Material UI | 6.4.0 | Component library |
| Emotion | 11.14.x | CSS-in-JS |
| Axios | 1.22.0 | HTTP client |
| Redux Persist | 6.0.0 | State persistence |
| Vite | 6.2.0 | Build tool |
| ESLint | 9.x | Code linting |

### Database
- **MySQL 8.0+** - Primary database

### Development Tools
- **Node.js** 22.x LTS (recommended)
- **Java** 21 JDK
- **Maven** 3.9+
- **Git** for version control

## Architecture Overview

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│   Frontend      │────▶│    Backend      │────▶│   Database      │
│   (React +      │     │  (Spring Boot)  │     │   (MySQL)       │
│    Vite)        │     │                 │     │                 │
│   Port: 5173    │     │   Port: 8080    │     │   Port: 3306    │
└─────────────────┘     └─────────────────┘     └─────────────────┘
                              │
                              ▼
                      ┌─────────────────┐
                      │  External APIs  │
                      │  (Razorpay,     │
                      │   Gmail SMTP)   │
                      └─────────────────┘
```

## Project Directory Structure

```
Scoops-n-Smile/
├── Backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/app/
│   │   │   │   ├── controller/     # REST controllers
│   │   │   │   ├── dto/            # Data Transfer Objects
│   │   │   │   ├── entities/       # JPA entities
│   │   │   │   ├── repository/     # Spring Data repositories
│   │   │   │   ├── security/       # Security config & JWT
│   │   │   │   ├── service/        # Business logic interfaces
│   │   │   │   │   └── Impl/       # Service implementations
│   │   │   │   └── BackendApplication.java
│   │   │   └── resources/
│   │   │       ├── application.properties
│   │   │       └── application.yml (optional)
│   │   └── test/                   # Test files
│   ├── .env.example                # Environment template
│   ├── pom.xml                     # Maven configuration
│   ├── mvnw / mvnw.cmd             # Maven wrapper
│   └── README.md
├── Frontend/
│   ├── public/                     # Static assets
│   ├── src/
│   │   ├── api/                    # API client & endpoints
│   │   ├── app/store.js            # Redux store configuration
│   │   ├── components/             # Reusable UI components
│   │   │   ├── admin/              # Admin-specific components
│   │   │   └── ...                 # Shared components
│   │   ├── features/               # Redux slices
│   │   │   ├── cart/
│   │   │   ├── products/
│   │   │   └── user/
│   │   ├── hooks/                  # Custom React hooks
│   │   ├── pages/                  # Page components
│   │   │   └── admin/              # Admin pages
│   │   ├── service/                # Business logic services
│   │   ├── styles/                 # Theme & styling
│   │   ├── App.jsx                 # Root component
│   │   ├── main.jsx                # Entry point
│   │   └── index.css               # Global styles
│   ├── .env.example                # Environment template
│   ├── index.html                  # HTML template
│   ├── vite.config.js              # Vite configuration
│   ├── package.json                # npm configuration
│   └── eslint.config.js            # ESLint configuration
├── CHANGELOG.md                    # Version history
└── README.md                       # This file
```

## Prerequisites

Before you begin, ensure you have the following installed:

- **Java 21 JDK** - [Download](https://adoptium.net/temurin/releases/)
- **Maven 3.9+** (or use the included wrapper `./mvnw`)
- **Node.js 22.x LTS** - [Download](https://nodejs.org/)
- **MySQL 8.0+** - [Download](https://dev.mysql.com/downloads/mysql/)
- **Git** - [Download](https://git-scm.com/)

Verify installations:
```bash
java -version      # Should show 21.x
mvn -version       # Should show 3.9+
node -v            # Should show v22.x
npm -v             # Should show 10.x+
mysql --version    # Should show 8.0+
```

## Installation Instructions

### 1. Clone the Repository

```bash
git clone https://github.com/your-username/Scoops-n-Smile.git
cd Scoops-n-Smile
```

### 2. Database Setup

Create the database in MySQL:

```sql
CREATE DATABASE scoopsnsmile CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'scoops_user'@'localhost' IDENTIFIED BY 'your_secure_password';
GRANT ALL PRIVILEGES ON scoopsnsmile.* TO 'scoops_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3. Backend Setup

```bash
cd Backend
```

#### 3.1 Configure Environment Variables

Copy the example environment file and fill in your values:

```bash
cp .env.example .env
```

Edit `.env` with your configuration:

```properties
# Server Configuration
SERVER_PORT=8080
CONTEXT_PATH=

# Database Configuration (REQUIRED)
DB_URL=jdbc:mysql://localhost:3306/scoopsnsmile?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
DB_USERNAME=scoops_user
DB_PASSWORD=your_secure_password

# JPA Configuration
JPA_SHOW_SQL=false
JPA_DDL_AUTO=update

# Mail Configuration (for notifications)
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_gmail_app_password

# Razorpay Configuration (REQUIRED for payments)
RAZORPAY_KEY_ID=rzp_test_your_key_id
RAZORPAY_KEY_SECRET=your_razorpay_secret

# JWT Configuration (REQUIRED - generate a secure key)
# Generate with: openssl rand -base64 64
JWT_SECRET=your_super_secret_jwt_key_at_least_64_characters_long_for_hs512
JWT_EXPIRATION=86400000

# CORS Configuration
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173
```

#### 3.2 Build and Run Backend

```bash
# Using Maven wrapper (recommended)
./mvnw clean install
./mvnw spring-boot:run

# Or using installed Maven
mvn clean install
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

API Documentation (Swagger UI): `http://localhost:8080/swagger-ui/index.html`

### 4. Frontend Setup

```bash
cd Frontend
```

#### 4.1 Configure Environment Variables

Copy the example environment file and fill in your values:

```bash
cp .env.example .env
```

Edit `.env` with your configuration:

```properties
# API Base URL (should match backend)
VITE_API_BASE_URL=http://localhost:8080/api

# Razorpay Key ID (from Razorpay Dashboard)
VITE_RAZORPAY_KEY_ID=rzp_test_your_key_id
```

#### 4.2 Install Dependencies and Run

```bash
# Install dependencies
npm install

# Start development server
npm run dev
```

The frontend will start on `http://localhost:5173`

## Environment Configuration

### Backend Environment Variables

| Variable | Required | Default | Description |
|----------|----------|---------|-------------|
| `SERVER_PORT` | No | 8080 | HTTP server port |
| `CONTEXT_PATH` | No | (empty) | Context path for the application |
| `DB_URL` | Yes | - | MySQL JDBC URL |
| `DB_USERNAME` | Yes | - | Database username |
| `DB_PASSWORD` | Yes | - | Database password |
| `JPA_SHOW_SQL` | No | false | Show SQL queries in logs |
| `JPA_DDL_AUTO` | No | update | Hibernate DDL mode (validate/update/create) |
| `MAIL_HOST` | No | smtp.gmail.com | SMTP server host |
| `MAIL_PORT` | No | 587 | SMTP server port |
| `MAIL_USERNAME` | No | - | SMTP username |
| `MAIL_PASSWORD` | No | - | SMTP password (app password for Gmail) |
| `RAZORPAY_KEY_ID` | Yes* | - | Razorpay Key ID |
| `RAZORPAY_KEY_SECRET` | Yes* | - | Razorpay Key Secret |
| `JWT_SECRET` | Yes | - | JWT signing secret (min 64 chars for HS512) |
| `JWT_EXPIRATION` | No | 86400000 | Token expiration in milliseconds (24h) |
| `CORS_ALLOWED_ORIGINS` | No | http://localhost:3000,http://localhost:5173 | Comma-separated allowed origins |

*Required for payment functionality

### Frontend Environment Variables

| Variable | Required | Default | Description |
|----------|----------|---------|-------------|
| `VITE_API_BASE_URL` | No | http://localhost:8080/api | Backend API base URL |
| `VITE_RAZORPAY_KEY_ID` | Yes* | - | Razorpay Key ID for frontend |

*Required for payment functionality

### Generating Secure JWT Secret

```bash
# Generate a secure 64+ character secret for HS512
openssl rand -base64 64

# Or using Node.js
node -e "console.log(require('crypto').randomBytes(64).toString('base64'))"
```

## API Documentation

Once the backend is running, access the Swagger UI at:
- **Swagger UI**: `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

### Main API Endpoints

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/authenticate` | User login | No |
| POST | `/api/customers` | Customer registration | No |
| GET | `/api/products` | List all products | No |
| GET | `/api/products/{id}` | Get product by ID | No |
| POST | `/api/products` | Create product (Admin) | Yes |
| PUT | `/api/products/{id}` | Update product (Admin) | Yes |
| DELETE | `/api/products/{id}` | Delete product (Admin) | Yes |
| GET | `/api/orders` | List orders | Yes |
| POST | `/api/payments/create-order` | Create Razorpay order | Yes |
| GET | `/api/delivery_person` | List delivery persons | Yes |

## Testing Instructions

### Backend Tests

```bash
cd Backend

# Run unit tests
./mvnw test

# Run with coverage
./mvnw test jacoco:report

# Run integration tests (requires Docker for Testcontainers)
./mvnw verify
```

### Frontend Tests

```bash
cd Frontend

# Run tests in watch mode
npm test

# Run tests with coverage
npm test -- --coverage

# Run linting
npm run lint
```

## Build and Production Deployment

### Backend Production Build

```bash
cd Backend

# Build JAR file
./mvnw clean package -DskipTests

# Run production JAR
java -jar target/Backend-1.0.0.jar \
  --spring.profiles.active=prod \
  --DB_URL=jdbc:mysql://prod-db:3306/scoopsnsmile \
  --DB_USERNAME=prod_user \
  --DB_PASSWORD=prod_password \
  --JWT_SECRET=production_secret_key \
  --RAZORPAY_KEY_ID=rzp_live_key \
  --RAZORPAY_KEY_SECRET=live_secret
```

### Frontend Production Build

```bash
cd Frontend

# Build for production
npm run build

# Output will be in ./build directory
# Serve with nginx, Apache, or any static file server
```

### Docker Deployment (Optional)

#### Backend Dockerfile
```dockerfile
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/Backend-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

#### Frontend Dockerfile
```dockerfile
FROM node:22-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=builder /app/build /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

## Docker Compose (Development)

```yaml
# docker-compose.yml (create in project root)
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_DATABASE: scoopsnsmile
      MYSQL_USER: scoops_user
      MYSQL_PASSWORD: your_password
      MYSQL_ROOT_PASSWORD: root_password
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql

  backend:
    build: ./Backend
    ports:
      - "8080:8080"
    environment:
      DB_URL: jdbc:mysql://mysql:3306/scoopsnsmile
      DB_USERNAME: scoops_user
      DB_PASSWORD: your_password
      JWT_SECRET: your_jwt_secret
      RAZORPAY_KEY_ID: rzp_test_key
      RAZORPAY_KEY_SECRET: test_secret
    depends_on:
      - mysql

  frontend:
    build: ./Frontend
    ports:
      - "5173:5173"
    environment:
      VITE_API_BASE_URL: http://localhost:8080/api
    depends_on:
      - backend

volumes:
  mysql_data:
```

Run with:
```bash
docker-compose up -d
```

## Common Errors and Troubleshooting

### Backend Issues

| Error | Cause | Solution |
|-------|-------|----------|
| `Communications link failure` | MySQL not running or wrong host/port | Start MySQL, check DB_URL |
| `Access denied for user` | Wrong credentials | Check DB_USERNAME/DB_PASSWORD |
| `JWT signature does not match` | JWT_SECRET mismatch | Ensure same secret in .env |
| `CORS policy` | Frontend origin not allowed | Add frontend URL to CORS_ALLOWED_ORIGINS |
| `Table doesn't exist` | DDL auto not creating tables | Set JPA_DDL_AUTO=update or create |

### Frontend Issues

| Error | Cause | Solution |
|-------|-------|----------|
| `Network Error` | Backend not running or wrong URL | Start backend, check VITE_API_BASE_URL |
| `401 Unauthorized` | Token expired/invalid | Login again, check JWT_SECRET matches |
| `Module not found` | Missing dependencies | Run `npm install` |
| `Razorpay not loaded` | Script blocked | Check CSP headers, allow checkout.razorpay.com |

### Database Issues

```bash
# Reset database (development only)
# Stop app, then:
mysql -u root -p -e "DROP DATABASE scoopsnsmile; CREATE DATABASE scoopsnsmile;"
# Restart app with JPA_DDL_AUTO=update
```

## Security Considerations

### Implemented Security Measures

1. **Authentication**: JWT tokens with HS512 signing
2. **Authorization**: Role-based access control (RBAC)
3. **Password Security**: BCrypt hashing (cost factor 10)
4. **Input Validation**: Bean Validation on all DTOs
5. **CORS**: Configured allowed origins only
6. **Security Headers**: Spring Security defaults
7. **SQL Injection Prevention**: JPA/Hibernate parameterized queries
8. **XSS Prevention**: React's built-in escaping + Helmet-ready
9. **Secrets Management**: All secrets in environment variables
10. **HTTPS Ready**: Configure reverse proxy for TLS termination

### Security Checklist for Production

- [ ] Use strong JWT_SECRET (64+ chars, generated securely)
- [ ] Enable HTTPS with valid SSL certificates
- [ ] Set `JPA_DDL_AUTO=validate` in production
- [ ] Use strong database passwords
- [ ] Configure firewall rules (only necessary ports)
- [ ] Enable MySQL SSL connections
- [ ] Set up monitoring and alerting
- [ ] Configure rate limiting (e.g., via Spring Cloud Gateway)
- [ ] Regular security scanning (OWASP ZAP, Snyk)
- [ ] Keep dependencies updated

## Contribution Guidelines

### Code Style

- **Backend**: Follow Google Java Style Guide
- **Frontend**: ESLint + Prettier (configured in project)

### Git Workflow

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/amazing-feature`
3. Commit changes: `git commit -m 'Add amazing feature'`
4. Push to branch: `git push origin feature/amazing-feature`
5. Open a Pull Request

### Commit Message Convention

```
type(scope): description

[optional body]

[optional footer]
```

Types: `feat`, `fix`, `docs`, `style`, `refactor`, `test`, `chore`

Example:
```
feat(api): add product search endpoint

- Add GET /api/products/search?q=:query
- Include pagination support

Closes #123
```

### Pull Request Requirements

- [ ] All tests pass
- [ ] Code follows style guide
- [ ] Documentation updated
- [ ] No security vulnerabilities introduced
- [ ] CHANGELOG.md updated (under "Unreleased" section)

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- Spring Boot team for the excellent framework
- React team for the UI library
- Material UI team for the component library
- Razorpay for payment integration
- All open-source contributors

---

**Need help?** Check the [troubleshooting section](#common-errors-and-troubleshooting) or open an issue on GitHub.