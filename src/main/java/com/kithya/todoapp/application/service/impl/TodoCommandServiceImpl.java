package com.kithya.todoapp.application.service.impl;

import com.kithya.todoapp.application.dto.CreateTodoCommand;
import com.kithya.todoapp.application.dto.UpdateTodoCommand;
import com.kithya.todoapp.application.dto.TodoResponse;
import com.kithya.todoapp.application.mapper.TodoMapper;
import com.kithya.todoapp.application.service.TodoCommandService;
import com.kithya.todoapp.domain.model.Todo;
import com.kithya.todoapp.domain.repository.TodoRepository;
import com.kithya.todoapp.domain.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class TodoCommandServiceImpl implements TodoCommandService {
    private final TodoRepository todoRepository;
    private final FileStorageService fileStorageService;
    private final TodoMapper todoMapper;

    @Override
    public Mono<TodoResponse> createTodo(CreateTodoCommand command) {
        Todo todo = todoMapper.toEntity(command);

        return handleImageUpload(command.getImageFile(), todo)
                .defaultIfEmpty(todo)
                .flatMap(todoRepository::save)
                .map(this::mapToResponse);
    }

    @Override
    public Mono<TodoResponse> updateTodo(Long id, UpdateTodoCommand command) {
        return todoRepository.findById(id)
                .flatMap(existingTodo -> {
                    todoMapper.updateEntityFromCommand(command, existingTodo);

                    return handleImageUpload(command.getImageFile(), existingTodo)
                            .defaultIfEmpty(existingTodo)
                            .flatMap(todoRepository::save);
                })
                .map(this::mapToResponse);
    }

    @Override
    public Mono<Void> deleteTodo(Long id) {
        return todoRepository.findById(id)
                .flatMap(todo -> {
                    Mono<Void> deleteImageMono = Mono.empty();
                    if (todo.hasImage()) {
                        deleteImageMono = fileStorageService.deleteFile(todo.getImagePath())
                                .doOnNext(deleted -> {
                                    if (deleted) {
                                        log.info("Image deleted for todo {}: {}", id, todo.getImagePath());
                                    } else {
                                        log.warn("Failed to delete image for todo {}: {}", id, todo.getImagePath());
                                    }
                                })
                                .then();
                    }

                    return deleteImageMono.then(todoRepository.deleteById(id));
                });
    }

    private Mono<Todo> handleImageUpload(FilePart imageFile, Todo todo) {
        if (imageFile == null) {
            return Mono.just(todo);
        }

        return fileStorageService.storeFile(imageFile, "todos")
                .flatMap(newImagePath -> {
                    Mono<Void> deleteOldImageMono = Mono.empty();
                    if (todo.hasImage()) {
                        deleteOldImageMono = fileStorageService.deleteFile(todo.getImagePath())
                                .doOnNext(deleted -> {
                                    if (deleted) {
                                        log.info("Old image deleted: {}", todo.getImagePath());
                                    }
                                })
                                .then();
                    }

                    return deleteOldImageMono.thenReturn(todo)
                            .doOnNext(t -> {
                                t.updateImagePath(newImagePath);
                                log.info("New image uploaded for todo {}: {}", t.getId(), newImagePath);
                            });
                })
                .onErrorResume(ex -> {
                    log.error("Error uploading image for todo {}: {}", todo.getId(), ex.getMessage());
                    return Mono.error(new RuntimeException("Failed to upload image: " + ex.getMessage()));
                });
    }

    private TodoResponse mapToResponse(Todo todo) {
        TodoResponse response = todoMapper.toResponse(todo);
        if (todo.hasImage()) {
            response.setImageUrl(fileStorageService.getFileUrl(todo.getImagePath()));
        }
        return response;
    }
}
