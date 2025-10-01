package com.kithya.todoapp.application.service;

import com.kithya.todoapp.application.dto.CreateTodoCommand;
import com.kithya.todoapp.application.dto.UpdateTodoCommand;
import com.kithya.todoapp.application.dto.TodoResponse;
import reactor.core.publisher.Mono;

public interface TodoCommandService {
    Mono<TodoResponse> createTodo(CreateTodoCommand command);
    Mono<TodoResponse> updateTodo(Long id, UpdateTodoCommand command);
    Mono<Void> deleteTodo(Long id);
}
