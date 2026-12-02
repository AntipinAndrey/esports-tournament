package com.example.demo.config;

import com.example.demo.model.AppUser;
import com.example.demo.model.UserRole;
import com.example.demo.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

/**
 * Создает локальные учетные записи только если пароли переданы через окружение.
 * Пароли не хранятся в исходниках, README или Git.
 */
@Component
@Profile("!test")
@RequiredArgsConstructor
public class SecurityUserDataLoader {
    private static final Logger LOGGER = LoggerFactory.getLogger(
            SecurityUserDataLoader.class
    );

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    @PostConstruct
    public void loadUsers() {
        createUser(
                "security.admin.username",
                "security.admin.password",
                "admin",
                UserRole.ADMIN
        );
        createUser(
                "security.organizer.username",
                "security.organizer.password",
                "organizer",
                UserRole.ORGANIZER
        );
        createUser(
                "security.player.username",
                "security.player.password",
                "player",
                UserRole.PLAYER
        );
    }

    private void createUser(
            String usernameProperty,
            String passwordProperty,
            String defaultUsername,
            UserRole role
    ) {
        String username = environment.getProperty(
                usernameProperty,
                defaultUsername
        );
        String password = environment.getProperty(passwordProperty, "");

        if (password.isBlank()) {
            LOGGER.warn(
                    "User '{}' with role {} was not created: set {} locally",
                    username,
                    role,
                    passwordProperty
            );
            return;
        }

        AppUser user = appUserRepository.findById(username)
                .orElseGet(AppUser::new);
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);
        appUserRepository.save(user);
        LOGGER.info("Security user '{}' with role {} is ready", username, role);
    }
}
