package com.learn.catalog.common.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

// 401: «я не знаю, кто ты» — нет логина и пароля или они неверные
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ApiErrorWriter apiErrorWriter;

    public RestAuthenticationEntryPoint(ApiErrorWriter apiErrorWriter) {
        this.apiErrorWriter = apiErrorWriter;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        // По стандарту HTTP ответ 401 говорит клиенту, каким способом входить
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"catalog\"");
        apiErrorWriter.write(request, response, HttpStatus.UNAUTHORIZED, "Authentication required");
    }
}
