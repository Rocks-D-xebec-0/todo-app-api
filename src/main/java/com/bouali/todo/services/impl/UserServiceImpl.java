package com.bouali.todo.services.impl;

import com.bouali.todo.dto.UserDto;
import com.bouali.todo.exception.EntityNotFoundException;
import com.bouali.todo.exception.ErrorCodes;
import com.bouali.todo.exception.InvalidEntityException;
import com.bouali.todo.repositories.UserRepository;
import com.bouali.todo.services.UserService;
import com.bouali.todo.validators.UserValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
// TRANSACTION FIX #1: Add @Transactional at class level for better consistency
@Transactional(readOnly = false)
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    // SECURITY FIX #1: Inject BCryptPasswordEncoder for password hashing
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDto save(UserDto user) {
        List<String> errors = UserValidator.validateUser(user);
        if (!errors.isEmpty()) {
            log.error("User is not valid {}", user);
            throw new InvalidEntityException("User is not valid", ErrorCodes.USER_NOT_VALID, errors);
        }
        
        // SECURITY FIX #1: Hash password before storing in database
        // Hash the password using BCrypt only when saving a new user or changing password
        // This ensures passwords are never stored in plaintext
        var userEntity = UserDto.toEntity(user);
        if (userEntity.getPassword() != null && !userEntity.getPassword().isEmpty()) {
            // Only encode if password is not already encoded (check if it starts with $2a or $2b)
            if (!userEntity.getPassword().matches("^\\$2[aby]\\$.*")) {
                userEntity.setPassword(passwordEncoder.encode(userEntity.getPassword()));
            }
        }
        
        return UserDto.fromEntity(userRepository.save(userEntity));
    }

    @Override
    // TRANSACTION FIX #1: Read-only transaction for better performance
    @Transactional(readOnly = true)
    public List<UserDto> findAll() {
        return userRepository.findAll().stream()
                .map(UserDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    // TRANSACTION FIX #1: Read-only transaction for better performance
    @Transactional(readOnly = true)
    public UserDto findById(Long id) {
        if (id == null) {
            log.error("User id is null");
            return null;
        }
        return userRepository.findById(id).map(UserDto::fromEntity)
                .orElseThrow(() -> new EntityNotFoundException("No user found with ID = " + id, ErrorCodes.USER_NOT_FOUND));
    }

    @Override
    public void delete(Long id) {
        if (id == null) {
            log.error("User id is null");
            throw new EntityNotFoundException("No user found with ID = " + id, ErrorCodes.USER_NOT_FOUND);
        }
        userRepository.deleteById(id);
    }

    @Override
    // TRANSACTION FIX #1: Read-only transaction for login operation (doesn't modify data)
    @Transactional(readOnly = true)
    public UserDto login(UserDto user) {
        List<String> errors = UserValidator.validateUserCredentials(user.getEmail(), user.getPassword());
        if (!errors.isEmpty()) {
            throw new InvalidEntityException("User is not valid", ErrorCodes.USER_NOT_VALID, errors);
        }
        
        // SECURITY FIX #1: Use BCrypt password comparison for authentication
        // Instead of storing plaintext password in database, we now:
        // 1. Retrieve user by email only
        // 2. Compare provided password with stored hash using BCrypt
        // This is more secure and follows authentication best practices
        var userEntity = userRepository.findByEmail(user.getEmail())
                .orElseThrow(() -> new EntityNotFoundException(
                        "No user found with Email = " + user.getEmail(), 
                        ErrorCodes.USER_NOT_FOUND));
        
        // Use passwordEncoder.matches() to securely compare plaintext input with bcrypt hash
        if (!passwordEncoder.matches(user.getPassword(), userEntity.getPassword())) {
            throw new EntityNotFoundException(
                    "No user found with Email = " + user.getEmail() + " and Password = <HIDDEN_PASSWORD>", 
                    ErrorCodes.USER_NOT_FOUND);
        }
        
        return UserDto.fromEntity(userEntity);
    }
}
