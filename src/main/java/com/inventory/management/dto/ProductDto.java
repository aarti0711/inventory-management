package com.inventory.management.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ProductDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {
        @NotBlank(message = "SKU is required")
        private String sku;

        @NotBlank(message = "Product name is required")
        private String name;

        private String description;

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.0", message = "Price must be non-negative")
        private BigDecimal price;

        @NotNull(message = "Quantity is required")
        @Min(value = 0, message = "Quantity cannot be negative")
        private Integer quantity;

        @Min(value = 0, message = "Reorder level cannot be negative")
        private Integer reorderLevel;

        private Long categoryId;
        private Long supplierId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private String sku;
        private String name;
        private String description;
        private BigDecimal price;
        private Integer quantity;
        private Integer reorderLevel;
        private boolean lowStock;
        private String categoryName;
        private Long categoryId;
        private String supplierName;
        private Long supplierId;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
