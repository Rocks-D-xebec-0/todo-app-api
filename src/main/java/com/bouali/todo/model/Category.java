package com.bouali.todo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Category implements Serializable {

    @Id
    @GeneratedValue
    private Long id;

    private String name;

    private String description;

    @ManyToOne
    @JoinColumn(name = "userId")
    @JsonIgnore
    private User user;

    // PERFORMANCE FIX #1: Changed from FetchType.EAGER to FetchType.LAZY
    // WHAT WAS WRONG:
    // - EAGER loading forces all todos to be loaded whenever a category is fetched
    // - This causes the N+1 query problem: 1 query for categories + N queries for todos
    // - It's inflexible: loads data even when not needed
    //
    // WHAT WAS CHANGED:
    // - Changed to FetchType.LAZY (default for @OneToMany)
    // - Now todos are only loaded when explicitly accessed in code
    // - Service layer can use queries with JOIN FETCH when needed
    //
    // WHY THIS IS BETTER:
    // - Reduces unnecessary database queries in most cases
    // - Allows service layer to optimize loading strategy per use case
    // - Improves performance when todos aren't needed
    // - Can use @Query with JOIN FETCH for cases that need eager loading
    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private List<Todo> todoList;
}
