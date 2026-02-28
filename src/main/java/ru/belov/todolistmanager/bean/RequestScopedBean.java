package ru.belov.todolistmanager.bean;


import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Component
@RequestScope
public class RequestScopedBean extends AbstractBean{

    public RequestScopedBean() {
        super(UUID.randomUUID(), Instant.now());
        log.info("Логи конструктора - произошла инициализация нового request-бина: request ID: {}, start time: {}", super.getRequestId(), super.getStartTime());
    }

}
