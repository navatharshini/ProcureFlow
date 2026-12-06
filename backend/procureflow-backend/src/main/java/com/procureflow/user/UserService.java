package com.procureflow.user;

import com.procureflow.common.NotFoundException;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Rules for creating and listing users. Only admins reach this through the API. */
@Service
public class UserService {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User createUser(String fullName, String email, String rawPassword, Role role, Long managerId) {
        if (rawPassword == null || rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
        }
        // Emails are stored in lower case, so "Ann@Test.com" and "ann@test.com" are the same user.
        String normalizedEmail = email.trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalStateException("A user with this email already exists");
        }
        User manager = findManager(role, managerId);
        String hash = passwordEncoder.encode(rawPassword);
        return userRepository.save(new User(fullName, normalizedEmail, hash, role, manager));
    }

    @Transactional(readOnly = true)
    public List<User> listUsers() {
        return userRepository.findAll();
    }

    /** Employees must report to a real manager. Other roles have no manager. */
    private User findManager(Role role, Long managerId) {
        if (role != Role.EMPLOYEE) {
            return null;
        }
        if (managerId == null) {
            throw new IllegalArgumentException("An employee must have a manager");
        }
        User manager = userRepository.findById(managerId)
                .orElseThrow(() -> new NotFoundException("Manager " + managerId + " not found"));
        if (manager.getRole() != Role.MANAGER) {
            throw new IllegalArgumentException("The selected user is not a manager");
        }
        return manager;
    }
}