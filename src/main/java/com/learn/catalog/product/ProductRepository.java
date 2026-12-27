package com.learn.catalog.product;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Подгружаем категорию тем же запросом (JOIN), иначе на каждую категорию будет отдельный SELECT
    @Override
    @EntityGraph(attributePaths = "category")
    List<Product> findAll();

    boolean existsByCategoryId(Long categoryId);
}
