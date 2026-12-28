package com.learn.catalog.user;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// Только для профиля dev: при старте создаём тестовых пользователей, если их ещё нет.
// В prod этого класса как будто нет — пользователей там заводят по-настоящему.
@Component
@Profile("dev")
public class DevUsersInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DevUsersInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        createIfMissing("admin", "admin", Role.ADMIN);
        createIfMissing("user", "user", Role.USER);
    }

    private void createIfMissing(String username, String password, Role role) {
        if (!userRepository.existsByUsername(username)) {
            userRepository.save(new User(username, passwordEncoder.encode(password), role));
        }
    }
}
