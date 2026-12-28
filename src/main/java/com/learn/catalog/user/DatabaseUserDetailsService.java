package com.learn.catalog.user;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// Spring Security спрашивает у этого бина: «есть ли пользователь с таким логином?»
// Пароль сравнивает уже сама Spring Security.
@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public DatabaseUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User '%s' not found".formatted(username)));
        // Наш User — сущность JPA, а Spring Security нужен свой объект UserDetails.
        // Имена классов совпадают, поэтому здесь полное имя.
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                // roles("ADMIN") сам добавит префикс -> право "ROLE_ADMIN", его и проверяет hasRole("ADMIN")
                .roles(user.getRole().name())
                .build();
    }
}
