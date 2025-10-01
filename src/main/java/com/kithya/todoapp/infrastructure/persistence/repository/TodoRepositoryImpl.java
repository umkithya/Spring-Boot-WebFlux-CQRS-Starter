package com.kithya.todoapp.infrastructure.persistence.repository;

import com.kithya.todoapp.domain.model.Todo;
import com.kithya.todoapp.domain.repository.TodoRepository;
import com.kithya.todoapp.infrastructure.persistence.entity.TodoEntity;
import com.kithya.todoapp.infrastructure.persistence.mapper.TodoEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class TodoRepositoryImpl implements TodoRepository {
    private final R2dbcTodoRepository r2dbcRepository;
    private final TodoEntityMapper entityMapper;

    @Override
    public Mono<Todo> save(Todo todo) {
        TodoEntity entity = entityMapper.toEntity(todo);
        return r2dbcRepository.save(entity)
                .map(entityMapper::toDomain);
    }

    @Override
    public Mono<Todo> findById(Long id) {
        return r2dbcRepository.findById(id)
                .map(entityMapper::toDomain);
    }

    @Override
    public Flux<Todo> findAll() {
        return r2dbcRepository.findAll()
                .map(entityMapper::toDomain);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return r2dbcRepository.deleteById(id);
    }

    @Override
    public Mono<Long> count() {
        return r2dbcRepository.count();
    }

    @Override
    public Mono<Boolean> existsById(Long id) {
        return r2dbcRepository.existsById(id);
    }
}
