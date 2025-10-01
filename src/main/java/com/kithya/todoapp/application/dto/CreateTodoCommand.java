package com.kithya.todoapp.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.http.codec.multipart.FilePart;

@Data
public class CreateTodoCommand {
    @NotBlank
    @Size(max = 100)
    private String title;
    @Size(max = 500)
    private String description;
    private boolean completed;
    private FilePart imageFile; // Properly typed for file uploads
}
