package com.learn.catalog.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Подгружаем категорию тем же запросом (JOIN), иначе на каждую категорию будет отдельный SELECT
    @Override
    @EntityGraph(attributePaths = "category")
    Page<Product> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Page<Product> findAllByCategoryId(Long categoryId, Pageable pageable);

    boolean existsByCategoryId(Long categoryId);
}
