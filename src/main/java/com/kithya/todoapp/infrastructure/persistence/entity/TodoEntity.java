package com.kithya.todoapp.infrastructure.persistence.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Data
@Table("todos")
public class TodoEntity {
    @Id
    private Long id;
    private String title;
    private String description;
    private boolean completed;
    private String imagePath;
}
