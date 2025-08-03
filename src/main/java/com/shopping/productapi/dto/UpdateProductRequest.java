package com.shopping.productapi.dto;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProductRequest {

    private String name;

    private String description;

    @Positive(message = "Price must be positive")
    private BigDecimal price;

    private String category;

    private String brand;

    private Integer stockQuantity;

    private Boolean isActive;

    private Double weight;

    private String dimensions;

    private String imageUrl;
}
