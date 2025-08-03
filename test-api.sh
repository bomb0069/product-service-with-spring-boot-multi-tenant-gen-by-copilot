#!/bin/bash

# Multi-Tenant Product API Test Script
# This script demonstrates the multi-tenant functionality

BASE_URL="http://localhost:8080/api/products"

echo "=== Multi-Tenant Product API Test ==="
echo "Base URL: $BASE_URL"
echo ""

# Function to make API calls with tenant header
call_api() {
    local method=$1
    local tenant=$2
    local endpoint=$3
    local data=$4
    
    echo "[$tenant] $method $endpoint"
    if [ -n "$data" ]; then
        curl -s -X "$method" \
             -H "Content-Type: application/json" \
             -H "X-Tenant-ID: $tenant" \
             -d "$data" \
             "$BASE_URL$endpoint" | jq '.'
    else
        curl -s -X "$method" \
             -H "X-Tenant-ID: $tenant" \
             "$BASE_URL$endpoint" | jq '.'
    fi
    echo ""
}

# Wait for application to start
echo "Waiting for application to start..."
sleep 10

# Test 1: Create products for different tenants
echo "=== Test 1: Creating products for different tenants ==="

call_api "POST" "tenant1" "" '{
  "name": "MacBook Pro M3",
  "description": "Latest MacBook Pro with M3 chip",
  "sku": "MACBOOK_PRO_M3",
  "price": 2399.99,
  "category": "Laptops",
  "brand": "Apple",
  "stockQuantity": 25,
  "isActive": true
}'

call_api "POST" "tenant2" "" '{
  "name": "ThinkPad X1 Carbon",
  "description": "Business laptop with excellent keyboard",
  "sku": "THINKPAD_X1_CARBON",
  "price": 1899.99,
  "category": "Laptops",
  "brand": "Lenovo",
  "stockQuantity": 30,
  "isActive": true
}'

call_api "POST" "store1" "" '{
  "name": "Gaming Chair",
  "description": "Ergonomic gaming chair with RGB lighting",
  "sku": "GAMING_CHAIR_RGB",
  "price": 299.99,
  "category": "Furniture",
  "brand": "RazerTech",
  "stockQuantity": 15,
  "isActive": true
}'

# Test 2: List products for each tenant
echo "=== Test 2: Listing products by tenant ==="

echo "Products for tenant1:"
call_api "GET" "tenant1" ""

echo "Products for tenant2:"
call_api "GET" "tenant2" ""

echo "Products for store1:"
call_api "GET" "store1" ""

# Test 3: Search products within tenant
echo "=== Test 3: Searching products within tenant ==="

echo "Searching for 'MacBook' in tenant1:"
call_api "GET" "tenant1" "/search?q=MacBook"

echo "Searching for 'MacBook' in tenant2 (should find nothing):"
call_api "GET" "tenant2" "/search?q=MacBook"

# Test 4: Get categories and brands by tenant
echo "=== Test 4: Categories and brands by tenant ==="

echo "Categories for tenant1:"
call_api "GET" "tenant1" "/categories"

echo "Brands for tenant2:"
call_api "GET" "tenant2" "/brands"

# Test 5: Try to access product from different tenant (should fail)
echo "=== Test 5: Cross-tenant access test ==="

echo "Getting first product ID from tenant1..."
PRODUCT_ID=$(curl -s -H "X-Tenant-ID: tenant1" "$BASE_URL" | jq -r '.content[0].id // empty')

if [ -n "$PRODUCT_ID" ]; then
    echo "Trying to access tenant1 product (ID: $PRODUCT_ID) from tenant2 (should fail):"
    call_api "GET" "tenant2" "/$PRODUCT_ID"
else
    echo "No products found in tenant1"
fi

echo "=== Test completed ==="
