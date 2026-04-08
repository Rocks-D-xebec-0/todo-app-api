package com.bouali.todo.controllers;

import com.bouali.todo.controllers.api.TodoApi;
import com.bouali.todo.dto.TodoDto;
import com.bouali.todo.services.CategoryService;
import com.bouali.todo.services.TodoService;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
// SECURITY FIX #2: Restrict CORS to specific origins instead of allowing all
@CrossOrigin(origins = "${app.allowed-origins:http://localhost:3000}", maxAge = 3600)
public class TodoController implements TodoApi {

    @Autowired
    private TodoService todoService;

    @Autowired
    private CategoryService categoryService;

    @Override
    // VALIDATION FIX #1: Add @Valid annotation to enable input validation
    public ResponseEntity<TodoDto> createTodo(@Valid TodoDto todoDto) {
        return new ResponseEntity<>(todoService.save(todoDto), HttpStatus.CREATED);
    }

    @Override
    // VALIDATION FIX #1: Add @Valid annotation to enable input validation
    // NOTE: Parameter name was changed from userDto to todoDto for clarity
    public ResponseEntity<TodoDto> updateTodo(@Valid TodoDto todoDto) {
        return new ResponseEntity<>(todoService.save(todoDto), HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<List<TodoDto>> getAllTodos() {
        return new ResponseEntity<>(todoService.findAll(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<TodoDto> getTodo(Long todoId) {
        return  new ResponseEntity<>(todoService.findById(todoId), HttpStatus.OK);
    }

    @Override
    public ResponseEntity deleteTodo(Long id) {
        return null;
    }
}
