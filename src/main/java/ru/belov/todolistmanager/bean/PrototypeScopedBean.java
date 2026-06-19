package ru.belov.todolistmanager.bean;

import com.github.f4b6a3.uuid.UuidCreator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class PrototypeScopedBean extends AbstractBean{

    public PrototypeScopedBean() {
        super(UuidCreator.getTimeOrderedEpoch(), Instant.now());
        log.info("Логи конструктора - произошла инициализация нового prototype-бина: request ID: {}, start time: {}", super.getId(), super.getStartTime());
    }
}
