package com.shopping.productapi.config;

import com.shopping.productapi.entity.Product;
import com.shopping.productapi.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;

    @Override
    public void run(String... args) throws Exception {
        if (productRepository.count() == 0) {
            log.info("Initializing sample data...");
            initializeSampleData();
            log.info("Sample data initialization completed.");
        }
    }

    private void initializeSampleData() {
        List<Product> sampleProducts = Arrays.asList(
                // Tenant 1 Products
                createProduct("tenant1", "iPhone 15 Pro", "Latest Apple smartphone with A17 Pro chip",
                        "IPHONE15PRO", new BigDecimal("999.99"), "Electronics", "Apple", 50),
                createProduct("tenant1", "Samsung Galaxy S24", "Premium Android smartphone",
                        "GALAXYS24", new BigDecimal("799.99"), "Electronics", "Samsung", 30),
                createProduct("tenant1", "MacBook Air M3", "Ultra-thin laptop with M3 chip",
                        "MACBOOK_AIR_M3", new BigDecimal("1199.99"), "Computers", "Apple", 20),
                createProduct("tenant1", "Dell XPS 13", "Premium ultrabook",
                        "DELL_XPS13", new BigDecimal("999.99"), "Computers", "Dell", 15),
                createProduct("tenant1", "Nike Air Max 270", "Comfortable running shoes",
                        "NIKE_AM270", new BigDecimal("150.00"), "Footwear", "Nike", 100),

                // Tenant 2 Products
                createProduct("tenant2", "Sony WH-1000XM5", "Noise-canceling headphones",
                        "SONY_WH1000XM5", new BigDecimal("399.99"), "Audio", "Sony", 25),
                createProduct("tenant2", "iPad Pro 12.9", "Professional tablet",
                        "IPAD_PRO_129", new BigDecimal("1099.99"), "Tablets", "Apple", 40),
                createProduct("tenant2", "Adidas Ultraboost 22", "Premium running shoes",
                        "ADIDAS_UB22", new BigDecimal("180.00"), "Footwear", "Adidas", 75),
                createProduct("tenant2", "Canon EOS R6", "Mirrorless camera",
                        "CANON_EOSR6", new BigDecimal("2499.99"), "Cameras", "Canon", 10),
                createProduct("tenant2", "LG OLED C3 55\"", "4K OLED Smart TV",
                        "LG_OLEDC3_55", new BigDecimal("1499.99"), "TVs", "LG", 8),

                // Default tenant products
                createProduct("default", "Generic Bluetooth Speaker", "Portable wireless speaker",
                        "BT_SPEAKER_001", new BigDecimal("49.99"), "Audio", "Generic", 200),
                createProduct("default", "USB-C Cable", "High-speed charging cable",
                        "USBC_CABLE", new BigDecimal("19.99"), "Accessories", "Generic", 500),
                createProduct("default", "Wireless Mouse", "Ergonomic wireless mouse",
                        "WIRELESS_MOUSE", new BigDecimal("29.99"), "Accessories", "Generic", 150));

        productRepository.saveAll(sampleProducts);
    }

    private Product createProduct(String tenantId, String name, String description, String sku,
            BigDecimal price, String category, String brand, Integer stock) {
        Product product = new Product();
        product.setTenantId(tenantId);
        product.setName(name);
        product.setDescription(description);
        product.setSku(sku);
        product.setPrice(price);
        product.setCategory(category);
        product.setBrand(brand);
        product.setStockQuantity(stock);
        product.setIsActive(true);
        return product;
    }
}
