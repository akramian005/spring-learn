package com.learn.catalog.product;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
public class ProductController {

    @GetMapping("/products")
    public List<Product> getAll() {
        return List.of(
                new Product(1L, "PHONE-001", "Смартфон", "6.1 дюйма, 128 ГБ", new BigDecimal("499.99")),
                new Product(2L, "LAPTOP-001", "Ноутбук", "14 дюймов, 16 ГБ RAM", new BigDecimal("1299.00"))
        );
    }
}
