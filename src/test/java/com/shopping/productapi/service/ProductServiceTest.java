package com.shopping.productapi.service;

import com.shopping.productapi.config.TenantContext;
import com.shopping.productapi.dto.CreateProductRequest;
import com.shopping.productapi.dto.ProductResponse;
import com.shopping.productapi.exception.ProductNotFoundException;
import com.shopping.productapi.repository.ProductRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class ProductServiceTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void testCreateAndRetrieveProductForTenant1() {
        // Set tenant context
        TenantContext.setCurrentTenant("tenant1");

        // Create product
        CreateProductRequest request = new CreateProductRequest();
        request.setName("Test Product 1");
        request.setDescription("Description for test product 1");
        request.setSku("TEST001");
        request.setPrice(new BigDecimal("99.99"));
        request.setCategory("Test Category");
        request.setBrand("Test Brand");
        request.setStockQuantity(100);

        ProductResponse createdProduct = productService.createProduct(request);

        // Verify product was created
        assertNotNull(createdProduct);
        assertNotNull(createdProduct.getId());
        assertEquals("Test Product 1", createdProduct.getName());
        assertEquals("TEST001", createdProduct.getSku());

        // Retrieve product
        ProductResponse retrievedProduct = productService.getProductById(createdProduct.getId());
        assertNotNull(retrievedProduct);
        assertEquals(createdProduct.getId(), retrievedProduct.getId());
        assertEquals("Test Product 1", retrievedProduct.getName());
    }

    @Test
    void testTenantIsolation() {
        // Create product for tenant1
        TenantContext.setCurrentTenant("tenant1");
        CreateProductRequest request1 = new CreateProductRequest();
        request1.setName("Tenant 1 Product");
        request1.setSku("T1_PROD001");
        request1.setPrice(new BigDecimal("100.00"));
        request1.setStockQuantity(50);

        ProductResponse tenant1Product = productService.createProduct(request1);

        // Create product for tenant2
        TenantContext.setCurrentTenant("tenant2");
        CreateProductRequest request2 = new CreateProductRequest();
        request2.setName("Tenant 2 Product");
        request2.setSku("T2_PROD001");
        request2.setPrice(new BigDecimal("200.00"));
        request2.setStockQuantity(30);

        ProductResponse tenant2Product = productService.createProduct(request2);

        // Verify tenant1 can see only their product
        TenantContext.setCurrentTenant("tenant1");
        Page<ProductResponse> tenant1Products = productService.getAllProducts(PageRequest.of(0, 10));
        assertEquals(1, tenant1Products.getTotalElements());
        assertEquals("Tenant 1 Product", tenant1Products.getContent().get(0).getName());

        // Verify tenant1 cannot see tenant2's product
        assertThrows(ProductNotFoundException.class, () -> {
            productService.getProductById(tenant2Product.getId());
        });

        // Verify tenant2 can see only their product
        TenantContext.setCurrentTenant("tenant2");
        Page<ProductResponse> tenant2Products = productService.getAllProducts(PageRequest.of(0, 10));
        assertEquals(1, tenant2Products.getTotalElements());
        assertEquals("Tenant 2 Product", tenant2Products.getContent().get(0).getName());

        // Verify tenant2 cannot see tenant1's product
        assertThrows(ProductNotFoundException.class, () -> {
            productService.getProductById(tenant1Product.getId());
        });
    }

    @Test
    void testProductSearchWithinTenant() {
        // Set tenant context
        TenantContext.setCurrentTenant("tenant1");

        // Create multiple products
        CreateProductRequest request1 = new CreateProductRequest();
        request1.setName("iPhone 15");
        request1.setDescription("Latest iPhone");
        request1.setSku("IPHONE15");
        request1.setPrice(new BigDecimal("999.99"));
        request1.setCategory("Electronics");
        request1.setBrand("Apple");
        request1.setStockQuantity(50);

        CreateProductRequest request2 = new CreateProductRequest();
        request2.setName("Samsung Galaxy");
        request2.setDescription("Android smartphone");
        request2.setSku("GALAXY001");
        request2.setPrice(new BigDecimal("799.99"));
        request2.setCategory("Electronics");
        request2.setBrand("Samsung");
        request2.setStockQuantity(30);

        productService.createProduct(request1);
        productService.createProduct(request2);

        // Search by name
        Page<ProductResponse> searchResults = productService.searchProducts("iPhone", PageRequest.of(0, 10));
        assertEquals(1, searchResults.getTotalElements());
        assertEquals("iPhone 15", searchResults.getContent().get(0).getName());

        // Search by category
        Page<ProductResponse> categoryResults = productService.getProductsByCategory("Electronics",
                PageRequest.of(0, 10));
        assertEquals(2, categoryResults.getTotalElements());

        // Search by brand
        Page<ProductResponse> brandResults = productService.getProductsByBrand("Apple", PageRequest.of(0, 10));
        assertEquals(1, brandResults.getTotalElements());
        assertEquals("iPhone 15", brandResults.getContent().get(0).getName());
    }
}
