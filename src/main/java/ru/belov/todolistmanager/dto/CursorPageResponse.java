package ru.belov.todolistmanager.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Builder
@Getter
@Setter
public class CursorPageResponse<T> {
    private List<T> items;
    private UUID nextCursor;
    private boolean hasNext;
}
