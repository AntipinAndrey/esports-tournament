package com.example.demo.service;

import com.example.demo.model.AppUser;
import com.example.demo.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/** Загружает учетную запись и роль пользователя для Spring Security. */
@Service
@RequiredArgsConstructor
public class SecurityUserDetailsService implements UserDetailsService {
    private static final Logger LOGGER = LoggerFactory.getLogger(
            SecurityUserDetailsService.class
    );

    private final AppUserRepository appUserRepository;

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {
        AppUser appUser = appUserRepository.findById(username)
                .orElseThrow(() -> {
                    LOGGER.warn("Authentication failed: user '{}' was not found", username);
                    return new UsernameNotFoundException(
                            "User not found: " + username
                    );
                });

        String authority = "ROLE_" + appUser.getRole().name();
        LOGGER.info(
                "User '{}' loaded with role {}",
                appUser.getUsername(),
                appUser.getRole()
        );
        return new org.springframework.security.core.userdetails.User(
                appUser.getUsername(),
                appUser.getPasswordHash(),
                List.of(new SimpleGrantedAuthority(authority))
        );
    }
}
