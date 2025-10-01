package com.kithya.todoapp.application.service;

import com.kithya.todoapp.application.dto.TodoResponse;
import com.kithya.todoapp.application.dto.TodoQuery;
import com.kithya.todoapp.infrastructure.persistence.PagedResult;
import org.springframework.data.domain.PageRequest;
import reactor.core.publisher.Mono;

public interface TodoQueryService {
    Mono<TodoResponse> getTodoById(Long id);
    Mono<PagedResult<TodoResponse>> getTodos(PageRequest pageRequest);
    Mono<PagedResult<TodoResponse>> getTodos(TodoQuery query);
}
