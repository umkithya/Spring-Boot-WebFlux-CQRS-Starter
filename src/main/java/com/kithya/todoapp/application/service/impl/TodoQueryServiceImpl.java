package com.kithya.todoapp.application.service.impl;

import com.kithya.todoapp.application.dto.TodoQuery;
import com.kithya.todoapp.application.dto.TodoResponse;
import com.kithya.todoapp.application.mapper.TodoMapper;
import com.kithya.todoapp.application.service.TodoQueryService;
import com.kithya.todoapp.domain.model.Todo;
import com.kithya.todoapp.domain.repository.TodoRepository;
import com.kithya.todoapp.domain.service.FileStorageService;
import com.kithya.todoapp.infrastructure.persistence.PagedResult;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Comparator;

@Service
@RequiredArgsConstructor
public class TodoQueryServiceImpl implements TodoQueryService {
    private final TodoRepository todoRepository;
    private final FileStorageService fileStorageService;
    private final TodoMapper todoMapper;

    @Override
    public Mono<TodoResponse> getTodoById(Long id) {
        return todoRepository.findById(id)
                .map(this::mapToResponse);
    }

    @Override
    public Mono<PagedResult<TodoResponse>> getTodos(PageRequest pageRequest) {
        return todoRepository.count()
                .flatMap(totalCount -> todoRepository.findAll()
                        .sort(createComparator(pageRequest.getSort()))
                        .skip((long) pageRequest.getPageNumber() * pageRequest.getPageSize())
                        .take(pageRequest.getPageSize())
                        .map(this::mapToResponse)
                        .collectList()
                        .map(todos -> new PagedResult<>(
                                todos,
                                totalCount,
                                pageRequest.getPageNumber() + 1,
                                pageRequest.getPageSize()
                        )));
    }

    @Override
    public Mono<PagedResult<TodoResponse>> getTodos(TodoQuery query) {
        PageRequest pageRequest = PageRequest.of(
                Math.max(0, query.getPage() - 1),
                query.getSize(),
                query.getDirection().equalsIgnoreCase("asc")
                    ? Sort.by(query.getSortBy()).ascending()
                    : Sort.by(query.getSortBy()).descending()
        );
        return getTodos(pageRequest);
    }

    private Comparator<Todo> createComparator(Sort sort) {
        if (!sort.isSorted()) {
            return Comparator.comparing(Todo::getId);
        }

        Sort.Order order = sort.iterator().next();
        String property = order.getProperty();
        boolean ascending = order.isAscending();

        Comparator<Todo> comparator = getComparatorForProperty(property);
        return ascending ? comparator : comparator.reversed();
    }

    private Comparator<Todo> getComparatorForProperty(String property) {
        return switch (property) {
            case "id" -> Comparator.comparing(Todo::getId);
            case "title" -> Comparator.comparing(Todo::getTitle);
            case "description" -> Comparator.comparing(
                    todo -> todo.getDescription() != null ? todo.getDescription() : "",
                    String::compareTo
            );
            case "completed" -> Comparator.comparing(Todo::isCompleted);
            default -> Comparator.comparing(Todo::getId);
        };
    }

    private TodoResponse mapToResponse(Todo todo) {
        TodoResponse response = todoMapper.toResponse(todo);
        if (todo.hasImage()) {
            response.setImageUrl(fileStorageService.getFileUrl(todo.getImagePath()));
        }
        return response;
    }
}
