package com.kithya.todoapp.presentation.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kithya.todoapp.application.dto.CreateTodoCommand;
import com.kithya.todoapp.application.dto.UpdateTodoCommand;
import com.kithya.todoapp.application.dto.TodoResponse;
import com.kithya.todoapp.application.service.TodoCommandService;
import com.kithya.todoapp.application.service.TodoQueryService;
import com.kithya.todoapp.presentation.response.ApiResponse;
import com.kithya.todoapp.presentation.util.PaginationUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
@Tag(name = "Todo", description = "Todo management API")
public class TodoController {
    private final TodoCommandService commandService;
    private final TodoQueryService queryService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Create a new todo with optional image upload")
    public Mono<ApiResponse<TodoResponse>> createTodo(
            @RequestPart("todo") @Parameter(schema = @Schema(implementation = CreateTodoCommand.class)) String todoJson,
            @RequestPart(value = "image", required = false) Mono<FilePart> imagePart) {

        return Mono.fromCallable(() -> {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                CreateTodoCommand command = objectMapper.readValue(todoJson, CreateTodoCommand.class);
                return command;
            } catch (Exception e) {
                throw new RuntimeException("Invalid JSON format for todo data: " + e.getMessage());
            }
        })
        .flatMap(command -> {
            return imagePart
                    .doOnNext(command::setImageFile)
                    .then(Mono.just(command))
                    .switchIfEmpty(Mono.just(command));
        })
        .flatMap(commandService::createTodo)
        .map(ApiResponse::ok)
        .onErrorResume(ex -> Mono.just(ApiResponse.error(ex.getMessage())));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Update an existing todo with optional image upload")
    public Mono<ApiResponse<TodoResponse>> updateTodo(
            @PathVariable Long id,
            @RequestPart("todo") @Parameter(schema = @Schema(implementation = UpdateTodoCommand.class)) String updateTodoJson,
            @RequestPart(value = "image", required = false) Mono<FilePart> imagePart) {

        return Mono.fromCallable(() -> {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                UpdateTodoCommand command = objectMapper.readValue(updateTodoJson, UpdateTodoCommand.class);
                return command;
            } catch (Exception e) {
                throw new RuntimeException("Invalid JSON format for todo data: " + e.getMessage());
            }
        })
        .flatMap(command -> {
            return imagePart
                    .doOnNext(command::setImageFile)
                    .then(Mono.just(command))
                    .switchIfEmpty(Mono.just(command));
        })
        .flatMap(command -> commandService.updateTodo(id, command))
        .map(ApiResponse::ok)
        .onErrorResume(ex -> Mono.just(ApiResponse.error(ex.getMessage())));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a todo")
    public Mono<ApiResponse<Void>> deleteTodo(@PathVariable Long id) {
        return commandService.deleteTodo(id)
                .thenReturn(ApiResponse.<Void>ok(null))
                .onErrorResume(ex -> Mono.just(ApiResponse.<Void>error(ex.getMessage())));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a todo by ID")
    public Mono<ApiResponse<TodoResponse>> getTodoById(@PathVariable Long id) {
        return queryService.getTodoById(id)
                .map(ApiResponse::ok)
                .onErrorResume(ex -> Mono.just(ApiResponse.error(ex.getMessage())));
    }

    @GetMapping
    @Operation(summary = "Get all todos with pagination and sorting")
    public Mono<ApiResponse<List<TodoResponse>>> getTodos(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return PaginationUtils.handlePagination(page, size, sortBy, direction, queryService::getTodos);
    }
}
