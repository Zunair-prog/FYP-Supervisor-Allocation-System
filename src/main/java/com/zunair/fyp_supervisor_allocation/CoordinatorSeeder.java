package com.zunair.fyp_supervisor_allocation;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.zunair.fyp_supervisor_allocation.entity.User;
import com.zunair.fyp_supervisor_allocation.repository.UserRepository;

@Configuration
public class CoordinatorSeeder {

    @Bean
    CommandLineRunner createCoordinator(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            String email = System.getenv("COORDINATOR_EMAIL");
            String password = System.getenv("COORDINATOR_PASSWORD");

            if (email == null || email.isBlank()) {
                email = "coordinator@fyp.com";
            }

            if (userRepository.findByEmail(email).isEmpty()) {

                if (password == null || password.isBlank()) {
                    throw new IllegalStateException(
                        "Set the COORDINATOR_PASSWORD environment variable."
                    );
                }

                User user = new User();

                user.setFullName("FYP Coordinator");
                user.setEmail(email);
                user.setPasswordHash(passwordEncoder.encode(password));
                user.setRole("COORDINATOR");
                user.setIsActive(true);

                userRepository.save(user);

                System.out.println("Coordinator account created!");
            }
        };
    }
}