package ru.belov.todolistmanager.dto;

import lombok.*;

import java.util.UUID;

@Getter
@Builder
@EqualsAndHashCode
public class ResponseTaskDto {
    private UUID id;
    private String title;
    private String description;
    private boolean completed;
}
