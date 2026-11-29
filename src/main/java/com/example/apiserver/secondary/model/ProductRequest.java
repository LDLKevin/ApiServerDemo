package com.example.apiserver.secondary.model;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductRequest(
        @NotBlank @Size(max = 32) String sku,
        @NotBlank @Size(max = 100) String name,
        @NotNull @DecimalMin("0.00") BigDecimal price,
        @NotNull @PositiveOrZero Integer stock) {

    public Product toProduct() {
        var p = new Product();
        p.setSku(sku);
        p.setName(name);
        p.setPrice(price);
        p.setStock(stock);
        return p;
    }
}
