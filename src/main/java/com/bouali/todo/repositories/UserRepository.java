package com.bouali.todo.repositories;

import com.bouali.todo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // SECURITY FIX #1: Add findByEmail method for BCrypt password authentication
    // This is now used instead of findUserByEmailAndPassword since passwords are hashed
    Optional<User> findByEmail(String email);

    // NOTE: Keeping this method for backward compatibility, but it's no longer used
    // since passwords are now hashed with BCrypt. Password comparison is done in service layer.
    // TODO: Consider removing in a future version after confirming no external code depends on it
    Optional<User> findUserByEmailAndPassword(String email, String password);
}

