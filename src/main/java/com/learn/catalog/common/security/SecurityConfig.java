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

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   RestAuthenticationEntryPoint authenticationEntryPoint,
                                                   RestAccessDeniedHandler accessDeniedHandler) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // читать каталог может кто угодно
                        .requestMatchers(HttpMethod.GET, "/api/v1/**").permitAll()
                        // менять каталог (POST, PUT, DELETE) — только администратор
                        .anyRequest().hasRole("ADMIN")
                )
                .httpBasic(withDefaults())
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
