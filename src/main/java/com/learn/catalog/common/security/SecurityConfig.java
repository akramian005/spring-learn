package com.learn.catalog.common.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // читать каталог может кто угодно
                        .requestMatchers(HttpMethod.GET, "/api/v1/**").permitAll()
                        // всё остальное (POST, PUT, DELETE) — только после входа
                        .anyRequest().authenticated()
                )
                .httpBasic(withDefaults())
                // REST API без cookie: логин и пароль приходят в каждом запросе заголовком,
                // браузер сам их не подставляет -> защита от CSRF не нужна (подробно в 14.3)
                .csrf(AbstractHttpConfigurer::disable)
                // сессии на сервере не создаём: каждый запрос сам несёт логин и пароль
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        return http.build();
    }
}
