package com.kithya.todoapp.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class TodoResponse {
    private Long id;
    private String title;
    private String description;
    private boolean completed;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Auto-generated image URL (read-only)")
    private String imageUrl;
}
