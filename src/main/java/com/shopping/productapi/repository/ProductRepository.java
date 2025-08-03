package com.shopping.productapi.repository;

import com.shopping.productapi.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Find by tenant and ID
    Optional<Product> findByTenantIdAndId(String tenantId, Long id);

    // Find by tenant and SKU
    Optional<Product> findByTenantIdAndSku(String tenantId, String sku);

    // Find all products for a tenant
    Page<Product> findByTenantId(String tenantId, Pageable pageable);

    // Find active products for a tenant
    Page<Product> findByTenantIdAndIsActive(String tenantId, Boolean isActive, Pageable pageable);

    // Find products by category for a tenant
    Page<Product> findByTenantIdAndCategoryIgnoreCase(String tenantId, String category, Pageable pageable);

    // Find products by brand for a tenant
    Page<Product> findByTenantIdAndBrandIgnoreCase(String tenantId, String brand, Pageable pageable);

    // Find products by price range for a tenant
    Page<Product> findByTenantIdAndPriceBetween(String tenantId, BigDecimal minPrice, BigDecimal maxPrice,
            Pageable pageable);

    // Search products by name or description for a tenant
    @Query("SELECT p FROM Product p WHERE p.tenantId = :tenantId AND " +
            "(LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Product> searchByNameOrDescription(@Param("tenantId") String tenantId,
            @Param("searchTerm") String searchTerm,
            Pageable pageable);

    // Find products with low stock for a tenant
    List<Product> findByTenantIdAndStockQuantityLessThan(String tenantId, Integer threshold);

    // Get all categories for a tenant
    @Query("SELECT DISTINCT p.category FROM Product p WHERE p.tenantId = :tenantId AND p.category IS NOT NULL")
    List<String> findDistinctCategoriesByTenantId(@Param("tenantId") String tenantId);

    // Get all brands for a tenant
    @Query("SELECT DISTINCT p.brand FROM Product p WHERE p.tenantId = :tenantId AND p.brand IS NOT NULL")
    List<String> findDistinctBrandsByTenantId(@Param("tenantId") String tenantId);

    // Check if SKU exists for tenant
    boolean existsByTenantIdAndSku(String tenantId, String sku);

    // Count products by tenant
    long countByTenantId(String tenantId);

    // Count active products by tenant
    long countByTenantIdAndIsActive(String tenantId, Boolean isActive);
}
