# Product API Automated Testing

This directory contains comprehensive automated API tests for the multi-tenant product management system using Postman collections and Newman CLI runner.

## Overview

The test suite validates:
- **CRUD Operations**: Create, Read, Update, Delete operations for products
- **Multi-tenant Isolation**: Ensures data separation between tenants
- **Data Validation**: Verifies all response fields match expected database values
- **Error Handling**: Tests various error scenarios and edge cases
- **API Contract**: Validates response structure and data types

## Test Structure

### 1. Health Check Tests
- Verifies API availability and response time
- Ensures application is ready for testing

### 2. Tenant 1 Product Management
- **Create Products**: Tests product creation with validation
- **Retrieve Products**: Tests individual and bulk product retrieval
- **Search Functionality**: Tests search by name, category, and brand
- **Update Operations**: Tests product modification
- **Data Validation**: Ensures all fields match input data exactly

### 3. Tenant 2 Product Management
- **Isolated Operations**: Creates products under different tenant
- **Tenant Verification**: Ensures tenant-specific data access

### 4. Multi-Tenant Isolation Tests
- **Cross-tenant Access**: Verifies tenants cannot access each other's data
- **Data Separation**: Confirms strict tenant isolation

### 5. Error Handling Tests
- **Missing Headers**: Tests behavior without tenant header
- **Invalid IDs**: Tests access to non-existent products
- **Invalid Data**: Tests validation of malformed requests

### 6. Cleanup Tests
- **Data Cleanup**: Removes test data and verifies deletion

## Files

```
postman/
├── Product-API-Tests.postman_collection.json  # Main test collection
├── test-environment.json                      # Environment variables
└── README.md                                  # This documentation

newman.json                                    # Newman configuration
package.json                                   # Node.js dependencies
run-api-tests.sh                              # Test execution script
```

## Prerequisites

1. **Node.js and npm** (for Newman installation)
2. **Running API** on http://localhost:8080
3. **Docker** (if running via containers)

## Installation

### Option 1: Quick Setup
```bash
# Install Newman globally
npm install -g newman newman-reporter-html

# Or install project dependencies
npm install
```

### Option 2: Using the automated script
```bash
# The script will auto-install Newman if not present
./run-api-tests.sh
```

## Running Tests

### Method 1: Using the Test Script (Recommended)
```bash
# Make script executable (if not already)
chmod +x run-api-tests.sh

# Run all tests with comprehensive reporting
./run-api-tests.sh
```

### Method 2: Using npm scripts
```bash
# Run tests with HTML report
npm run test

# Run tests for CI/CD (JUnit format)
npm run test:ci

# Install Newman globally
npm run install-newman
```

### Method 3: Direct Newman Commands
```bash
# Basic test run
newman run postman/Product-API-Tests.postman_collection.json \
  --environment postman/test-environment.json

# With detailed reporting
newman run postman/Product-API-Tests.postman_collection.json \
  --environment postman/test-environment.json \
  --reporters cli,html,json \
  --reporter-html-export test-reports/api-test-report.html \
  --reporter-json-export test-reports/api-test-results.json

# Using configuration file
newman run --config newman.json
```

## Test Configuration

### Environment Variables
The tests use the following environment variables (configured in `test-environment.json`):

```json
{
  "base_url": "http://localhost:8080",
  "tenant1_id": "tenant1",
  "tenant2_id": "tenant2"
}
```

### Collection Variables
Dynamic variables are set during test execution:
- `tenant1_product1_id`: ID of first product created for tenant1
- `tenant1_product2_id`: ID of second product created for tenant1
- `tenant2_product1_id`: ID of product created for tenant2

## Test Validation

Each test includes comprehensive validation:

### Data Validation Example
```javascript
pm.test('Product data matches input', function () {
    const response = pm.response.json();
    const requestBody = JSON.parse(pm.request.body.raw);
    
    pm.expect(response.name).to.eql(requestBody.name);
    pm.expect(response.description).to.eql(requestBody.description);
    pm.expect(response.sku).to.eql(requestBody.sku);
    pm.expect(parseFloat(response.price)).to.eql(requestBody.price);
    pm.expect(response.category).to.eql(requestBody.category);
    pm.expect(response.brand).to.eql(requestBody.brand);
    pm.expect(response.stockQuantity).to.eql(requestBody.stockQuantity);
});
```

### Response Structure Validation
```javascript
pm.test('Response has valid product structure', function () {
    const response = pm.response.json();
    pm.expect(response).to.have.property('id');
    pm.expect(response).to.have.property('name');
    pm.expect(response).to.have.property('description');
    pm.expect(response).to.have.property('sku');
    pm.expect(response).to.have.property('price');
    pm.expect(response).to.have.property('category');
    pm.expect(response).to.have.property('brand');
    pm.expect(response).to.have.property('stockQuantity');
    pm.expect(response).to.have.property('createdAt');
    pm.expect(response).to.have.property('updatedAt');
});
```

## Test Reports

After running tests, reports are generated in the `test-reports/` directory:

- **HTML Report**: Visual test results with detailed information
- **JSON Report**: Machine-readable test results for CI/CD integration
- **JUnit Report**: XML format for integration with CI/CD systems

## CI/CD Integration

### GitHub Actions Example
```yaml
name: API Tests
on: [push, pull_request]
jobs:
  api-tests:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-node@v3
        with:
          node-version: '18'
      - name: Install Newman
        run: npm install -g newman newman-reporter-junit
      - name: Start Application
        run: docker-compose up -d
      - name: Wait for API
        run: |
          until curl -f http://localhost:8080/actuator/health; do
            sleep 5
          done
      - name: Run API Tests
        run: npm run test:ci
      - name: Publish Test Results
        uses: dorny/test-reporter@v1
        if: success() || failure()
        with:
          name: API Test Results
          path: test-reports/junit-results.xml
          reporter: java-junit
```

## Test Data

The tests use the following sample data:

### Tenant 1 Products
1. **iPhone 15 Pro**
   - SKU: IPHONE15PRO
   - Price: $1099.99
   - Category: Electronics
   - Brand: Apple
   - Stock: 50

2. **MacBook Air M2**
   - SKU: MACBOOKAIR_M2
   - Price: $1299.99
   - Category: Electronics
   - Brand: Apple
   - Stock: 25

### Tenant 2 Products
1. **Samsung Galaxy S24**
   - SKU: GALAXY_S24
   - Price: $899.99
   - Category: Electronics
   - Brand: Samsung
   - Stock: 75

## Troubleshooting

### Common Issues

1. **API Not Running**
   ```bash
   # Start the application
   docker-compose up -d
   
   # Check status
   docker-compose ps
   ```

2. **Newman Not Found**
   ```bash
   # Install Newman globally
   npm install -g newman
   ```

3. **Port Conflicts**
   ```bash
   # Check if port 8080 is in use
   lsof -i :8080
   
   # Update base_url in test-environment.json if using different port
   ```

4. **Test Failures**
   - Check application logs: `docker-compose logs product-api`
   - Verify database connectivity: `docker-compose logs mysql`
   - Review test reports in `test-reports/` directory

### Debug Mode
Run tests with additional debugging:
```bash
newman run postman/Product-API-Tests.postman_collection.json \
  --environment postman/test-environment.json \
  --verbose \
  --debug
```

## Best Practices

1. **Clean State**: Each test run starts with a clean state
2. **Isolation**: Tests are designed to be independent
3. **Validation**: Comprehensive field-by-field validation
4. **Error Handling**: Tests cover both success and error scenarios
5. **Documentation**: Each test is well-documented with clear assertions

## Contributing

When adding new tests:
1. Follow the existing test structure
2. Include comprehensive validation
3. Add appropriate error handling tests
4. Update this documentation
5. Ensure tests are isolated and repeatable
