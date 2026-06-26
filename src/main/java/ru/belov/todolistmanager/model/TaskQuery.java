package ru.belov.todolistmanager.model;

import jakarta.annotation.Nullable;
import lombok.Builder;

import java.util.UUID;

@Builder
public record TaskQuery(@Nullable UUID cursor,
                        @Nullable Boolean completed,
                        int limit) {
}
