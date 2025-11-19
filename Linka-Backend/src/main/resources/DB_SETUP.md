# Linka Database Setup Instructions

## PostgreSQL Installation & Setup

### Option 1: Local PostgreSQL Installation
1. Download PostgreSQL from https://www.postgresql.org/download/
2. Install PostgreSQL (default port 5432)
3. Create a new database and user

### Option 2: Docker PostgreSQL (Recommended)
```bash
# Run PostgreSQL container
docker run --name linka-postgres \
  -e POSTGRES_DB=linka_db \
  -e POSTGRES_USER=linka_user \
  -e POSTGRES_PASSWORD=linka_password \
  -p 5432:5432 \
  -d postgres:15

# Connect to database
docker exec -it linka-postgres psql -U linka_user -d linka_db
```

## Database Configuration
- **Database Name**: linka_db
- **Username**: linka_user  
- **Password**: linka_password
- **Port**: 5432
- **Host**: localhost

## Initial Schema
The application will automatically create tables using Hibernate/JPA on first run.