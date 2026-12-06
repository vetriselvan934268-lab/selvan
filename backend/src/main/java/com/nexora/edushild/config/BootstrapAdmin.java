package com.nexora.edushild.config;

import com.nexora.edushild.model.Role;
import com.nexora.edushild.model.User;
import com.nexora.edushild.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

import java.util.Locale;

@Configuration
public class BootstrapAdmin {
    @Bean
    ApplicationRunner bootstrapAdminRunner(
            UserRepository users,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap-admin.email}") String email,
            @Value("${app.bootstrap-admin.password}") String password,
            @Value("${app.bootstrap-admin.name}") String name) {
        return args -> {
            boolean hasEmail = StringUtils.hasText(email);
            boolean hasPassword = StringUtils.hasText(password);
            if (hasEmail != hasPassword) {
                throw new IllegalStateException("Set both BOOTSTRAP_ADMIN_EMAIL and BOOTSTRAP_ADMIN_PASSWORD.");
            }
            if (!hasEmail) {
                return;
            }
            String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
            if (password.length() < 12) {
                throw new IllegalStateException("BOOTSTRAP_ADMIN_PASSWORD must be at least 12 characters.");
            }
            if (users.existsByEmail(normalizedEmail)) {
                return;
            }
            users.save(new User(normalizedEmail, name, passwordEncoder.encode(password), Role.ADMIN));
        };
    }
}
