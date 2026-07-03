package com.health_prediction_backend.repository;

import com.health_prediction_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // Custom query helper method to look up users during future logins
    Optional<User> findByEmail(String email);
}
