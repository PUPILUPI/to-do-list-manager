package ru.belov.todolistmanager.bean;


import com.github.f4b6a3.uuid.UuidCreator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import java.time.Instant;

@Slf4j
@Component
@RequestScope
public class RequestScopedBean extends AbstractBean{

    public RequestScopedBean() {
        super(UuidCreator.getTimeOrderedEpoch(), Instant.now());
        log.info("Логи конструктора - произошла инициализация нового request-бина: request ID: {}, start time: {}", super.getId(), super.getStartTime());
    }

}
