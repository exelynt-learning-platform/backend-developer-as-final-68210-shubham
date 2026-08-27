package com.booking_api.config;

import com.booking_api.entity.Role;
import com.booking_api.entity.User;
import com.booking_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
        }

        if (!userRepository.existsByUsername("Shubham")) {
            User user = User.builder()
                    .username("Shubham")
                    .password(passwordEncoder.encode("Shubham123"))
                    .role(Role.USER)
                    .build();
            userRepository.save(user);
        }
    }
}
