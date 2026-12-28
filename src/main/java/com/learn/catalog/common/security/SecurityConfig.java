package com.learn.catalog.common.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   RestAuthenticationEntryPoint authenticationEntryPoint,
                                                   RestAccessDeniedHandler accessDeniedHandler) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // страница ошибок Spring Boot: если её закрыть, любая ошибка в фильтрах
                        // (даже 500) превращается в 401 — так было в 14.1 и 14.4
                        .requestMatchers("/error").permitAll()
                        // читать каталог может кто угодно — открываю явно только каталог,
                        // а не весь /api/v1/**: новые эндпоинты должны быть закрыты по умолчанию
                        .requestMatchers(HttpMethod.GET, "/api/v1/categories/**", "/api/v1/products/**").permitAll()
                        // «кто я» — любому, кто вошёл, с любой ролью
                        .requestMatchers(HttpMethod.GET, "/api/v1/users/me").authenticated()
                        // менять каталог (POST, PUT, DELETE) — только администратор
                        .anyRequest().hasRole("ADMIN")
                )
                // тот же entry point и для неверного пароля — у httpBasic он свой
                .httpBasic(basic -> basic.authenticationEntryPoint(authenticationEntryPoint))
                // 401 и 403 — в формате ApiError, как все остальные ошибки API
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                // REST API без cookie: логин и пароль приходят в каждом запросе заголовком,
                // браузер сам их не подставляет -> защита от CSRF не нужна (подробно в 14.3)
                .csrf(AbstractHttpConfigurer::disable)
                // сессии на сервере не создаём: каждый запрос сам несёт логин и пароль
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        return http.build();
    }

    // Пароли храним только в виде хеша: {bcrypt}$2a$10$...
    // Префикс {bcrypt} — имя алгоритма: если когда-нибудь сменим алгоритм,
    // старые хеши продолжат проверяться, а новые будут создаваться новым.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
