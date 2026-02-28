package ru.belov.todolistmanager.bean;

import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
public abstract class AbstractBean {
    private final UUID requestId;
    private final Instant startTime;

    protected AbstractBean(UUID requestId, Instant startTime) {
        this.requestId = requestId;
        this.startTime = startTime;
    }
}
