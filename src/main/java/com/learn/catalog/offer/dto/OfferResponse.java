package com.learn.catalog.offer.dto;

import com.learn.catalog.offer.Offer;

import java.math.BigDecimal;
import java.time.Instant;

public record OfferResponse(
        Long id,
        Long productId,
        String seller,
        BigDecimal price,
        Integer quantity,
        Instant createdAt,
        Instant updatedAt,
        Long version
) {

    public static OfferResponse from(Offer offer) {
        return new OfferResponse(
                offer.getId(),
                offer.getProduct().getId(),
                offer.getSeller(),
                offer.getPrice(),
                offer.getQuantity(),
                offer.getCreatedAt(),
                offer.getUpdatedAt(),
                offer.getVersion()
        );
    }
}
