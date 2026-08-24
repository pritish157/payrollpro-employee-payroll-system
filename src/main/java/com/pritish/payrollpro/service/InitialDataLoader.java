package com.pritish.payrollpro.service;

import com.pritish.payrollpro.entity.Role;
import com.pritish.payrollpro.entity.User;
import com.pritish.payrollpro.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class InitialDataLoader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(InitialDataLoader.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public InitialDataLoader(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            logger.info("No existing users found. Seeding initial Admin and HR accounts...");

            User admin = new User(
                    "System Administrator",
                    "admin@payrollpro.com",
                    passwordEncoder.encode("Admin@123"),
                    Role.ADMIN
            );
            userRepository.save(admin);

            User hr = new User(
                    "HR Manager",
                    "hr@payrollpro.com",
                    passwordEncoder.encode("Hr@123"),
                    Role.HR
            );
            userRepository.save(hr);

            logger.info("Default users seeded: admin@payrollpro.com (ADMIN), hr@payrollpro.com (HR)");
        }
    }
}
