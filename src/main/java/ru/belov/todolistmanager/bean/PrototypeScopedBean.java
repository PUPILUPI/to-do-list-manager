package ru.belov.todolistmanager.bean;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class PrototypeScopedBean extends AbstractBean{

    public PrototypeScopedBean() {
        super(UUID.randomUUID(), Instant.now());
        log.info("Логи конструктора - произошла инициализация нового prototype-бина: request ID: {}, start time: {}", super.getRequestId(), super.getStartTime());
    }
}
