package com.kithya.todoapp.application.dto;

import lombok.Data;

@Data
public class TodoQuery {
    private int page = 1;
    private int size = 10;
    private String sortBy = "id";
    private String direction = "asc";
    private String title;
    private Boolean completed;
}
