#!/bin/bash

# Linka Fullstack Deployment Script
# This script deploys the complete Linka marketplace application

set -e

echo "🚀 Starting Linka Marketplace Deployment..."

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if Docker and Docker Compose are installed
check_requirements() {
    print_status "Checking system requirements..."
    
    if ! command -v docker &> /dev/null; then
        print_error "Docker is not installed. Please install Docker first."
        exit 1
    fi
    
    if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
        print_error "Docker Compose is not installed. Please install Docker Compose first."
        exit 1
    fi
    
    print_success "All requirements satisfied"
}

# Create necessary directories
setup_directories() {
    print_status "Creating necessary directories..."
    
    mkdir -p nginx/ssl
    mkdir -p nginx/logs
    mkdir -p database/init
    mkdir -p backups
    
    print_success "Directories created"
}

# Generate SSL certificates (self-signed for development, use proper certs for production)
setup_ssl() {
    if [ ! -f "nginx/ssl/cert.pem" ] || [ ! -f "nginx/ssl/key.pem" ]; then
        print_status "Setting up SSL certificates..."
        
        if command -v openssl &> /dev/null; then
            openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
                -keyout nginx/ssl/key.pem \
                -out nginx/ssl/cert.pem \
                -subj "/C=UG/ST=Kampala/L=Kampala/O=Linka/CN=localhost"
            print_success "SSL certificates generated (development only)"
        else
            print_warning "OpenSSL not found. SSL certificates not generated. Using HTTP only."
        fi
    else
        print_success "SSL certificates already exist"
    fi
}

# Set up environment variables
setup_environment() {
    print_status "Setting up environment variables..."
    
    if [ ! -f ".env" ]; then
        if [ -f ".env.production" ]; then
            cp .env.production .env
            print_success "Production environment file copied to .env"
        else
            print_warning "No environment file found. Creating basic .env file..."
            cat > .env << EOF
# Development Environment
POSTGRES_DB=linka_db
POSTGRES_USER=linka_user
POSTGRES_PASSWORD=linka_password
JWT_SECRET=mySecretKey123456789mySecretKey123456789
SPRING_PROFILES_ACTIVE=dev
VITE_API_URL=http://localhost:8080
VITE_APP_NAME=Linka Marketplace
VITE_APP_VERSION=1.0.0
EOF
            print_success "Basic .env file created"
        fi
    else
        print_success "Environment file already exists"
    fi
}

# Build and start services
deploy_application() {
    print_status "Building and starting application services..."
    
    # Stop any existing containers
    docker-compose down --remove-orphans || true
    
    # Build and start services
    docker-compose up --build -d
    
    print_success "Application services started"
}

# Wait for services to be ready
wait_for_services() {
    print_status "Waiting for services to be ready..."
    
    # Wait for database
    print_status "Checking database connection..."
    timeout=60
    while ! docker-compose exec -T postgres pg_isready -U linka_user -d linka_db > /dev/null 2>&1; do
        if [ $timeout -le 0 ]; then
            print_error "Database failed to start"
            exit 1
        fi
        echo -n "."
        sleep 1
        timeout=$((timeout - 1))
    done
    echo
    print_success "Database is ready"
    
    # Wait for backend
    print_status "Checking backend API..."
    timeout=120
    while ! curl -f http://localhost:8080/api/health > /dev/null 2>&1; do
        if [ $timeout -le 0 ]; then
            print_error "Backend API failed to start"
            exit 1
        fi
        echo -n "."
        sleep 2
        timeout=$((timeout - 2))
    done
    echo
    print_success "Backend API is ready"
    
    # Wait for frontend
    print_status "Checking frontend application..."
    timeout=60
    while ! curl -f http://localhost/health > /dev/null 2>&1; do
        if [ $timeout -le 0 ]; then
            print_error "Frontend failed to start"
            exit 1
        fi
        echo -n "."
        sleep 1
        timeout=$((timeout - 1))
    done
    echo
    print_success "Frontend is ready"
}

# Show deployment status
show_status() {
    print_status "Deployment Status:"
    docker-compose ps
    
    echo
    print_success "🎉 Linka Marketplace is now running!"
    echo
    echo "📱 Frontend: http://localhost"
    echo "🔌 Backend API: http://localhost:8080"
    echo "🗄️  Database: postgres://localhost:5432"
    echo "📊 Redis: redis://localhost:6379"
    echo
    echo "📖 Useful commands:"
    echo "  - View logs: docker-compose logs -f"
    echo "  - Stop services: docker-compose down"
    echo "  - Restart services: docker-compose restart"
    echo "  - Access database: docker-compose exec postgres psql -U linka_user -d linka_db"
}

# Main execution
main() {
    echo "=============================================="
    echo "   Linka Marketplace Fullstack Deployment"
    echo "=============================================="
    echo
    
    check_requirements
    setup_directories
    setup_ssl
    setup_environment
    deploy_application
    wait_for_services
    show_status
}

# Handle script interruption
trap 'print_error "Deployment interrupted"; exit 1' INT TERM

# Run main function
main

print_success "Deployment completed successfully! 🚀"