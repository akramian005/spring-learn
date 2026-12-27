package com.learn.catalog.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Подгружаем категорию тем же запросом (JOIN), иначе на каждую категорию будет отдельный SELECT
    @Override
    @EntityGraph(attributePaths = "category")
    Page<Product> findAll(Pageable pageable);

    @Query(value = """
            select p from Product p
            join fetch p.category c
            where c.id = :categoryId
            """,
            countQuery = """
            select count(p) from Product p
            where p.category.id = :categoryId
            """)
    Page<Product> findAllByCategoryId(Long categoryId, Pageable pageable);

    boolean existsBySku(String sku);

    boolean existsBySkuAndIdNot(String sku, Long id);

    boolean existsByCategoryId(Long categoryId);
}
