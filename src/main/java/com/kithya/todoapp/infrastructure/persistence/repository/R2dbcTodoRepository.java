package com.kithya.todoapp.infrastructure.persistence.repository;

import com.kithya.todoapp.infrastructure.persistence.entity.TodoEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface R2dbcTodoRepository extends ReactiveCrudRepository<TodoEntity, Long> {
}
