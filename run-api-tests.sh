#!/bin/bash

# Product API Automated Testing Script
# This script runs comprehensive API tests using Newman (Postman CLI)

echo "🚀 Starting Product API Automated Tests"
echo "========================================"

# Check if Newman is installed
if ! command -v newman &> /dev/null; then
    echo "❌ Newman is not installed. Installing Newman..."
    npm install -g newman
    if [ $? -ne 0 ]; then
        echo "❌ Failed to install Newman. Please install Node.js and npm first."
        exit 1
    fi
fi

# Check if the API is running
echo "🔍 Checking if API is running on http://localhost:8080..."
if ! curl -s http://localhost:8080/actuator/health > /dev/null; then
    echo "❌ API is not running. Please start the application first:"
    echo "   docker-compose up -d"
    exit 1
fi

echo "✅ API is running"

# Set test configuration
COLLECTION_FILE="postman/Product-API-Tests-Fixed.postman_collection.json"
ENVIRONMENT_FILE="postman/test-environment.json"
REPORT_DIR="test-reports"
TIMESTAMP=$(date +"%Y%m%d_%H%M%S")

# Create reports directory
mkdir -p "$REPORT_DIR"

echo "📋 Running API Tests..."
echo "Collection: $COLLECTION_FILE"
echo "Environment: $ENVIRONMENT_FILE"
echo ""

# Run Newman tests with detailed reporting
newman run "$COLLECTION_FILE" \
    --environment "$ENVIRONMENT_FILE" \
    --reporters cli,html,json \
    --reporter-html-export "$REPORT_DIR/api-test-report-$TIMESTAMP.html" \
    --reporter-json-export "$REPORT_DIR/api-test-results-$TIMESTAMP.json" \
    --verbose \
    --delay-request 500 \
    --timeout-request 10000

# Check if tests passed
if [ $? -eq 0 ]; then
    echo ""
    echo "✅ All API tests passed successfully!"
    echo "📊 Test reports generated:"
    echo "   - HTML Report: $REPORT_DIR/api-test-report-$TIMESTAMP.html"
    echo "   - JSON Report: $REPORT_DIR/api-test-results-$TIMESTAMP.json"
else
    echo ""
    echo "❌ Some API tests failed. Please check the reports for details."
    exit 1
fi

echo ""
echo "🎉 API Testing Complete!"
