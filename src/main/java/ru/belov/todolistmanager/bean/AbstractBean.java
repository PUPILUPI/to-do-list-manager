package ru.belov.todolistmanager.bean;

import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Абстрактный класс для того чтобы не дублировать
 * код тестирования скоупа бинов в {@link ru.belov.todolistmanager.controller.TestBeanController}
 */
@Getter
public abstract class AbstractBean {
    private final UUID requestId;
    private final Instant startTime;

    protected AbstractBean(UUID requestId, Instant startTime) {
        this.requestId = requestId;
        this.startTime = startTime;
    }
}
