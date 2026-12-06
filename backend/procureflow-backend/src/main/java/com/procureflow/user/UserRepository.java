package com.procureflow.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Reads and writes rows in the "users" table.
 * Spring writes the implementation for us; we only declare the methods.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /** Used at login to find the user, then compare the password against the hash. */
    Optional<User> findByEmail(String email);

    /** Used at registration to reject a duplicate email before the database does. */
    boolean existsByEmail(String email);
}
