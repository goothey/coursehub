package com.coursehub.config;

import com.coursehub.model.AppUser;
import com.coursehub.model.Role;
import com.coursehub.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Creates one test account per role on startup so every role can be tested right away.
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createIfMissing("admin", "admin@coursehub.local", "admin123", Role.ADMIN);
        createIfMissing("instructor", "instructor@coursehub.local", "instructor123", Role.INSTRUCTOR);
        createIfMissing("student", "student@coursehub.local", "student123", Role.STUDENT);
    }

    private void createIfMissing(String username, String email, String rawPassword, Role role) {
        if (!userRepository.existsByUsername(username)) {
            userRepository.save(new AppUser(username, email, passwordEncoder.encode(rawPassword), role));
        }
    }
}
