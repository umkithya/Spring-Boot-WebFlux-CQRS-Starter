package com.kithya.todoapp.domain.repository;

import com.kithya.todoapp.domain.model.Todo;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TodoRepository {
    Mono<Todo> save(Todo todo);
    Mono<Todo> findById(Long id);
    Flux<Todo> findAll();
    Mono<Void> deleteById(Long id);
    Mono<Long> count();
    Mono<Boolean> existsById(Long id);
}
