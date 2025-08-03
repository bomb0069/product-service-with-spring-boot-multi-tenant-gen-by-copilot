# Docker Setup Guide

This guide explains how to build and run the Multi-Tenant Product API using Docker and Docker Compose.

## Prerequisites

- Docker Desktop or Docker Engine
- Docker Compose

## Quick Start

### Development Mode (H2 Database)

For quick development and testing with H2 in-memory database:

```bash
# Build and run in development mode
docker-compose -f docker-compose.dev.yml up --build

# Or run in detached mode
docker-compose -f docker-compose.dev.yml up --build -d
```

The application will be available at:

- API: http://localhost:8080
- H2 Console: http://localhost:8080/h2-console

### Production Mode (MySQL Database)

For production-like environment with MySQL:

```bash
# Build and run with MySQL
docker-compose up --build

# Or run in detached mode
docker-compose up --build -d
```

The application will be available at:

- API: http://localhost:8080
- phpMyAdmin: http://localhost:8081
- MySQL: localhost:3306

## Docker Compose Files

### docker-compose.dev.yml (Development)

- Uses H2 in-memory database
- Enables hot reload with Spring Boot DevTools
- Volume mounting for live code changes
- Single container setup

### docker-compose.yml (Production)

- Uses MySQL 8.0 database
- Includes phpMyAdmin for database management
- Persistent data storage
- Health checks and service dependencies

## Environment Variables

### Development Environment

```bash
SPRING_PROFILES_ACTIVE=dev
SPRING_DATASOURCE_URL=jdbc:h2:mem:productdb
SPRING_H2_CONSOLE_ENABLED=true
SPRING_DEVTOOLS_RESTART_ENABLED=true
```

### Production Environment

```bash
SPRING_PROFILES_ACTIVE=docker
SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/productdb
SPRING_DATASOURCE_USERNAME=productuser
SPRING_DATASOURCE_PASSWORD=productpass
```

## Available Services

### Product API

- **Port**: 8080
- **Health Check**: http://localhost:8080/actuator/health
- **API Documentation**: Available via the README.md endpoints

### MySQL Database (Production mode)

- **Port**: 3306
- **Database**: productdb
- **Username**: productuser
- **Password**: productpass (change in production)
- **Root Password**: rootpassword (change in production)

### phpMyAdmin (Production mode)

- **Port**: 8081
- **URL**: http://localhost:8081
- **Server**: mysql
- **Username**: productuser
- **Password**: productpass

### H2 Console (Development mode)

- **Port**: 8080
- **URL**: http://localhost:8080/h2-console
- **JDBC URL**: jdbc:h2:mem:productdb
- **Username**: sa
- **Password**: (empty)

## Docker Commands

### Building and Running

```bash
# Development mode
docker-compose -f docker-compose.dev.yml up --build

# Production mode
docker-compose up --build

# Run in background
docker-compose up --build -d

# Rebuild only specific service
docker-compose build product-api
```

### Viewing Logs

```bash
# All services
docker-compose logs

# Specific service
docker-compose logs product-api
docker-compose logs mysql

# Follow logs in real-time
docker-compose logs -f product-api
```

### Stopping Services

```bash
# Stop all services
docker-compose down

# Stop and remove volumes (warning: data loss)
docker-compose down -v

# Stop specific service
docker-compose stop product-api
```

### Database Management

```bash
# Access MySQL container
docker-compose exec mysql mysql -u productuser -p productdb

# Backup database
docker-compose exec mysql mysqldump -u productuser -p productdb > backup.sql

# Restore database
docker-compose exec -T mysql mysql -u productuser -p productdb < backup.sql
```

## Testing the API

### Using the Test Script

The included test script can be used to verify multi-tenant functionality:

```bash
# Make sure the application is running
docker-compose up -d

# Wait for the application to start
sleep 30

# Run the test script
./test-api.sh
```

### Manual Testing

Create a product for tenant1:

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "X-Tenant-ID: tenant1" \
  -d '{
    "name": "Docker Test Product",
    "description": "A product created via Docker",
    "sku": "DOCKER001",
    "price": 99.99,
    "category": "Test",
    "brand": "Docker",
    "stockQuantity": 100
  }'
```

Get products for tenant1:

```bash
curl -H "X-Tenant-ID: tenant1" http://localhost:8080/api/products
```

## Troubleshooting

### Common Issues

1. **Port already in use**

   ```bash
   # Check what's using the port
   lsof -i :8080

   # Change port in docker-compose.yml
   ports:
     - "8081:8080"  # Use port 8081 instead
   ```

2. **MySQL connection issues**

   ```bash
   # Check MySQL logs
   docker-compose logs mysql

   # Restart MySQL service
   docker-compose restart mysql
   ```

3. **Application won't start**

   ```bash
   # Check application logs
   docker-compose logs product-api

   # Rebuild the image
   docker-compose build --no-cache product-api
   ```

4. **Permission issues (Linux/Mac)**
   ```bash
   # Fix file permissions
   sudo chown -R $USER:$USER .
   ```

### Health Checks

Check if services are healthy:

```bash
# List all containers with health status
docker-compose ps

# Check specific service health
docker-compose exec product-api curl http://localhost:8080/actuator/health
```

### Performance Monitoring

View resource usage:

```bash
# Container stats
docker stats

# Specific container
docker stats product-api
```

## Configuration Files

### Key Configuration Files

- `Dockerfile`: Production image build
- `Dockerfile.dev`: Development image build
- `docker-compose.yml`: Production services
- `docker-compose.dev.yml`: Development services
- `docker/mysql/init.sql`: MySQL initialization
- `application-docker.properties`: Production config
- `application-dev.properties`: Development config

### Customization

To customize the setup:

1. **Change database credentials**:

   - Update `docker-compose.yml` environment variables
   - Update `application-docker.properties`
   - Update `docker/mysql/init.sql`

2. **Add environment-specific configurations**:

   - Create new `application-{env}.properties` files
   - Update Docker Compose environment variables

3. **Scale services**:
   ```bash
   # Run multiple API instances
   docker-compose up --scale product-api=3
   ```

## Security Notes

⚠️ **Important**: The current setup uses default passwords for development. In production:

1. Change all default passwords
2. Use environment variables or secrets management
3. Enable SSL/TLS
4. Configure firewall rules
5. Use non-root users in containers
6. Regularly update base images

## Next Steps

- Set up CI/CD pipeline with Docker
- Add monitoring with Prometheus/Grafana
- Implement load balancing with nginx
- Add Redis for caching
- Configure log aggregation
- Set up backup strategies
