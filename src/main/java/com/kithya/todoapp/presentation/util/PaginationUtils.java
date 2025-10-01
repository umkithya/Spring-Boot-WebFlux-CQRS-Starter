package com.kithya.todoapp.presentation.util;

import com.kithya.todoapp.infrastructure.persistence.PagedResult;
import com.kithya.todoapp.presentation.response.ApiResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.function.Function;

public class PaginationUtils {

    public static <T> Mono<ApiResponse<List<T>>> handlePagination(
            int page,
            int size,
            String sortBy,
            String direction,
            Function<PageRequest, Mono<PagedResult<T>>> serviceCall) {

        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        // Convert 1-based page to 0-based for PageRequest
        PageRequest pageRequest = PageRequest.of(Math.max(0, page - 1), size, sort);

        return serviceCall.apply(pageRequest)
                .map(pagedResult -> {
                    ApiResponse.PaginationMetadata pagination = new ApiResponse.PaginationMetadata(
                            pagedResult.getPage(),
                            pagedResult.getSize(),
                            pagedResult.getTotalElements(),
                            pagedResult.getTotalPages(),
                            pagedResult.hasNext(),
                            pagedResult.hasPrevious()
                    );
                    return ApiResponse.ok(pagedResult.getContent(), pagination);
                });
    }
}
