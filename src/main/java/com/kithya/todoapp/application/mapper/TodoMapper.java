package com.kithya.todoapp.application.mapper;

import com.kithya.todoapp.application.dto.CreateTodoCommand;
import com.kithya.todoapp.application.dto.UpdateTodoCommand;
import com.kithya.todoapp.application.dto.TodoResponse;
import com.kithya.todoapp.domain.model.Todo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TodoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "imagePath", ignore = true)
    Todo toEntity(CreateTodoCommand command);

    @Mapping(target = "imageUrl", ignore = true)
    TodoResponse toResponse(Todo entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "imagePath", ignore = true)
    void updateEntityFromCommand(UpdateTodoCommand command, @MappingTarget Todo entity);
}
