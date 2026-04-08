package com.bouali.todo.controllers;

import com.bouali.todo.controllers.api.UserApi;
import com.bouali.todo.dto.UserDto;
import com.bouali.todo.services.UserService;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
// SECURITY FIX #2: Restrict CORS to specific origins instead of allowing all
// Changed from origins = "*" to specific allowed origins for better security
@CrossOrigin(origins = "${app.allowed-origins:http://localhost:3000}", maxAge = 3600)
public class UserController implements UserApi {

    @Autowired
    private UserService userService;

    @Override
    // VALIDATION FIX #1: Add @Valid annotation to enable input validation
    public ResponseEntity<UserDto> createUser(@Valid UserDto user) {
        return new ResponseEntity<>(userService.save(user), HttpStatus.CREATED);
    }

    @Override
    // VALIDATION FIX #1: Add @Valid annotation to enable input validation
    public ResponseEntity<UserDto> updateUser(Long id, @Valid UserDto user) {
        return new ResponseEntity<>(userService.save(user), HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<List<UserDto>> getAllUsers() {
        return new ResponseEntity<>(userService.findAll(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<UserDto> getUser(Long id) {
        return new ResponseEntity<>(userService.findById(id), HttpStatus.OK);
    }

    @Override
    public ResponseEntity deleteUser(Long id) {
        userService.delete(id);
        return new ResponseEntity(HttpStatus.OK);
    }
}
