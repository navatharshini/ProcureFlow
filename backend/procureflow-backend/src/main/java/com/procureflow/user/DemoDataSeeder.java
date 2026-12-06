package com.procureflow.user;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Development only. Creates demo accounts on first start. Turn off with app.seed-demo-users=false. */
@Component
@ConditionalOnProperty(name = "app.seed-demo-users", havingValue = "true")
public class DemoDataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String demoPassword;

    public DemoDataSeeder(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          @Value("${app.demo-password}") String demoPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.demoPassword = demoPassword;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // already seeded
        }
        String hash = passwordEncoder.encode(demoPassword);
        User manager = userRepository.save(
                new User("Demo Manager", "manager@procureflow.local", hash, Role.MANAGER, null));
        userRepository.save(
                new User("Demo Employee", "employee@procureflow.local", hash, Role.EMPLOYEE, manager));
        userRepository.save(
                new User("Demo Admin", "admin@procureflow.local", hash, Role.ADMIN, null));
    }
}