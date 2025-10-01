package com.kithya.todoapp.infrastructure.persistence.mapper;

import com.kithya.todoapp.domain.model.Todo;
import com.kithya.todoapp.infrastructure.persistence.entity.TodoEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TodoEntityMapper {
    TodoEntity toEntity(Todo domain);
    Todo toDomain(TodoEntity entity);
}
