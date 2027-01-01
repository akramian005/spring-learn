package com.learn.catalog.offer.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateOfferRequest(
        @NotBlank
        @Size(max = 100)
        String seller,

        @NotNull
        @Positive
        @Digits(integer = 10, fraction = 2)
        BigDecimal price,

        @NotNull
        @PositiveOrZero
        Integer quantity,

        // версия, которую клиент видел, когда читал предложение
        @NotNull
        Long version
) {

    public UpdateOfferRequest {
        seller = seller == null ? null : seller.strip();
    }
}
