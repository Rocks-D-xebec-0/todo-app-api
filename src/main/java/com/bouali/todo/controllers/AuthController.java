package com.bouali.todo.controllers;

import com.bouali.todo.controllers.api.AuthApi;
import com.bouali.todo.dto.UserDto;
import com.bouali.todo.services.UserService;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;

@RestController
// SECURITY FIX #2: Restrict CORS to specific origins instead of allowing all
@CrossOrigin(origins = "${app.allowed-origins:http://localhost:3000}", maxAge = 3600)
public class AuthController implements AuthApi {

    @Autowired
    private UserService userService;

    @Override
    // VALIDATION FIX #1: Add @Valid annotation to enable input validation
    public ResponseEntity<UserDto> loginUser(@Valid UserDto user) {
        return new ResponseEntity<>(userService.login(user), HttpStatus.OK);
    }
}
