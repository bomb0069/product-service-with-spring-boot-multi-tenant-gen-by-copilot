package com.shopping.productapi.service;

import com.shopping.productapi.config.TenantContext;
import com.shopping.productapi.dto.CreateProductRequest;
import com.shopping.productapi.dto.ProductResponse;
import com.shopping.productapi.dto.UpdateProductRequest;
import com.shopping.productapi.entity.Product;
import com.shopping.productapi.exception.ProductNotFoundException;
import com.shopping.productapi.exception.DuplicateSkuException;
import com.shopping.productapi.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    public ProductResponse createProduct(CreateProductRequest request) {
        String tenantId = TenantContext.getCurrentTenant();
        log.info("Creating product for tenant: {}, SKU: {}", tenantId, request.getSku());

        // Check if SKU already exists for this tenant
        if (productRepository.existsByTenantIdAndSku(tenantId, request.getSku())) {
            throw new DuplicateSkuException(
                    "Product with SKU '" + request.getSku() + "' already exists for tenant: " + tenantId);
        }

        Product product = new Product();
        product.setTenantId(tenantId);
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setSku(request.getSku());
        product.setPrice(request.getPrice());
        product.setCategory(request.getCategory());
        product.setBrand(request.getBrand());
        product.setStockQuantity(request.getStockQuantity());
        product.setIsActive(request.getIsActive());
        product.setWeight(request.getWeight());
        product.setDimensions(request.getDimensions());
        product.setImageUrl(request.getImageUrl());

        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with ID: {} for tenant: {}", savedProduct.getId(), tenantId);

        return mapToResponse(savedProduct);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        String tenantId = TenantContext.getCurrentTenant();
        log.debug("Fetching product with ID: {} for tenant: {}", id, tenantId);

        Product product = productRepository.findByTenantIdAndId(tenantId, id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with ID: " + id + " for tenant: " + tenantId));

        return mapToResponse(product);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductBySku(String sku) {
        String tenantId = TenantContext.getCurrentTenant();
        log.debug("Fetching product with SKU: {} for tenant: {}", sku, tenantId);

        Product product = productRepository.findByTenantIdAndSku(tenantId, sku)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with SKU: " + sku + " for tenant: " + tenantId));

        return mapToResponse(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        String tenantId = TenantContext.getCurrentTenant();
        log.debug("Fetching all products for tenant: {}", tenantId);

        return productRepository.findByTenantId(tenantId, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getActiveProducts(Pageable pageable) {
        String tenantId = TenantContext.getCurrentTenant();
        log.debug("Fetching active products for tenant: {}", tenantId);

        return productRepository.findByTenantIdAndIsActive(tenantId, true, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByCategory(String category, Pageable pageable) {
        String tenantId = TenantContext.getCurrentTenant();
        log.debug("Fetching products by category: {} for tenant: {}", category, tenantId);

        return productRepository.findByTenantIdAndCategoryIgnoreCase(tenantId, category, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByBrand(String brand, Pageable pageable) {
        String tenantId = TenantContext.getCurrentTenant();
        log.debug("Fetching products by brand: {} for tenant: {}", brand, tenantId);

        return productRepository.findByTenantIdAndBrandIgnoreCase(tenantId, brand, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        String tenantId = TenantContext.getCurrentTenant();
        log.debug("Fetching products by price range: {} - {} for tenant: {}", minPrice, maxPrice, tenantId);

        return productRepository.findByTenantIdAndPriceBetween(tenantId, minPrice, maxPrice, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(String searchTerm, Pageable pageable) {
        String tenantId = TenantContext.getCurrentTenant();
        log.debug("Searching products with term: {} for tenant: {}", searchTerm, tenantId);

        return productRepository.searchByNameOrDescription(tenantId, searchTerm, pageable)
                .map(this::mapToResponse);
    }

    public ProductResponse updateProduct(Long id, UpdateProductRequest request) {
        String tenantId = TenantContext.getCurrentTenant();
        log.info("Updating product with ID: {} for tenant: {}", id, tenantId);

        Product product = productRepository.findByTenantIdAndId(tenantId, id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with ID: " + id + " for tenant: " + tenantId));

        // Update only non-null fields
        if (request.getName() != null) {
            product.setName(request.getName());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }
        if (request.getPrice() != null) {
            product.setPrice(request.getPrice());
        }
        if (request.getCategory() != null) {
            product.setCategory(request.getCategory());
        }
        if (request.getBrand() != null) {
            product.setBrand(request.getBrand());
        }
        if (request.getStockQuantity() != null) {
            product.setStockQuantity(request.getStockQuantity());
        }
        if (request.getIsActive() != null) {
            product.setIsActive(request.getIsActive());
        }
        if (request.getWeight() != null) {
            product.setWeight(request.getWeight());
        }
        if (request.getDimensions() != null) {
            product.setDimensions(request.getDimensions());
        }
        if (request.getImageUrl() != null) {
            product.setImageUrl(request.getImageUrl());
        }

        Product updatedProduct = productRepository.save(product);
        log.info("Product updated successfully with ID: {} for tenant: {}", updatedProduct.getId(), tenantId);

        return mapToResponse(updatedProduct);
    }

    public void deleteProduct(Long id) {
        String tenantId = TenantContext.getCurrentTenant();
        log.info("Deleting product with ID: {} for tenant: {}", id, tenantId);

        Product product = productRepository.findByTenantIdAndId(tenantId, id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with ID: " + id + " for tenant: " + tenantId));

        productRepository.delete(product);
        log.info("Product deleted successfully with ID: {} for tenant: {}", id, tenantId);
    }

    @Transactional(readOnly = true)
    public List<String> getCategories() {
        String tenantId = TenantContext.getCurrentTenant();
        log.debug("Fetching categories for tenant: {}", tenantId);

        return productRepository.findDistinctCategoriesByTenantId(tenantId);
    }

    @Transactional(readOnly = true)
    public List<String> getBrands() {
        String tenantId = TenantContext.getCurrentTenant();
        log.debug("Fetching brands for tenant: {}", tenantId);

        return productRepository.findDistinctBrandsByTenantId(tenantId);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getLowStockProducts(Integer threshold) {
        String tenantId = TenantContext.getCurrentTenant();
        log.debug("Fetching low stock products (threshold: {}) for tenant: {}", threshold, tenantId);

        return productRepository.findByTenantIdAndStockQuantityLessThan(tenantId, threshold)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private ProductResponse mapToResponse(Product product) {
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        response.setSku(product.getSku());
        response.setPrice(product.getPrice());
        response.setCategory(product.getCategory());
        response.setBrand(product.getBrand());
        response.setStockQuantity(product.getStockQuantity());
        response.setIsActive(product.getIsActive());
        response.setWeight(product.getWeight());
        response.setDimensions(product.getDimensions());
        response.setImageUrl(product.getImageUrl());
        response.setCreatedAt(product.getCreatedAt());
        response.setUpdatedAt(product.getUpdatedAt());
        return response;
    }
}
