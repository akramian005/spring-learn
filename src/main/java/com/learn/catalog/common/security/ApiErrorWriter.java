package com.learn.catalog.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learn.catalog.common.exception.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

// Ошибки Spring Security (401, 403) возникают в фильтрах — ещё до контроллеров,
// поэтому GlobalExceptionHandler их не видит. Ответ пишем сами, но в том же формате ApiError.
@Component
public class ApiErrorWriter {

    private final ObjectMapper objectMapper;

    public ApiErrorWriter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void write(HttpServletRequest request, HttpServletResponse response,
                      HttpStatus status, String message) throws IOException {
        ApiError body = new ApiError(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                List.of()
        );
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        // Пишем мимо Spring MVC, а у сервлета кодировка по умолчанию ISO-8859-1:
        // без этой строки любая кириллица в сообщении превратилась бы в ????
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getWriter(), body);
    }
}
