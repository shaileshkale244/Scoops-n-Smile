# Scoops-n-Smile Modernization Plan

## Current Technology Stack Analysis

### Backend (Spring Boot)
| Component | Current Version | Latest Stable | Status |
|-----------|----------------|---------------|--------|
| Java | 17 | 21 (LTS) | ⬆️ Upgrade |
| Spring Boot | 3.3.2 | 3.4.x | ⬆️ Upgrade |
| Spring Security | 6.3.x (via Boot) | 6.4.x | ⬆️ Upgrade |
| Spring Data JPA | 3.3.x (via Boot) | 3.4.x | ⬆️ Upgrade |
| MySQL Connector/J | 8.x (managed) | 9.x | ⬆️ Upgrade |
| Hibernate | 6.5.x (via Boot) | 6.6.x | ⬆️ Upgrade |
| Lombok | Latest (managed) | Latest | ✅ Current |
| ModelMapper | 3.0.0 | 3.2.0 | ⬆️ Upgrade |
| jjwt | 0.11.5 | 0.12.6 | ⬆️ Upgrade |
| Springdoc OpenAPI | 2.6.0 | 2.8.x | ⬆️ Upgrade |
| Razorpay Java | 1.4.6 | 1.5.2 | ⬆️ Upgrade |
| Commons IO | 2.11.0 | 2.19.0 | ⬆️ Upgrade |
| Commons Lang3 | 3.14.0 (commented) | 3.17.0 | ⬆️ Add |

### Frontend (React)
| Component | Current Version | Latest Stable | Status |
|-----------|----------------|---------------|--------|
| Node.js | 26.15.0 | 22.x LTS / 23.x | ⬇️ Use LTS |
| React | 18.3.1 | 19.0.0 | ⬆️ Upgrade |
| React DOM | 18.3.1 | 19.0.0 | ⬆️ Upgrade |
| Redux Toolkit | 2.2.7 | 2.16.0 | ⬆️ Upgrade |
| React Redux | 9.1.2 | 9.3.1 | ⬆️ Upgrade |
| React Router | 6.26.0 | 7.18.7 | ⬆️ Major Upgrade |
| React Router DOM | 6.26.0 | 7.18.7 | ⬆️ Major Upgrade |
| Material UI | 5.16.7 | 6.4.x | ⬆️ Major Upgrade |
| Emotion | 11.13.0 | 11.14.x | ⬆️ Upgrade |
| Axios | 1.7.4 | 1.22.0 | ⬆️ Upgrade |
| Redux Persist | 6.0.0 | 6.0.0 | ✅ Current |
| react-scripts | 5.0.1 | DEPRECATED | 🔴 Migrate to Vite |
| Testing Library | Old versions | Latest | ⬆️ Upgrade |
| Web Vitals | 2.1.4 | 6.2.3 | ⬆️ Upgrade |

## Critical Issues to Fix

### Security
1. **Hardcoded credentials** in `application.properties`:
   - MySQL password: `root`
   - Gmail password: `cquhhatuydkepapn`
   - Razorpay keys exposed
2. **JWT secret** generated at runtime (not configurable via env)
3. **No .env files** for environment configuration
4. **Multiple high/critical npm vulnerabilities** (15+ vulnerabilities)

### Architecture
1. **CRA (react-scripts) deprecated** - Must migrate to Vite
2. **No environment-specific configuration** (dev/test/prod)
3. **No CHANGELOG.md** for tracking changes
4. **Minimal test coverage** (only 1 placeholder test)
5. **Spring Boot 3.3.x** - should upgrade to 3.4.x

### Code Quality
1. **Inconsistent entity annotations** (Admin uses `@JoinColumn` incorrectly for non-relationship fields)
2. **Missing validation** on DTOs
4. **CORS hardcoded** to localhost:3000
5. **No API versioning** in endpoints

## Modernization Plan

### Phase 1: Backend Upgrades
1. Update Spring Boot to 3.4.x
2. Update Java to 21 (LTS)
3. Update all dependencies to latest compatible versions
4. Add environment variable configuration
5. Move secrets to .env file
6. Make JWT secret configurable
7. Add proper validation annotations
8. Add CHANGELOG.md

### Phase 2: Frontend Migration
1. Migrate from CRA to Vite
2. Update React to 19
3. Update React Router to v7
4. Update Material UI to v6
5. Update all dependencies
6. Fix security vulnerabilities
7. Add environment variable support
8. Configure Vite for proxy and build

### Phase 3: Configuration & Documentation
1. Create `.env.example` files
2. Create `.env` files (local only)
3. Update `.gitignore` files
4. Create comprehensive `README.md`
5. Create `CHANGELOG.md`
6. Add environment validation on startup

### Phase 4: Testing & Verification
1. Run backend tests
2. Run frontend build
3. Verify API functionality
4. Check for remaining vulnerabilities

## Breaking Changes to Anticipate

### Spring Boot 3.4.x
- Minimum Java 17 (we're upgrading to 21)
- Some deprecated APIs removed
- Hibernate 6.6 changes

### React 19
- New JSX transform (automatic)
- Changes to ref handling
- Concurrent features stable

### React Router v7
- Major API changes from v6
- Data loading APIs
- New router types

### Material UI v6
- Major breaking changes
- New component APIs
- CSS-in-JS changes (Emotion v11 still compatible)

### Vite Migration
- Different config format
- Different dev server
- Different build process
- Environment variable handling changes