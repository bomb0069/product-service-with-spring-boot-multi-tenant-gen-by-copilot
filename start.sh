#!/bin/bash

# Multi-Tenant Product API Startup Script

echo "🚀 Multi-Tenant Product API Startup Script"
echo "=========================================="

# Check if Docker is running
if ! docker info >/dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker and try again."
    exit 1
fi

# Check if Docker Compose is available
if ! command -v docker-compose >/dev/null 2>&1; then
    echo "❌ Docker Compose is not installed. Please install Docker Compose and try again."
    exit 1
fi

# Function to show menu
show_menu() {
    echo ""
    echo "Select an option:"
    echo "1) Development mode (H2 Database)"
    echo "2) Production mode (MySQL Database)"
    echo "3) Stop all services"
    echo "4) View logs"
    echo "5) Clean up (remove containers and volumes)"
    echo "6) Run tests"
    echo "7) Exit"
    echo ""
    read -p "Enter your choice (1-7): " choice
}

# Function to start development mode
start_dev() {
    echo "🔧 Starting in Development mode..."
    echo "This will use H2 in-memory database with hot reload enabled."
    docker-compose -f docker-compose.dev.yml up --build
}

# Function to start production mode
start_prod() {
    echo "🏭 Starting in Production mode..."
    echo "This will use MySQL database with phpMyAdmin."
    docker-compose up --build
}

# Function to stop services
stop_services() {
    echo "🛑 Stopping services..."
    docker-compose down
    docker-compose -f docker-compose.dev.yml down
    echo "✅ Services stopped."
}

# Function to view logs
view_logs() {
    echo "📋 Available services:"
    echo "1) product-api (development)"
    echo "2) product-api (production)"
    echo "3) mysql"
    echo "4) phpmyadmin"
    echo ""
    read -p "Which service logs? (1-4): " log_choice
    
    case $log_choice in
        1)
            docker-compose -f docker-compose.dev.yml logs -f product-api-dev
            ;;
        2)
            docker-compose logs -f product-api
            ;;
        3)
            docker-compose logs -f mysql
            ;;
        4)
            docker-compose logs -f phpmyadmin
            ;;
        *)
            echo "❌ Invalid choice"
            ;;
    esac
}

# Function to clean up
cleanup() {
    echo "🧹 Cleaning up containers and volumes..."
    read -p "Are you sure? This will remove all data! (y/N): " confirm
    if [[ $confirm == [yY] || $confirm == [yY][eE][sS] ]]; then
        docker-compose down -v
        docker-compose -f docker-compose.dev.yml down -v
        docker system prune -f
        echo "✅ Cleanup completed."
    else
        echo "❌ Cleanup cancelled."
    fi
}

# Function to run tests
run_tests() {
    echo "🧪 Running API tests..."
    
    # Check if application is running
    if curl -s http://localhost:8080/actuator/health >/dev/null 2>&1; then
        echo "✅ Application is running. Running tests..."
        ./test-api.sh
    else
        echo "❌ Application is not running. Please start the application first."
        echo "Would you like to start it in development mode? (y/N): "
        read -p "" start_confirm
        if [[ $start_confirm == [yY] || $start_confirm == [yY][eE][sS] ]]; then
            echo "Starting application in development mode..."
            docker-compose -f docker-compose.dev.yml up -d --build
            echo "Waiting for application to start..."
            sleep 30
            ./test-api.sh
        fi
    fi
}

# Main loop
while true; do
    show_menu
    
    case $choice in
        1)
            start_dev
            ;;
        2)
            start_prod
            ;;
        3)
            stop_services
            ;;
        4)
            view_logs
            ;;
        5)
            cleanup
            ;;
        6)
            run_tests
            ;;
        7)
            echo "👋 Goodbye!"
            exit 0
            ;;
        *)
            echo "❌ Invalid choice. Please try again."
            ;;
    esac
    
    echo ""
    read -p "Press Enter to continue..."
done
