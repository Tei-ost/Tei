package com.example.sns.repository;

import com.example.sns.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsernameOrEmailAndIsDeletedFalse(String username, String email);
    Optional<User> findByUsername(String username);
}
