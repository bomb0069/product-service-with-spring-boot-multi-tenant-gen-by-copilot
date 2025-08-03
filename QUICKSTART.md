# Multi-Tenant Product API - Complete Guide

## 🚀 Quick Start

You can now run this multi-tenant Spring Boot application using Docker! Here are the quickest ways to get started:

### Option 1: Use the Interactive Startup Script (Recommended)

```bash
./start.sh
```

This will show you a menu with all available options.

### Option 2: Direct Docker Commands

**Development Mode (H2 Database):**

```bash
docker-compose -f docker-compose.dev.yml up --build
```

**Production Mode (MySQL Database):**

```bash
docker-compose up --build
```

## 📁 Project Structure

```
simple/
├── src/main/java/com/shopping/productapi/
│   ├── ProductApiApplication.java         # Main Spring Boot application
│   ├── config/
│   │   ├── TenantContext.java            # Thread-local tenant storage
│   │   ├── TenantFilter.java             # HTTP filter for X-Tenant-ID
│   │   └── DataInitializer.java          # Sample data loader
│   ├── controller/
│   │   └── ProductController.java        # REST API endpoints
│   ├── dto/
│   │   ├── CreateProductRequest.java     # Request DTOs
│   │   ├── UpdateProductRequest.java
│   │   └── ProductResponse.java          # Response DTO
│   ├── entity/
│   │   └── Product.java                  # JPA entity with tenant support
│   ├── exception/
│   │   ├── ProductNotFoundException.java  # Custom exceptions
│   │   ├── DuplicateSkuException.java
│   │   ├── ErrorResponse.java
│   │   └── GlobalExceptionHandler.java   # Global error handling
│   ├── repository/
│   │   └── ProductRepository.java        # Tenant-aware data access
│   └── service/
│       └── ProductService.java           # Business logic
├── docker/
│   └── mysql/
│       └── init.sql                      # MySQL initialization
├── docker-compose.yml                   # Production setup
├── docker-compose.dev.yml              # Development setup
├── Dockerfile                          # Production image
├── Dockerfile.dev                      # Development image
├── start.sh                           # Interactive startup script
├── test-api.sh                        # API testing script
├── README.md                          # Detailed API documentation
└── DOCKER.md                          # Docker-specific documentation
```

## 🎯 Key Features

### Multi-Tenancy

- **Shared Schema**: Single database with tenant_id column
- **Header-Based**: Uses `X-Tenant-ID` HTTP header for tenant identification
- **Automatic Isolation**: All operations are automatically filtered by tenant
- **Thread-Safe**: Uses ThreadLocal for tenant context management

### Product Management API

- **Full CRUD**: Create, Read, Update, Delete operations
- **Search & Filter**: By name, description, category, brand, price range
- **Pagination**: All list endpoints support pagination and sorting
- **Inventory**: Stock quantity tracking and low-stock alerts
- **Validation**: Comprehensive input validation

### Technical Stack

- **Java 17** with **Spring Boot 3.2.0**
- **Spring Data JPA** for data persistence
- **H2** (development) / **MySQL** (production) databases
- **Docker & Docker Compose** for containerization
- **Maven** with wrapper for build management

## 🌐 API Endpoints

All endpoints require the `X-Tenant-ID` header. Base URL: `http://localhost:8080/api/products`

| Method | Endpoint                           | Description                   |
| ------ | ---------------------------------- | ----------------------------- |
| POST   | `/`                                | Create a new product          |
| GET    | `/{id}`                            | Get product by ID             |
| GET    | `/sku/{sku}`                       | Get product by SKU            |
| GET    | `/`                                | List all products (paginated) |
| GET    | `/search?q={term}`                 | Search products               |
| GET    | `/category/{category}`             | Products by category          |
| GET    | `/brand/{brand}`                   | Products by brand             |
| GET    | `/price-range?min={min}&max={max}` | Products by price range       |
| PUT    | `/{id}`                            | Update product                |
| DELETE | `/{id}`                            | Delete product                |
| GET    | `/categories`                      | List all categories           |
| GET    | `/brands`                          | List all brands               |
| GET    | `/low-stock?threshold={n}`         | Low stock products            |

## 🧪 Testing the Multi-Tenant Functionality

### Quick Test with curl

1. **Start the application:**

   ```bash
   ./start.sh
   # Choose option 1 (Development mode)
   ```

2. **Create products for different tenants:**

   ```bash
   # Product for tenant1
   curl -X POST http://localhost:8080/api/products \
     -H "Content-Type: application/json" \
     -H "X-Tenant-ID: tenant1" \
     -d '{
       "name": "Tenant1 Product",
       "sku": "T1-001",
       "price": 99.99,
       "stockQuantity": 50
     }'

   # Product for tenant2
   curl -X POST http://localhost:8080/api/products \
     -H "Content-Type: application/json" \
     -H "X-Tenant-ID: tenant2" \
     -d '{
       "name": "Tenant2 Product",
       "sku": "T2-001",
       "price": 149.99,
       "stockQuantity": 30
     }'
   ```

3. **Verify isolation:**

   ```bash
   # tenant1 sees only their products
   curl -H "X-Tenant-ID: tenant1" http://localhost:8080/api/products

   # tenant2 sees only their products
   curl -H "X-Tenant-ID: tenant2" http://localhost:8080/api/products
   ```

### Automated Testing

```bash
./test-api.sh
```

## 🔧 Configuration Options

### Environment Variables

**Development:**

- `SPRING_PROFILES_ACTIVE=dev`
- `SPRING_H2_CONSOLE_ENABLED=true`

**Production:**

- `SPRING_PROFILES_ACTIVE=docker`
- `SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/productdb`
- `SPRING_DATASOURCE_USERNAME=productuser`
- `SPRING_DATASOURCE_PASSWORD=productpass`

### Database Access

**H2 Console (Development):**

- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:productdb`
- Username: `sa`
- Password: (empty)

**phpMyAdmin (Production):**

- URL: http://localhost:8081
- Server: `mysql`
- Username: `productuser`
- Password: `productpass`

## 📊 Sample Data

The application initializes with sample data for three tenants:

- **tenant1**: Electronics (iPhone, MacBook, etc.)
- **tenant2**: Audio/Camera equipment
- **default**: Generic accessories

## 🏗️ Architecture Details

### Multi-Tenancy Implementation

1. **TenantFilter**: Extracts tenant ID from HTTP header
2. **TenantContext**: Stores tenant ID in ThreadLocal
3. **Entity Callbacks**: Automatically sets tenant ID on save
4. **Repository Queries**: All queries filtered by tenant ID

### Database Schema

```sql
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL,
    sku VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    -- ... other fields
    INDEX idx_tenant_id (tenant_id),
    UNIQUE INDEX idx_tenant_sku (tenant_id, sku)
);
```

## 🚦 Available Commands

### Docker Commands

```bash
# Development mode
docker-compose -f docker-compose.dev.yml up --build

# Production mode
docker-compose up --build

# Stop services
docker-compose down

# View logs
docker-compose logs -f product-api

# Clean up
docker-compose down -v
```

### Application URLs

- **API**: http://localhost:8080
- **Health Check**: http://localhost:8080/actuator/health
- **H2 Console**: http://localhost:8080/h2-console (dev mode)
- **phpMyAdmin**: http://localhost:8081 (production mode)

## 🔐 Security Notes

⚠️ **For Production Use:**

1. Change all default passwords
2. Use environment variables or secrets for credentials
3. Enable HTTPS/TLS
4. Implement proper authentication/authorization
5. Use non-root users in containers
6. Regular security updates

## 🆘 Troubleshooting

### Common Issues

1. **Port conflicts**: Change ports in docker-compose.yml
2. **Docker not running**: Start Docker Desktop
3. **Build failures**: Run `docker-compose build --no-cache`
4. **Permission issues**: Fix with `sudo chown -R $USER:$USER .`

### Getting Help

1. Check application logs: `docker-compose logs product-api`
2. Check container status: `docker-compose ps`
3. Verify health: `curl http://localhost:8080/actuator/health`

## 📚 Additional Resources

- **README.md**: Detailed API documentation
- **DOCKER.md**: Comprehensive Docker guide
- **test-api.sh**: API testing examples
- **start.sh**: Interactive startup menu

## 🎉 Success!

Your multi-tenant Product API is now ready to use! The application demonstrates:

✅ **Multi-tenancy** with shared schema approach  
✅ **REST API** with full CRUD operations  
✅ **Docker containerization** for easy deployment  
✅ **Tenant isolation** via HTTP headers  
✅ **Production-ready** configuration options  
✅ **Comprehensive testing** capabilities

Get started by running `./start.sh` and selecting your preferred mode!
