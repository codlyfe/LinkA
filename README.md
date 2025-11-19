# Linka Marketplace - Fullstack Deployment Guide

## Overview

Linka is a comprehensive **multi-platform** marketplace platform built with modern technologies:

- **Frontend**: React 18 with TypeScript, Vite, Tailwind CSS, and Shadcn/UI
- **Backend**: Spring Boot 3 with PostgreSQL, JWT Authentication, and Redis caching
- **Database**: PostgreSQL 15 with Flyway migrations
- **Desktop**: Electron for Windows, macOS, and Linux
- **Mobile**: Capacitor for iOS and Android
- **Containerization**: Docker and Docker Compose
- **Reverse Proxy**: Nginx with SSL/TLS support

## 🚀 Multi-Platform Quick Start

### Launch All Platforms with One Command

**Windows:**
```bash
launch-multiplatform.bat
```

**Linux/macOS:**
```bash
./launch-multiplatform.sh
```

This starts the web application and desktop app in development mode.

### Platform-Specific Launch

```bash
# Web only
launch-multiplatform.bat web

# Desktop only
launch-multiplatform.bat electron

# Android mobile
launch-multiplatform.bat mobile:android

# Full stack (Backend + Frontend + Desktop)
launch-multiplatform.bat full

# With Docker
launch-multiplatform.bat docker
```

📖 **For detailed multi-platform setup instructions, see [MULTIPLATFORM_SETUP.md](./MULTIPLATFORM_SETUP.md)**

## Supported Platforms

Linka Marketplace runs on multiple platforms:

| Platform | Status | Build Command | Output |
|----------|--------|---------------|--------|
| 🌐 **Web** | ✅ Ready | `npm run build` | Browser app |
| 🖥️ **Windows** | ✅ Ready | `npm run electron:build:win` | `.exe` installer |
| 🍎 **macOS** | ✅ Ready | `npm run electron:build:mac` | `.dmg` installer |
| 🐧 **Linux** | ✅ Ready | `npm run electron:build:linux` | `.AppImage`, `.deb`, `.rpm` |
| 📱 **Android** | ✅ Ready | `npm run mobile:build:android` | `.apk` |
| 📱 **iOS** | ✅ Ready | `npm run mobile:build:ios` | Xcode archive |
| 🐳 **Docker** | ✅ Ready | `docker-compose up` | Containerized |

## Quick Start

### Prerequisites

- Docker Desktop (Windows/Mac) or Docker Engine (Linux)
- Docker Compose
- Git

### Development Setup

1. **Clone and Navigate**
   ```bash
   git clone <repository-url>
   cd Linka-Ug
   ```

2. **Set up Environment**
   ```bash
   # Copy development environment
   cp .env.production .env
   # Edit .env with your configuration
   ```

3. **Deploy Application**
   ```bash
   # For Unix/Linux/macOS
   chmod +x deploy.sh
   ./deploy.sh
   
   # For Windows
   # deploy.bat (create if needed)
   ```

4. **Access Application**
   - Frontend: http://localhost
   - Backend API: http://localhost:8080
   - Database: postgres://localhost:5432

## Architecture

### Component Overview

```
┌─────────────────────────────────────────────────────────┐
│                     Client Browser                       │
└─────────────────────────┬───────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────┐
│                    Nginx Reverse Proxy                   │
│                  (Port 80/443)                          │
└─────────────────────────┬───────────────────────────────┘
                          │
                  ┌───────┴────────┐
                  │                 │
                  ▼                 ▼
┌─────────────────────────────────────────────────────┐
│              React Frontend                         │
│             (Port 3000)                             │
│  - Vite Build System                                │
│  - TypeScript                                       │
│  - Tailwind CSS + Shadcn/UI                        │
│  - React Router                                     │
│  - JWT Token Management                             │
└─────────────────────────────────────────────────────┘
┌─────────────────────────────────────────────────────┐
│             Spring Boot Backend                     │
│              (Port 8080)                            │
│  - REST API                                         │
│  - JWT Authentication                               │
│  - Spring Security                                  │
│  - PostgreSQL Data Access                           │
│  - Redis Caching                                    │
└─────────────────────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────┐
│                PostgreSQL Database                  │
│               (Port 5432)                           │
│  - User Management                                  │
│  - Marketplace Listings                             │
│  - Conversations & Messages                         │
│  - Verification Workflows                           │
└─────────────────────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────┐
│                   Redis Cache                       │
│                (Port 6379)                          │
│  - Session Storage                                  │
│  - API Response Caching                             │
│  - Rate Limiting                                    │
└─────────────────────────────────────────────────────┘
```

### API Endpoints

#### Authentication (`/api/auth`)
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login
- `POST /api/auth/refresh` - Token refresh
- `GET /api/auth/profile` - Get current user profile
- `POST /api/auth/logout` - User logout
- `GET /api/auth/check-email` - Email existence check
- `GET /api/auth/check-phone` - Phone existence check

#### Health Check
- `GET /api/health` - Application health status

## Production Deployment

### Environment Configuration

1. **Database Setup**
   ```bash
   # Update .env with production values
   POSTGRES_DB=linka_db
   POSTGRES_USER=linka_user
   POSTGRES_PASSWORD=your_secure_password
   ```

2. **JWT Configuration**
   ```bash
   # Use a strong 256-bit secret
   JWT_SECRET=your_super_secure_256_bit_secret_key_here
   ```

3. **Frontend API URL**
   ```bash
   VITE_API_URL=https://api.yourdomain.com
   ```

### SSL/TLS Configuration

For production, obtain proper SSL certificates:

1. **Let's Encrypt (Recommended)**
   ```bash
   # Using Certbot
   certbot --nginx -d yourdomain.com
   ```

2. **Commercial Certificate**
   - Place certificates in `nginx/ssl/`
   - Update `nginx/nginx.conf` with certificate paths

### Performance Optimization

1. **Database Optimization**
   ```sql
   -- Enable connection pooling
   -- Optimize queries with indexes
   -- Configure PostgreSQL settings
   ```

2. **Frontend Optimization**
   ```bash
   # Build with production optimizations
   npm run build
   ```

3. **Backend Optimization**
   ```yaml
   # application-prod.yaml
   spring:
     datasource:
       hikari:
         maximum-pool-size: 20
         minimum-idle: 5
   ```

## Monitoring and Logging

### Health Checks

- **Database**: `docker-compose exec postgres pg_isready`
- **Backend**: `curl http://localhost:8080/api/health`
- **Frontend**: `curl http://localhost/health`

### Log Management

```bash
# View all logs
docker-compose logs -f

# View specific service logs
docker-compose logs -f backend
docker-compose logs -f frontend
docker-compose logs -f postgres

# Export logs
docker-compose logs > application-logs.txt
```

### Monitoring Commands

```bash
# Check container status
docker-compose ps

# Check resource usage
docker stats

# Database connectivity test
docker-compose exec postgres psql -U linka_user -d linka_db -c "SELECT version();"
```

## Troubleshooting

### Common Issues

1. **Port Conflicts**
   ```bash
   # Check port usage
   netstat -tulpn | grep :8080
   
   # Change ports in docker-compose.yml if needed
   ```

2. **Database Connection Issues**
   ```bash
   # Check PostgreSQL logs
   docker-compose logs postgres
   
   # Verify database credentials in .env
   ```

3. **Frontend Build Failures**
   ```bash
   # Clear Docker cache
   docker system prune -a
   
   # Rebuild frontend
   docker-compose up --build --force-recreate frontend
   ```

4. **JWT Token Issues**
   ```bash
   # Verify JWT_SECRET is set correctly
   # Check token expiration settings
   ```

### Debug Mode

```bash
# Enable debug logging
export LOGGING_LEVEL_COM_LINKA=DEBUG
docker-compose up --build
```

## Security Considerations

### Production Checklist

- [ ] Change default passwords
- [ ] Use strong JWT secrets (256-bit minimum)
- [ ] Enable HTTPS with valid SSL certificates
- [ ] Configure firewall rules
- [ ] Regular security updates
- [ ] Database backups
- [ ] Monitor access logs
- [ ] Implement rate limiting
- [ ] Enable CORS restrictions

### Security Headers

The application includes security headers:
- `X-Frame-Options: SAMEORIGIN`
- `X-Content-Type-Options: nosniff`
- `X-XSS-Protection: 1; mode=block`
- `Strict-Transport-Security: max-age=31536000; includeSubDomains`

## Backup and Recovery

### Database Backup

```bash
# Create backup
docker-compose exec postgres pg_dump -U linka_user linka_db > backup.sql

# Restore backup
cat backup.sql | docker-compose exec -T postgres psql -U linka_user linka_db
```

### Volume Backup

```bash
# Backup volumes
docker run --rm -v postgres_data:/data -v $(pwd):/backup alpine tar czf /backup/postgres-backup.tar.gz /data

# Restore volumes
docker run --rm -v postgres_data:/data -v $(pwd):/backup alpine tar xzf /backup/postgres-backup.tar.gz -C /
```

## Scaling and Performance

### Horizontal Scaling

```yaml
# docker-compose.yml scaling
backend:
  deploy:
    replicas: 3
  ports:
    - "8080-8082:8080"
```

### Load Balancing

```nginx
# nginx/nginx.conf
upstream backend_servers {
    server backend:8080;
    server backend:8081;
    server backend:8082;
}
```

### Performance Monitoring

```bash
# Monitor resource usage
docker-compose exec postgres top
docker stats --no-stream

# API response times
curl -w "@curl-format.txt" -o /dev/null -s http://localhost:8080/api/health
```

## Support and Maintenance

### Regular Maintenance Tasks

1. **Weekly**
   - Check log files for errors
   - Verify backup integrity
   - Monitor disk space

2. **Monthly**
   - Security updates
   - Performance review
   - Database optimization

3. **Quarterly**
   - SSL certificate renewal
   - Dependency updates
   - Security audit

### Getting Help

- Check logs: `docker-compose logs -f`
- Review this documentation
- Test API endpoints manually
- Verify environment variables
- Check Docker container status

---

**Last Updated**: November 19, 2025  
**Version**: 1.0.0  
**Author**: Linka Development Team#   L i n k A  
 