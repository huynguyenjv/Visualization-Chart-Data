#!/bin/bash

# Customer Network Mapping Tool - Quick Start Script
# This script automates the initial setup process

set -e  # Exit on error

echo "🚀 Customer Network Mapping Tool - Quick Start Setup"
echo "=================================================="
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored output
print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_error() {
    echo -e "${RED}✗ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠ $1${NC}"
}

print_info() {
    echo -e "ℹ $1"
}

# Check if PostgreSQL is installed
echo "📋 Checking prerequisites..."
if ! command -v psql &> /dev/null; then
    print_error "PostgreSQL is not installed"
    echo "Please install PostgreSQL 15+ first:"
    echo "  Ubuntu/Debian: sudo apt-get install postgresql"
    echo "  macOS: brew install postgresql@15"
    exit 1
fi
print_success "PostgreSQL found"

# Check if Java is installed
if ! command -v java &> /dev/null; then
    print_error "Java is not installed"
    echo "Please install Java 17+ first:"
    echo "  Ubuntu/Debian: sudo apt-get install openjdk-17-jdk"
    echo "  macOS: brew install openjdk@17"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d. -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    print_error "Java 17 or higher is required (found: $JAVA_VERSION)"
    exit 1
fi
print_success "Java $JAVA_VERSION found"

# Check if Maven is available
if [ ! -f "./backend/mvnw" ]; then
    print_error "Maven wrapper not found in backend directory"
    exit 1
fi
print_success "Maven wrapper found"

echo ""
echo "🗄️  Setting up PostgreSQL database..."

# Database configuration
DB_NAME="customer_network"
DB_USER="postgres"
DB_PASSWORD="postgres"

# Check if PostgreSQL is running
if ! pg_isready -q; then
    print_warning "PostgreSQL is not running. Attempting to start..."
    
    # Try to start PostgreSQL based on the system
    if command -v systemctl &> /dev/null; then
        sudo systemctl start postgresql
    elif command -v brew &> /dev/null; then
        brew services start postgresql@15
    else
        print_error "Could not start PostgreSQL automatically"
        echo "Please start PostgreSQL manually and run this script again"
        exit 1
    fi
    
    sleep 2
    if pg_isready -q; then
        print_success "PostgreSQL started"
    else
        print_error "Failed to start PostgreSQL"
        exit 1
    fi
else
    print_success "PostgreSQL is running"
fi

# Create database if it doesn't exist
echo "Creating database '$DB_NAME'..."
if psql -U $DB_USER -lqt | cut -d \| -f 1 | grep -qw $DB_NAME; then
    print_warning "Database '$DB_NAME' already exists"
    read -p "Do you want to drop and recreate it? (y/N): " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        psql -U $DB_USER -c "DROP DATABASE $DB_NAME;" 2>/dev/null || true
        psql -U $DB_USER -c "CREATE DATABASE $DB_NAME;"
        print_success "Database recreated"
    else
        print_info "Using existing database"
    fi
else
    psql -U $DB_USER -c "CREATE DATABASE $DB_NAME;"
    print_success "Database created"
fi

echo ""
echo "🔨 Building backend application..."
cd backend

# Clean and build
./mvnw clean install -DskipTests

if [ $? -eq 0 ]; then
    print_success "Backend built successfully"
else
    print_error "Backend build failed"
    exit 1
fi

echo ""
echo "🏃 Starting Spring Boot application..."
echo "This may take a moment..."
echo ""

# Run the application in background
./mvnw spring-boot:run &
SPRING_PID=$!

# Wait for application to start (max 60 seconds)
echo "Waiting for application to start..."
MAX_WAIT=60
COUNTER=0

while [ $COUNTER -lt $MAX_WAIT ]; do
    if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1 || \
       curl -s http://localhost:8080/api/auth/login > /dev/null 2>&1; then
        print_success "Application started successfully!"
        break
    fi
    
    sleep 2
    COUNTER=$((COUNTER + 2))
    echo -n "."
done

echo ""

if [ $COUNTER -ge $MAX_WAIT ]; then
    print_error "Application failed to start within $MAX_WAIT seconds"
    kill $SPRING_PID 2>/dev/null || true
    exit 1
fi

echo ""
echo "🧪 Testing API endpoints..."

# Test login endpoint
LOGIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/login \
    -H "Content-Type: application/json" \
    -d '{"username":"admin","password":"admin123"}')

if echo "$LOGIN_RESPONSE" | grep -q '"success":true'; then
    print_success "Login endpoint working"
    
    # Extract token
    TOKEN=$(echo "$LOGIN_RESPONSE" | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
    
    # Test authenticated endpoint
    ME_RESPONSE=$(curl -s -X GET http://localhost:8080/api/auth/me \
        -H "Authorization: Bearer $TOKEN")
    
    if echo "$ME_RESPONSE" | grep -q '"username":"admin"'; then
        print_success "Authentication working"
    else
        print_warning "Authentication test inconclusive"
    fi
else
    print_error "Login endpoint test failed"
fi

# Test departments endpoint
DEPT_RESPONSE=$(curl -s -X GET http://localhost:8080/api/departments \
    -H "Authorization: Bearer $TOKEN")

if echo "$DEPT_RESPONSE" | grep -q '"success":true'; then
    DEPT_COUNT=$(echo "$DEPT_RESPONSE" | grep -o '"name"' | wc -l)
    print_success "Departments endpoint working ($DEPT_COUNT departments found)"
else
    print_warning "Departments endpoint test failed"
fi

echo ""
echo "================================================================"
echo -e "${GREEN}✅ Setup completed successfully!${NC}"
echo "================================================================"
echo ""
echo "📊 Application Details:"
echo "  - Backend URL: http://localhost:8080"
echo "  - Database: $DB_NAME"
echo "  - Admin Username: admin"
echo "  - Admin Password: admin123"
echo ""
echo "🔑 Your JWT Token (save this for testing):"
echo "$TOKEN"
echo ""
echo "📚 Documentation:"
echo "  - API Documentation: ./API_DOCUMENTATION.md"
echo "  - Setup Guide: ./SETUP_GUIDE.md"
echo "  - Implementation Progress: ./IMPLEMENTATION_PROGRESS.md"
echo ""
echo "🧪 Quick API Test Commands:"
echo ""
echo "# Get current user info:"
echo "curl -X GET http://localhost:8080/api/auth/me \\"
echo "  -H 'Authorization: Bearer $TOKEN'"
echo ""
echo "# Get all departments:"
echo "curl -X GET http://localhost:8080/api/departments \\"
echo "  -H 'Authorization: Bearer $TOKEN'"
echo ""
echo "# Get all customers:"
echo "curl -X GET http://localhost:8080/api/customers?page=0&size=10 \\"
echo "  -H 'Authorization: Bearer $TOKEN'"
echo ""
echo "📝 Application is running in the background (PID: $SPRING_PID)"
echo "   To stop: kill $SPRING_PID"
echo "   Or press Ctrl+C and then run: pkill -f spring-boot:run"
echo ""
echo "🎉 Happy coding!"
echo ""

# Keep script running to keep Spring Boot alive
wait $SPRING_PID
