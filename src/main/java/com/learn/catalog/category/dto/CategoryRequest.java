package com.learn.catalog.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank
        @Size(max = 100)
        String name
) {

    // Компактный конструктор record: выполняется при разборе JSON, ещё до @Valid.
    // null не трогаем — его отклонит @NotBlank с понятным сообщением.
    public CategoryRequest {
        name = name == null ? null : name.strip();
    }
}
