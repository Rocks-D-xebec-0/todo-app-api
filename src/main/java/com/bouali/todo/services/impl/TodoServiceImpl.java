package com.bouali.todo.services.impl;

import com.bouali.todo.dto.CategoryDto;
import com.bouali.todo.dto.TodoDto;
import com.bouali.todo.dto.UserDto;
import com.bouali.todo.exception.EntityNotFoundException;
import com.bouali.todo.exception.ErrorCodes;
import com.bouali.todo.exception.InvalidEntityException;
import com.bouali.todo.model.Category;
import com.bouali.todo.model.Todo;
import com.bouali.todo.repositories.CategoryRepository;
import com.bouali.todo.repositories.TodoRepository;
import com.bouali.todo.services.TodoService;
import com.bouali.todo.validators.TodoValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
// TRANSACTION FIX #1: Add @Transactional at class level for better consistency
// All methods will have transactional support by default
@Transactional(readOnly = false)
public class TodoServiceImpl implements TodoService {

    @Autowired
    private TodoRepository todoRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public TodoDto save(TodoDto todoDto) {
    List<String> errors = TodoValidator.validateTodo(todoDto);
        if (!errors.isEmpty()) {
            log.error("Todo is not valid {}", todoDto);
            throw new InvalidEntityException("Todo is not valid", ErrorCodes.TODO_NOT_VALID, errors);
        }
        return TodoDto.fromEntity(todoRepository.save(TodoDto.toEntity(todoDto)));
    }

    @Override
    // TRANSACTION FIX #1: Read-only transaction for better performance
    @Transactional(readOnly = true)
    public List<TodoDto> findAll() {
        return todoRepository.findAll().stream()
                .map(TodoDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    // TRANSACTION FIX #1: Read-only transaction for better performance
    @Transactional(readOnly = true)
    public TodoDto findById(Long id) {
        if (id == null) {
            log.error("Todo id is null");
            return null;
        }
        final Long categoryId = categoryRepository.findCategoryByTodoId(id);
        Category category = new Category();
        category.setId(categoryId);

        final Optional<Todo> todo = todoRepository.findById(id);
        todo.ifPresent(value -> value.setCategory(category));

        // NULL SAFETY FIX #1: Add proper null checking before accessing optional
        final TodoDto todoDto = todo.map(TodoDto::fromEntity)
                .orElseThrow(() -> new EntityNotFoundException("No Todo found with ID = " + id, ErrorCodes.USER_NOT_FOUND));
        
        CategoryDto categoryDto = CategoryDto.fromEntity(category);
        todoDto.setCategory(categoryDto);

        return todoDto;
    }

    @Override
    // TRANSACTION FIX #1: Read-only transaction for better performance
    @Transactional(readOnly = true)
    public List<TodoDto> findByCategory(Long categoryId) {
        return todoRepository.findTodoByCategoryId(categoryId).stream()
                .map(TodoDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Long id) {
        if (id == null) {
            log.error("Todo id is null");
            return;
        }
        todoRepository.deleteById(id);
    }
}
