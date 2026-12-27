package com.learn.catalog.product;

import java.math.BigDecimal;

public class Product {

    private Long id;
    private String sku;
    private String name;
    private String description;
    private BigDecimal price;

    public Product(Long id, String sku, String name, String description, BigDecimal price) {
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
