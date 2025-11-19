# Linka Backend - PostgreSQL Database Integration

## 🚀 Quick Start with Docker

### Option 1: Docker Compose (Recommended)
```bash
# Start PostgreSQL and pgAdmin
docker-compose up -d

# Access the services:
# - PostgreSQL: localhost:5432
# - pgAdmin: http://localhost:5050 (admin@linka.com / admin123)
```

### Option 2: Local PostgreSQL Installation
1. Install PostgreSQL 15+ from https://www.postgresql.org/download/
2. Create database and user:
   ```sql
   CREATE DATABASE linka_db;
   CREATE USER linka_user WITH PASSWORD 'linka_password';
   GRANT ALL PRIVILEGES ON DATABASE linka_db TO linka_user;
   ```

## 📋 Database Configuration

### Connection Details
- **Host**: localhost
- **Port**: 5432
- **Database**: linka_db
- **Username**: linka_user
- **Password**: linka_password

### Spring Boot Configuration
The application is configured to use PostgreSQL with the following features:
- **Connection Pooling**: HikariCP for optimal performance
- **Automatic Migrations**: Flyway handles schema updates
- **Development Mode**: `ddl-auto: update` for schema changes during development
- **Production Ready**: Set `spring.profiles.active=prod` for production

## 🗃️ Database Schema

### Core Tables
- `users` - User accounts (Individual/Business)
- `listings` - Marketplace listings across all categories
- `conversations` - Chat conversations between users
- `messages` - Individual messages in conversations
- `user_blocks` - User blocking for safety
- `user_favorites` - Saved listings
- `verification_workflows` - NIN/Business verification tracking

### Key Features
- **Comprehensive Search**: Indexed columns for fast queries
- **Audit Trails**: Created/updated timestamps on all tables
- **Data Integrity**: Foreign key constraints and check constraints
- **Performance**: Optimized indexes for common queries
- **Extensibility**: Ready for additional features

## 🔧 Development Workflow

### 1. Start Database
```bash
docker-compose up -d
```

### 2. Run Application
```bash
# Development mode (with auto schema updates)
./mvnw spring-boot:run

# Or with explicit profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### 3. Access Services
- **Health Check**: http://localhost:8080/api/health
- **API Documentation**: Swagger UI will be available
- **pgAdmin**: http://localhost:5050

## 📊 Database Management

### pgAdmin Setup
1. Open http://localhost:5050
2. Login with:
   - Email: admin@linka.com
   - Password: admin123
3. Add new server:
   - Name: Linka Development
   - Host: postgres
   - Port: 5432
   - Database: linka_db
   - Username: linka_user
   - Password: linka_password

### Useful Queries
```sql
-- Check table schemas
\d users

-- View all tables
\dt

-- Check database size
SELECT pg_size_pretty(pg_database_size('linka_db'));

-- View current connections
SELECT * FROM pg_stat_activity;
```

## 🛠️ Testing Database Connection

The application includes a health check endpoint that verifies database connectivity:
```bash
curl http://localhost:8080/api/health
```

Expected response:
```json
{
  "status": "UP",
  "timestamp": "2025-11-19T05:55:57",
  "application": "Linka Backend API",
  "version": "1.0.0"
}
```

## 🚦 Production Considerations

### Environment Variables
Set these for production:
```bash
export SPRING_PROFILES_ACTIVE=prod
export DB_URL=jdbc:postgresql://your-host:5432/linka_db
export DB_USERNAME=your_username
export DB_PASSWORD=your_password
```

### Production Configuration
- Use `spring.jpa.hibernate.ddl-auto=validate` instead of `update`
- Configure connection pool settings for production load
- Enable SSL for database connections
- Set up database backups and monitoring

## 🐛 Troubleshooting

### Common Issues
1. **Connection Refused**: Ensure PostgreSQL is running and port 5432 is accessible
2. **Authentication Failed**: Verify credentials match configuration
3. **Migration Errors**: Check Flyway logs and ensure schema permissions
4. **Port Conflicts**: Change port in docker-compose.yml if needed

### Debug Mode
Enable debug logging:
```yaml
logging:
  level:
    org.springframework.jdbc.core: DEBUG
    org.flywaydb: DEBUG
```

## 📈 Performance Optimization

### Indexes
The schema includes performance-optimized indexes:
- Email and phone number lookups
- Listing searches by category, location, and price
- Message queries by conversation and timestamp
- User verification status queries

### Monitoring
Consider adding:
- Connection pool monitoring
- Slow query logging
- Database size tracking
- User activity metrics

## 🔐 Security Features

### Database Security
- Encrypted password storage (BCrypt)
- Parameterized queries (SQL injection protection)
- Connection pooling with validation
- Audit trails for sensitive operations

### User Data Protection
- PII field encryption (NIN, phone numbers)
- Secure image storage URLs
- User blocking capabilities
- Verification workflow tracking

---

**Ready for Development!** 🚀
The PostgreSQL integration is complete and ready for building the Linka marketplace backend.