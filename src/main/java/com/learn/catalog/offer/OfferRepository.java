package com.learn.catalog.offer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OfferRepository extends JpaRepository<Offer, Long> {

    // o.product.id Hibernate превращает прямо в колонку product_id — без JOIN с products
    @Query("select o from Offer o where o.product.id = :productId")
    Page<Offer> findAllByProductId(Long productId, Pageable pageable);
}
