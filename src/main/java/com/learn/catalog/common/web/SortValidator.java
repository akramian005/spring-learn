package com.learn.catalog.common.web;

import com.learn.catalog.common.exception.BadRequestException;
import org.springframework.data.domain.Sort;

import java.util.List;

// Сортировать можно только по полям из белого списка: клиент не должен
// знать внутренние имена полей сущности, а запрос — падать на неизвестном поле.
public final class SortValidator {

    private SortValidator() {
    }

    public static void validate(Sort sort, List<String> allowedProperties) {
        for (Sort.Order order : sort) {
            if (!allowedProperties.contains(order.getProperty())) {
                throw new BadRequestException("Unknown sort property '%s', allowed: %s"
                        .formatted(order.getProperty(), String.join(", ", allowedProperties)));
            }
        }
    }
}
