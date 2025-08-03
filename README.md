# Product Service with Spring Boot Multi-Tenant

A comprehensive multi-tenant product management API built with Spring Boot, featuring complete tenant isolation, automated testing, and Docker containerization.

## 🚀 Features

- **Multi-Tenant Architecture**: Complete data isolation using shared schema with tenant ID
- **RESTful API**: Full CRUD operations for product management
- **Docker Support**: Containerized application with MySQL database
- **Comprehensive Testing**: Automated API tests with Newman/Postman
- **Data Validation**: Field-level validation with detailed error responses
- **Search & Filtering**: Advanced product search capabilities
- **Production Ready**: Health checks, error handling, and monitoring

## 🏗️ Architecture

### Multi-Tenant Design
- **Shared Schema Approach**: Single database with tenant isolation via `tenant_id` column
- **Tenant Context**: Thread-local tenant management using `X-Tenant-ID` header
- **Security**: Complete data separation between tenants at the application level

### Technology Stack
- **Backend**: Spring Boot 3.2.0, Spring Data JPA
- **Database**: MySQL 8.0 (Production), H2 (Development)
- **Containerization**: Docker & Docker Compose
- **Testing**: JUnit 5, Postman/Newman automation
- **Build Tool**: Maven with wrapper

## 🚦 Quick Start

### Prerequisites
- Java 17+
- Docker & Docker Compose
- Node.js (for API testing)

### 1. Clone Repository
```bash
git clone https://github.com/bomb0069/product-service-with-spring-boot-multi-tenant-gen-by-copilot.git
cd product-service-with-spring-boot-multi-tenant-gen-by-copilot
```

### 2. Run with Docker (Recommended)
```bash
# Start the full stack (API + MySQL + phpMyAdmin)
docker-compose up -d

# Or use development mode with auto-reload
docker-compose -f docker-compose.dev.yml up -d
```

### 3. Verify Installation
```bash
# Check health status
curl http://localhost:8080/actuator/health

# Get products for tenant1
curl -H "X-Tenant-ID: tenant1" http://localhost:8080/api/products
```

## 🛠️ Development Setup

### Local Development
```bash
# Install dependencies
./mvnw clean install

# Run tests
./mvnw test

# Start application (uses H2 in-memory database)
./mvnw spring-boot:run
```

### Database Access
- **phpMyAdmin**: http://localhost:8081 (user: `root`, password: `rootpassword`)
- **MySQL Direct**: `localhost:3306` (database: `productdb`)

## 📡 API Endpoints

### Product Management

| Method | Endpoint | Description | Tenant Header Required |
|--------|----------|-------------|----------------------|
| GET | `/api/products` | Get all products (paginated) | ✅ |
| GET | `/api/products/{id}` | Get product by ID | ✅ |
| POST | `/api/products` | Create new product | ✅ |
| PUT | `/api/products/{id}` | Update product | ✅ |
| DELETE | `/api/products/{id}` | Delete product | ✅ |
| GET | `/api/products/search` | Search products | ✅ |
| GET | `/api/products/category/{category}` | Get products by category | ✅ |
| GET | `/api/products/brand/{brand}` | Get products by brand | ✅ |

### System Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/actuator/health` | Health check |

### Sample API Calls

#### Create Product
```bash
curl -X POST http://localhost:8080/api/products \\
  -H "Content-Type: application/json" \\
  -H "X-Tenant-ID: tenant1" \\
  -d '{
    "name": "iPhone 15 Pro",
    "description": "Latest iPhone with advanced features",
    "sku": "IPHONE15PRO",
    "price": 1099.99,
    "category": "Electronics",
    "brand": "Apple",
    "stockQuantity": 50
  }'
```

#### Get Products with Filtering
```bash
# Get all products for tenant1
curl -H "X-Tenant-ID: tenant1" \\
  "http://localhost:8080/api/products?page=0&size=10"

# Search products
curl -H "X-Tenant-ID: tenant1" \\
  "http://localhost:8080/api/products/search?query=iPhone"

# Get products by category
curl -H "X-Tenant-ID: tenant1" \\
  "http://localhost:8080/api/products/category/Electronics"
```

## 🧪 Testing

### Automated API Testing

The project includes comprehensive API tests using Postman/Newman:

```bash
# Install Newman globally
npm install -g newman newman-reporter-html

# Run all API tests
./run-api-tests.sh

# Or run manually
newman run postman/Product-API-Tests-Fixed.postman_collection.json \\
  --environment postman/test-environment.json \\
  --reporters cli,html
```

### Test Coverage
- **27 automated test assertions**
- **100% pass rate**
- Field-by-field data validation
- Multi-tenant isolation verification
- Error handling validation
- Performance monitoring

### Unit Tests
```bash
# Run unit tests
./mvnw test

# Run with coverage
./mvnw test jacoco:report
```

### Test Reports
- HTML reports generated in `test-reports/`
- JSON reports for CI/CD integration
- Performance metrics included

## 🐳 Docker Configuration

### Available Compose Files
- `docker-compose.yml` - Production setup with MySQL
- `docker-compose.dev.yml` - Development setup with auto-reload

### Environment Variables
```env
# Database Configuration
DB_HOST=mysql
DB_PORT=3306
DB_NAME=productdb
DB_USERNAME=root
DB_PASSWORD=rootpassword

# Application Configuration
SPRING_PROFILES_ACTIVE=docker
SERVER_PORT=8080
```

### Custom Docker Build
```bash
# Build image
docker build -t product-api .

# Run container
docker run -p 8080:8080 -e SPRING_PROFILES_ACTIVE=dev product-api
```

## 🗄️ Database Schema

### Product Table
```sql
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    sku VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    category VARCHAR(100),
    brand VARCHAR(100),
    stock_quantity INTEGER NOT NULL DEFAULT 0,
    weight DECIMAL(10,3),
    dimensions VARCHAR(255),
    image_url VARCHAR(500),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    UNIQUE KEY uk_tenant_sku (tenant_id, sku),
    INDEX idx_tenant_category (tenant_id, category),
    INDEX idx_tenant_brand (tenant_id, brand),
    INDEX idx_tenant_active (tenant_id, is_active)
);
```

### Sample Data
The application comes with pre-loaded sample data for two tenants:

**Tenant 1**: Apple products, Samsung devices, computers
**Tenant 2**: Audio equipment, cameras, TVs, footwear

## 🔧 Configuration

### Application Profiles
- `dev` - Development with H2 database
- `docker` - Docker environment with MySQL
- `prod` - Production configuration

### Key Configuration Files
- `application.properties` - Base configuration
- `application-dev.properties` - Development overrides
- `application-docker.properties` - Docker overrides
- `docker-compose.yml` - Container orchestration

## 🔐 Security & Multi-Tenancy

### Tenant Isolation
- **Header-based**: Uses `X-Tenant-ID` header for tenant identification
- **Database Level**: All queries automatically filtered by tenant_id
- **Thread Safety**: ThreadLocal context ensures request isolation
- **Validation**: Comprehensive tenant access validation

### Security Features
- Input validation with detailed error messages
- SQL injection prevention via JPA
- Cross-tenant data access prevention
- Structured error responses

## 📊 Monitoring & Health

### Health Checks
- Application health: `/actuator/health`
- Database connectivity validation
- Custom health indicators

### Logging
- Structured logging with tenant context
- Configurable log levels
- Request/response logging

## 🚀 Deployment

### Docker Deployment
```bash
# Production deployment
docker-compose up -d

# Scale the application
docker-compose up -d --scale product-api=3
```

### CI/CD Integration
The project includes configurations for:
- GitHub Actions
- Newman test automation
- Docker image building
- Automated testing pipelines

### Environment Setup
1. Clone repository
2. Configure environment variables
3. Run `docker-compose up -d`
4. Verify with health checks
5. Run API tests: `./run-api-tests.sh`

## 📝 API Documentation

### Request/Response Examples

#### Create Product Response
```json
{
  "id": 1,
  "name": "iPhone 15 Pro",
  "description": "Latest iPhone with advanced features",
  "sku": "IPHONE15PRO",
  "price": 1099.99,
  "category": "Electronics",
  "brand": "Apple",
  "stockQuantity": 50,
  "isActive": true,
  "weight": null,
  "dimensions": null,
  "imageUrl": null,
  "createdAt": "2025-08-03T19:03:27",
  "updatedAt": "2025-08-03T19:03:27"
}
```

#### Error Response
```json
{
  "error": "VALIDATION_ERROR",
  "message": "Invalid input data",
  "path": "/api/products",
  "status": 400,
  "timestamp": "2025-08-03T19:14:24.850086793",
  "validationErrors": {
    "price": "Price must be positive",
    "name": "Product name is required",
    "sku": "SKU is required"
  }
}
```

### Pagination Response
```json
{
  "content": [/* products array */],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10,
    "sort": {"empty": false, "sorted": true, "unsorted": false}
  },
  "totalPages": 1,
  "totalElements": 6,
  "last": true,
  "size": 10,
  "number": 0,
  "first": true,
  "empty": false
}
```

## 🤝 Contributing

1. Fork the repository
2. Create feature branch: `git checkout -b feature/amazing-feature`
3. Commit changes: `git commit -m 'Add amazing feature'`
4. Push to branch: `git push origin feature/amazing-feature`
5. Open a Pull Request

### Development Guidelines
- Follow Spring Boot best practices
- Maintain test coverage above 80%
- Update API documentation for new endpoints
- Ensure multi-tenant isolation for new features

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙋‍♂️ Support

For questions and support:
- Create an issue in this repository
- Check the [API Testing Documentation](postman/README.md)
- Review the [Testing Overview](TESTING-OVERVIEW.md)

---

**Generated with GitHub Copilot** - A comprehensive multi-tenant Spring Boot application showcasing modern development practices, containerization, and automated testing.
- **Data Validation**: Input validation with meaningful error messages
- **Pagination & Sorting**: Support for paginated results with custom sorting
- **H2 Database**: In-memory database for development and testing

## Technology Stack

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- H2 Database (development)
- Maven
- Lombok

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

### Running the Application

1. Clone the repository
2. Navigate to the project directory
3. Run the application:

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### H2 Console

Access the H2 database console at: `http://localhost:8080/h2-console`

- **JDBC URL**: `jdbc:h2:mem:productdb`
- **Username**: `sa`
- **Password**: `password`

## API Documentation

### Base URL

```
http://localhost:8080/api/products
```

### Headers

All requests must include the tenant identifier:

```
X-Tenant-ID: your-tenant-id
```

If no tenant ID is provided, requests will use "default" as the tenant.

### Endpoints

#### Create Product

```http
POST /api/products
Content-Type: application/json
X-Tenant-ID: tenant1

{
  "name": "iPhone 15 Pro",
  "description": "Latest Apple smartphone",
  "sku": "IPHONE15PRO",
  "price": 999.99,
  "category": "Electronics",
  "brand": "Apple",
  "stockQuantity": 50,
  "isActive": true,
  "weight": 0.187,
  "dimensions": "146.6 x 70.6 x 8.25 mm",
  "imageUrl": "https://example.com/iphone15pro.jpg"
}
```

#### Get Product by ID

```http
GET /api/products/{id}
X-Tenant-ID: tenant1
```

#### Get Product by SKU

```http
GET /api/products/sku/{sku}
X-Tenant-ID: tenant1
```

#### Get All Products (with pagination)

```http
GET /api/products?page=0&size=20&sortBy=name&sortDir=asc&active=true
X-Tenant-ID: tenant1
```

#### Search Products

```http
GET /api/products/search?q=iPhone&page=0&size=10
X-Tenant-ID: tenant1
```

#### Get Products by Category

```http
GET /api/products/category/Electronics?page=0&size=10
X-Tenant-ID: tenant1
```

#### Get Products by Brand

```http
GET /api/products/brand/Apple?page=0&size=10
X-Tenant-ID: tenant1
```

#### Get Products by Price Range

```http
GET /api/products/price-range?minPrice=100&maxPrice=1000&page=0&size=10
X-Tenant-ID: tenant1
```

#### Update Product

```http
PUT /api/products/{id}
Content-Type: application/json
X-Tenant-ID: tenant1

{
  "name": "iPhone 15 Pro Max",
  "price": 1099.99,
  "stockQuantity": 45
}
```

#### Delete Product

```http
DELETE /api/products/{id}
X-Tenant-ID: tenant1
```

#### Get Categories

```http
GET /api/products/categories
X-Tenant-ID: tenant1
```

#### Get Brands

```http
GET /api/products/brands
X-Tenant-ID: tenant1
```

#### Get Low Stock Products

```http
GET /api/products/low-stock?threshold=10
X-Tenant-ID: tenant1
```

### Request Parameters

#### Pagination Parameters

- `page`: Page number (0-based, default: 0)
- `size`: Page size (default: 20)
- `sortBy`: Field to sort by (default: "id")
- `sortDir`: Sort direction ("asc" or "desc", default: "asc")

#### Filter Parameters

- `active`: Filter by active status (true/false)
- `q`: Search term for name and description
- `minPrice`: Minimum price filter
- `maxPrice`: Maximum price filter
- `threshold`: Stock quantity threshold for low-stock filter

## Sample Data

The application initializes with sample data for three tenants:

- **tenant1**: Electronics products (iPhone, MacBook, etc.)
- **tenant2**: Audio and camera equipment
- **default**: Generic accessories

## Multi-Tenancy Implementation

### Tenant Context

The application uses `TenantContext` to maintain tenant information in a thread-local variable:

```java
TenantContext.setCurrentTenant("tenant1");
String currentTenant = TenantContext.getCurrentTenant();
TenantContext.clear();
```

### Tenant Filter

The `TenantFilter` automatically extracts the tenant ID from the `X-Tenant-ID` header and sets it in the context for each request.

### Entity-Level Tenant Isolation

Products are automatically tagged with the tenant ID using JPA callbacks:

```java
@PrePersist
@PreUpdate
private void setTenantId() {
    if (this.tenantId == null) {
        this.tenantId = TenantContext.getCurrentTenant();
    }
}
```

### Repository-Level Filtering

All repository methods include tenant-aware queries:

```java
Optional<Product> findByTenantIdAndId(String tenantId, Long id);
Page<Product> findByTenantId(String tenantId, Pageable pageable);
```

## Error Handling

The API provides structured error responses:

```json
{
  "error": "PRODUCT_NOT_FOUND",
  "message": "Product not found with ID: 123 for tenant: tenant1",
  "path": "/api/products/123",
  "status": 404,
  "timestamp": "2025-08-04T10:30:00"
}
```

## Validation

Request validation includes:

- Required fields validation
- Price positivity validation
- SKU uniqueness per tenant
- Format validation for all fields

## Testing

### Sample API Calls

#### Create a product for tenant1:

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "X-Tenant-ID: tenant1" \
  -d '{
    "name": "Test Product",
    "description": "A test product",
    "sku": "TEST001",
    "price": 99.99,
    "category": "Test",
    "brand": "TestBrand",
    "stockQuantity": 100
  }'
```

#### Get all products for tenant1:

```bash
curl -H "X-Tenant-ID: tenant1" http://localhost:8080/api/products
```

#### Search products for tenant2:

```bash
curl -H "X-Tenant-ID: tenant2" "http://localhost:8080/api/products/search?q=Sony"
```

## Configuration

### Database Configuration

The application uses H2 in-memory database by default. To use MySQL or other databases, update `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/productdb
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
```

### Logging

Debug logging is enabled for the application and SQL queries. Configure in `application.properties`:

```properties
logging.level.com.shopping=DEBUG
logging.level.org.hibernate.SQL=DEBUG
```

## Project Structure

```
src/main/java/com/shopping/productapi/
├── ProductApiApplication.java          # Main application class
├── config/
│   ├── TenantContext.java             # Thread-local tenant context
│   ├── TenantFilter.java              # HTTP filter for tenant extraction
│   └── DataInitializer.java           # Sample data initialization
├── controller/
│   └── ProductController.java         # REST API endpoints
├── dto/
│   ├── CreateProductRequest.java      # Product creation DTO
│   ├── UpdateProductRequest.java      # Product update DTO
│   └── ProductResponse.java           # Product response DTO
├── entity/
│   └── Product.java                   # JPA entity
├── exception/
│   ├── ProductNotFoundException.java   # Custom exceptions
│   ├── DuplicateSkuException.java
│   ├── ErrorResponse.java
│   └── GlobalExceptionHandler.java    # Global error handling
├── repository/
│   └── ProductRepository.java         # Data access layer
└── service/
    └── ProductService.java            # Business logic layer
```

## License

This project is licensed under the MIT License.
