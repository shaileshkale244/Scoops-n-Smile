# Dockerization Plan for Scoops-n-Smile

## Project Overview
- **Backend**: Spring Boot 3.4.2, Java 21, MySQL, Maven
- **Frontend**: React 19, Vite, Redux Toolkit, MUI, npm
- **Current Ports**: Backend 8080, Frontend 5173 (dev)

---

## Repository Structure (Post-Split)

```
GitHub Organization: shaileshkale244
├── scoops-n-smile-backend      # Backend repository
├── scoops-n-smile-frontend     # Frontend repository
└── scoops-n-smile-infra        # Docker Compose + shared configs (optional)
```

---

## Phase 1: Backend Repository (`scoops-n-smile-backend`)

### Files to Create:
```
scoops-n-smile-backend/
├── Dockerfile                    # Multi-stage production build
├── Dockerfile.dev                # Development variant with live reload
├── .dockerignore
├── docker-compose.yml            # Local dev stack (backend + MySQL)
├── docker-compose.prod.yml       # Production stack
├── .env.example                  # Template for environment variables
├── src/                          # Existing source code
├── pom.xml
└── mvnw / mvnw.cmd
```

### Backend Dockerfile (Multi-stage)
```dockerfile
# ---- Build Stage ----
FROM maven:3.9.8-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

# ---- Runtime Stage ----
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
```

### Dockerfile.dev (Development with Live Reload)
```dockerfile
FROM maven:3.9.8-eclipse-temurin-21
WORKDIR /app
COPY pom.xml .
COPY src ./src
EXPOSE 8080 5005
CMD ["mvn", "spring-boot:run", "-Dspring-boot.run.jvmArguments=-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005"]
```

### .dockerignore
```
target/
.git/
.gitignore
README.md
Dockerfile*
docker-compose*.yml
.env*
*.md
.idea/
.vscode/
*.iml
```

### docker-compose.yml (Local Development)
```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: scoops-mysql
    environment:
      MYSQL_DATABASE: scoopsnsmile
      MYSQL_ROOT_PASSWORD: ${DB_PASSWORD:-root}
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 5
    networks:
      - scoops-network

  backend:
    build:
      context: .
      dockerfile: Dockerfile.dev
    container_name: scoops-backend
    ports:
      - "8080:8080"
      - "5005:5005"
    environment:
      - SPRING_PROFILES_ACTIVE=dev
      - DB_URL=jdbc:mysql://mysql:3306/scoopsnsmile?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
      - DB_USERNAME=root
      - DB_PASSWORD=${DB_PASSWORD:-root}
      - JWT_SECRET=${JWT_SECRET:-your-super-secret-jwt-key-change-in-production}
      - RAZORPAY_KEY_ID=${RAZORPAY_KEY_ID}
      - RAZORPAY_KEY_SECRET=${RAZORPAY_KEY_SECRET}
      - MAIL_USERNAME=${MAIL_USERNAME}
      - MAIL_PASSWORD=${MAIL_PASSWORD}
      - CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:3000
      - JPA_SHOW_SQL=true
    volumes:
      - ./src:/app/src
      - ~/.m2:/root/.m2
    depends_on:
      mysql:
        condition: service_healthy
    networks:
      - scoops-network

volumes:
  mysql_data:

networks:
  scoops-network:
    driver: bridge
```

### docker-compose.prod.yml (Production)
```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: scoops-mysql-prod
    environment:
      MYSQL_DATABASE: scoopsnsmile
      MYSQL_ROOT_PASSWORD: ${DB_PASSWORD}
    volumes:
      - mysql_data:/var/lib/mysql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 30s
      timeout: 10s
      retries: 3
    networks:
      - scoops-network
    restart: unless-stopped

  backend:
    build:
      context: .
      dockerfile: Dockerfile
    container_name: scoops-backend-prod
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - DB_URL=jdbc:mysql://mysql:3306/scoopsnsmile?useSSL=false&allowPublicKeyRetrieval=true
      - DB_USERNAME=root
      - DB_PASSWORD=${DB_PASSWORD}
      - JWT_SECRET=${JWT_SECRET}
      - RAZORPAY_KEY_ID=${RAZORPAY_KEY_ID}
      - RAZORPAY_KEY_SECRET=${RAZORPAY_KEY_SECRET}
      - MAIL_USERNAME=${MAIL_USERNAME}
      - MAIL_PASSWORD=${MAIL_PASSWORD}
      - CORS_ALLOWED_ORIGINS=${CORS_ALLOWED_ORIGINS}
      - JPA_SHOW_SQL=false
    depends_on:
      mysql:
        condition: service_healthy
    networks:
      - scoops-network
    restart: unless-stopped
    deploy:
      resources:
        limits:
          memory: 1G
        reservations:
          memory: 512M

volumes:
  mysql_data:

networks:
  scoops-network:
    driver: bridge
```

### .env.example
```env
# Database
DB_PASSWORD=your_secure_db_password

# JWT (generate with: openssl rand -base64 64)
JWT_SECRET=your-super-secret-jwt-key-at-least-64-chars

# Razorpay (get from Razorpay Dashboard)
RAZORPAY_KEY_ID=rzp_test_xxxxxxxxxx
RAZORPAY_KEY_SECRET=your_razorpay_secret

# Email (Gmail App Password)
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password

# CORS (comma-separated, no spaces)
CORS_ALLOWED_ORIGINS=https://yourdomain.com,https://www.yourdomain.com
```

---

## Phase 2: Frontend Repository (`scoops-n-smile-frontend`)

### Files to Create:
```
scoops-n-smile-frontend/
├── Dockerfile                    # Multi-stage: build + nginx
├── Dockerfile.dev                # Development with Vite HMR
├── .dockerignore
├── nginx.conf                    # Production nginx configuration
├── docker-compose.yml            # Local dev (frontend only)
├── docker-compose.prod.yml       # Production stack
├── .env.example
├── src/
├── package.json
├── vite.config.js
└── public/
```

### Frontend Dockerfile (Multi-stage Production)
```dockerfile
# ---- Build Stage ----
FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
ARG VITE_API_BASE_URL
ENV VITE_API_BASE_URL=$VITE_API_BASE_URL
RUN npm run build

# ---- Runtime Stage (nginx) ----
FROM nginx:alpine
COPY --from=build /app/build /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

### Dockerfile.dev (Development)
```dockerfile
FROM node:20-alpine
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
EXPOSE 5173
CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0"]
```

### .dockerignore
```
node_modules/
build/
dist/
.git/
.gitignore
README.md
Dockerfile*
docker-compose*.yml
.env*
*.md
.idea/
.vscode/
*.log
npm-debug.log*
```

### nginx.conf (Production)
```nginx
server {
    listen 80;
    server_name localhost;
    root /usr/share/nginx/html;
    index index.html;

    # SPA routing - serve index.html for all non-asset requests
    location / {
        try_files $uri $uri/ /index.html;
    }

    # Proxy API calls to backend
    location /api/ {
        proxy_pass http://backend:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # Cache static assets
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|webp)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }

    # Gzip compression
    gzip on;
    gzip_vary on;
    gzip_min_length 1024;
    gzip_types text/plain text/css text/xml text/javascript application/javascript application/xml+rss application/json;

    # Security headers
    add_header X-Frame-Options "SAMEORIGIN";
    add_header X-Content-Type-Options "nosniff";
    add_header Referrer-Policy "strict-origin-when-cross-origin";
}
```

### docker-compose.yml (Local Development)
```yaml
version: '3.8'

services:
  frontend:
    build:
      context: .
      dockerfile: Dockerfile.dev
    container_name: scoops-frontend
    ports:
      - "5173:5173"
    environment:
      - VITE_API_BASE_URL=http://localhost:8080/api/v1
    volumes:
      - ./src:/app/src
      - ./public:/app/public
      - ./index.html:/app/index.html
      - ./vite.config.js:/app/vite.config.js
      - ./package.json:/app/package.json
      - /app/node_modules
    networks:
      - scoops-network

networks:
  scoops-network:
    driver: bridge
```

### docker-compose.prod.yml (Production)
```yaml
version: '3.8'

services:
  frontend:
    build:
      context: .
      dockerfile: Dockerfile
      args:
        VITE_API_BASE_URL: ${VITE_API_BASE_URL:-https://api.yourdomain.com/api/v1}
    container_name: scoops-frontend-prod
    ports:
      - "80:80"
    networks:
      - scoops-network
    restart: unless-stopped
    deploy:
      resources:
        limits:
          memory: 256M
        reservations:
          memory: 128M

networks:
  scoops-network:
    driver: bridge
```

### .env.example
```env
# API Base URL (production)
VITE_API_BASE_URL=https://api.yourdomain.com/api/v1
```

---

## Phase 3: Infrastructure Repository (`scoops-n-smile-infra`)

### Files to Create:
```
scoops-n-smile-infra/
├── docker-compose.yml            # Full stack dev: frontend + backend + mysql
├── docker-compose.prod.yml       # Production with reverse proxy
├── .env.example
├── traefik/                      # Reverse proxy (production)
│   ├── traefik.yml
│   └── dynamic.yml
└── monitoring/                   # Optional: Prometheus, Grafana
```

### docker-compose.yml (Full Stack Development)
```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: scoops-mysql
    environment:
      MYSQL_DATABASE: scoopsnsmile
      MYSQL_ROOT_PASSWORD: ${DB_PASSWORD:-root}
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 5
    networks:
      - scoops-network

  backend:
    build:
      context: ../scoops-n-smile-backend
      dockerfile: Dockerfile.dev
    container_name: scoops-backend
    ports:
      - "8080:8080"
      - "5005:5005"
    environment:
      - SPRING_PROFILES_ACTIVE=dev
      - DB_URL=jdbc:mysql://mysql:3306/scoopsnsmile?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
      - DB_USERNAME=root
      - DB_PASSWORD=${DB_PASSWORD:-root}
      - JWT_SECRET=${JWT_SECRET:-your-super-secret-jwt-key-change-in-production}
      - RAZORPAY_KEY_ID=${RAZORPAY_KEY_ID}
      - RAZORPAY_KEY_SECRET=${RAZORPAY_KEY_SECRET}
      - MAIL_USERNAME=${MAIL_USERNAME}
      - MAIL_PASSWORD=${MAIL_PASSWORD}
      - CORS_ALLOWED_ORIGINS=http://localhost:5173
      - JPA_SHOW_SQL=true
    volumes:
      - ../scoops-n-smile-backend/src:/app/src
      - ~/.m2:/root/.m2
    depends_on:
      mysql:
        condition: service_healthy
    networks:
      - scoops-network

  frontend:
    build:
      context: ../scoops-n-smile-frontend
      dockerfile: Dockerfile.dev
    container_name: scoops-frontend
    ports:
      - "5173:5173"
    environment:
      - VITE_API_BASE_URL=http://localhost:8080/api/v1
    volumes:
      - ../scoops-n-smile-frontend/src:/app/src
      - ../scoops-n-smile-frontend/public:/app/public
    depends_on:
      - backend
    networks:
      - scoops-network

volumes:
  mysql_data:

networks:
  scoops-network:
    driver: bridge
```

### docker-compose.prod.yml (Production with Traefik)
```yaml
version: '3.8'

services:
  traefik:
    image: traefik:v3.0
    container_name: scoops-traefik
    command:
      - "--api.dashboard=true"
      - "--entrypoints.web.address=:80"
      - "--entrypoints.websecure.address=:443"
      - "--certificatesresolvers.letsencrypt.acme.email=${LETSENCRYPT_EMAIL}"
      - "--certificatesresolvers.letsencrypt.acme.storage=/letsencrypt/acme.json"
      - "--certificatesresolvers.letsencrypt.acme.httpchallenge.entrypoint=web"
      - "--providers.docker=true"
      - "--providers.docker.exposedbydefault=false"
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - /var/run/docker.sock:/var/run/docker.sock:ro
      - ./letsencrypt:/letsencrypt
    networks:
      - scoops-network
    restart: unless-stopped

  mysql:
    image: mysql:8.0
    container_name: scoops-mysql-prod
    environment:
      MYSQL_DATABASE: scoopsnsmile
      MYSQL_ROOT_PASSWORD: ${DB_PASSWORD}
    volumes:
      - mysql_data:/var/lib/mysql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 30s
      timeout: 10s
      retries: 3
    networks:
      - scoops-network
    restart: unless-stopped
    deploy:
      resources:
        limits:
          memory: 1G

  backend:
    build:
      context: ../scoops-n-smile-backend
      dockerfile: Dockerfile
    container_name: scoops-backend-prod
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - DB_URL=jdbc:mysql://mysql:3306/scoopsnsmile?useSSL=false&allowPublicKeyRetrieval=true
      - DB_USERNAME=root
      - DB_PASSWORD=${DB_PASSWORD}
      - JWT_SECRET=${JWT_SECRET}
      - RAZORPAY_KEY_ID=${RAZORPAY_KEY_ID}
      - RAZORPAY_KEY_SECRET=${RAZORPAY_KEY_SECRET}
      - MAIL_USERNAME=${MAIL_USERNAME}
      - MAIL_PASSWORD=${MAIL_PASSWORD}
      - CORS_ALLOWED_ORIGINS=${CORS_ALLOWED_ORIGINS}
      - JPA_SHOW_SQL=false
    depends_on:
      mysql:
        condition: service_healthy
    networks:
      - scoops-network
    restart: unless-stopped
    deploy:
      resources:
        limits:
          memory: 1G
    labels:
      - "traefik.enable=true"
      - "traefik.http.routers.backend.rule=Host(`api.${DOMAIN}`)"
      - "traefik.http.routers.backend.entrypoints=websecure"
      - "traefik.http.routers.backend.tls.certresolver=letsencrypt"
      - "traefik.http.services.backend.loadbalancer.server.port=8080"

  frontend:
    build:
      context: ../scoops-n-smile-frontend
      dockerfile: Dockerfile
      args:
        VITE_API_BASE_URL: https://api.${DOMAIN}/api/v1
    container_name: scoops-frontend-prod
    networks:
      - scoops-network
    restart: unless-stopped
    deploy:
      resources:
        limits:
          memory: 256M
    labels:
      - "traefik.enable=true"
      - "traefik.http.routers.frontend.rule=Host(`${DOMAIN}`, `www.${DOMAIN}`)"
      - "traefik.http.routers.frontend.entrypoints=websecure"
      - "traefik.http.routers.frontend.tls.certresolver=letsencrypt"
      - "traefik.http.services.frontend.loadbalancer.server.port=80"

volumes:
  mysql_data:

networks:
  scoops-network:
    driver: bridge
```

### .env.example
```env
# Domain (production)
DOMAIN=yourdomain.com
LETSENCRYPT_EMAIL=admin@yourdomain.com

# Database
DB_PASSWORD=your_secure_db_password

# JWT
JWT_SECRET=your-super-secret-jwt-key-at-least-64-chars

# Razorpay
RAZORPAY_KEY_ID=rzp_live_xxxxxxxxxx
RAZORPAY_KEY_SECRET=your_razorpay_secret

# Email
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password

# CORS
CORS_ALLOWED_ORIGINS=https://yourdomain.com,https://www.yourdomain.com
```

---

## Phase 4: CI/CD Pipelines (GitHub Actions)

### Backend `.github/workflows/ci.yml`
```yaml
name: CI

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      
      - name: Set up JDK 21
        uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'
          cache: maven
      
      - name: Build with Maven
        run: mvn -B verify
      
      - name: Build Docker image
        run: docker build -t ghcr.io/${{ github.repository }}:${{ github.sha }} .
      
      - name: Run Tests
        run: mvn test

  docker:
    needs: build
    if: github.event_name == 'push' && github.ref == 'refs/heads/main'
    runs-on: ubuntu-latest
    permissions:
      contents: read
      packages: write
    steps:
      - uses: actions/checkout@v4
      
      - name: Set up Docker Buildx
        uses: docker/setup-buildx-action@v3
      
      - name: Log in to GHCR
        uses: docker/login-action@v3
        with:
          registry: ghcr.io
          username: ${{ github.actor }}
          password: ${{ secrets.GITHUB_TOKEN }}
      
      - name: Build and push
        uses: docker/build-push-action@v5
        with:
          context: .
          push: true
          tags: |
            ghcr.io/${{ github.repository }}:${{ github.sha }}
            ghcr.io/${{ github.repository }}:latest
          cache-from: type=gha
          cache-to: type=gha,mode=max
```

### Frontend `.github/workflows/ci.yml`
```yaml
name: CI

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      
      - name: Set up Node.js
        uses: actions/setup-node@v4
        with:
          node-version: '20'
          cache: 'npm'
      
      - name: Install dependencies
        run: npm ci
      
      - name: Run lint
        run: npm run lint
      
      - name: Build
        run: npm run build
        env:
          VITE_API_BASE_URL: https://api.example.com/api/v1
      
      - name: Build Docker image
        run: docker build -t ghcr.io/${{ github.repository }}:${{ github.sha }} --build-arg VITE_API_BASE_URL=https://api.example.com/api/v1 .

  docker:
    needs: build
    if: github.event_name == 'push' && github.ref == 'refs/heads/main'
    runs-on: ubuntu-latest
    permissions:
      contents: read
      packages: write
    steps:
      - uses: actions/checkout@v4
      
      - name: Set up Docker Buildx
        uses: docker/setup-buildx-action@v3
      
      - name: Log in to GHCR
        uses: docker/login-action@v3
        with:
          registry: ghcr.io
          username: ${{ github.actor }}
          password: ${{ secrets.GITHUB_TOKEN }}
      
      - name: Build and push
        uses: docker/build-push-action@v5
        with:
          context: .
          push: true
          tags: |
            ghcr.io/${{ github.repository }}:${{ github.sha }}
            ghcr.io/${{ github.repository }}:latest
          build-args: |
            VITE_API_BASE_URL=https://api.${{ vars.DOMAIN }}/api/v1
          cache-from: type=gha
          cache-to: type=gha,mode=max
```

---

## Environment Variables Reference

| Variable | Backend | Frontend | Required | Description |
|----------|---------|----------|----------|-------------|
| `DB_PASSWORD` | ✅ | | Yes | MySQL root password |
| `JWT_SECRET` | ✅ | | Yes | 64+ char secret for JWT signing |
| `RAZORPAY_KEY_ID` | ✅ | | Yes | Razorpay key ID |
| `RAZORPAY_KEY_SECRET` | ✅ | | Yes | Razorpay secret |
| `MAIL_USERNAME` | ✅ | | Yes | SMTP username (Gmail) |
| `MAIL_PASSWORD` | ✅ | | Yes | SMTP app password |
| `CORS_ALLOWED_ORIGINS` | ✅ | | Prod only | Comma-separated allowed origins |
| `VITE_API_BASE_URL` | | ✅ | Yes | API base URL (build-time) |
| `DOMAIN` | | | Prod only | Primary domain for Traefik |
| `LETSENCRYPT_EMAIL` | | | Prod only | Email for Let's Encrypt certs |

---

## Migration Steps

1. **Create new repositories** on GitHub
   - `scoops-n-smile-backend`
   - `scoops-n-smile-frontend`
   - `scoops-n-smile-infra` (optional)

2. **Split mono-repo** using git filter-repo or fresh initialization

3. **Add Docker files** to each repository (Phases 1-3)

4. **Configure GitHub Actions** for CI/CD (Phase 4)

5. **Set up container registry** (GHCR recommended)

6. **Configure secrets** in GitHub repository settings

7. **Test locally** with `docker compose up`

8. **Deploy to staging** (Render, Railway, Fly.io, VPS, etc.)

9. **Configure production DNS** and TLS

---

## Risks & Mitigations

| Risk | Mitigation |
|------|------------|
| CORS issues in production | Use nginx reverse proxy; set exact `CORS_ALLOWED_ORIGINS` |
| Database migrations | Add Flyway/Liquibase; run on container startup |
| Secrets in compose files | Use `.env` (gitignored) or Docker secrets / 1Password / Vault |
| Frontend env at build time | Pass `VITE_API_BASE_URL` as `--build-arg` |
| Hot reload in Docker | Use `Dockerfile.dev` with volume mounts; prod uses nginx |
| MySQL data persistence | Named volume `mysql_data` in compose |
| Health checks | Backend: `/actuator/health`, MySQL: `mysqladmin ping` |

---

## Implementation Order

- [x] **Phase 1**: Backend Docker files (this document)
- [ ] **Phase 2**: Frontend Docker files
- [ ] **Phase 3**: Infrastructure compose files
- [ ] **Phase 4**: CI/CD pipelines
- [ ] **Repository split** and push to GitHub
- [ ] **Local testing** with full stack
- [ ] **Production deployment**

---

## Quick Start Commands

### Backend Only
```bash
cd scoops-n-smile-backend
cp .env.example .env
# Edit .env with your values
docker compose up --build
```

### Frontend Only (requires backend running)
```bash
cd scoops-n-smile-frontend
cp .env.example .env
docker compose up --build
```

### Full Stack (from infra repo)
```bash
cd scoops-n-smile-infra
cp .env.example .env
# Edit .env
docker compose up --build
```

### Production Deploy
```bash
cd scoops-n-smile-infra
cp .env.example .env
# Edit .env with production values
docker compose -f docker-compose.prod.yml up --build -d
```