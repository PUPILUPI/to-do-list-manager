package ru.belov.todolistmanager.bean;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;
import ru.belov.todolistmanager.repository.TaskRepository;
import ru.belov.todolistmanager.service.TaskService;

@Slf4j
@Component
public class TaskLifecycleProcessor implements BeanPostProcessor {

    @Override
    public Object postProcessBeforeInitialization(@NonNull Object bean, @NonNull String beanName) throws BeansException {
        if (bean instanceof TaskService || bean instanceof TaskRepository) {
            log.warn("Поймали bean {} до выполнения метода @PostConstuct", beanName);
        }
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(@NonNull Object bean, @NonNull String beanName) throws BeansException {
        if (bean instanceof TaskService || bean instanceof TaskRepository) {
            log.warn("Поймали bean {} после выполнения метода @PostConstuct", beanName);
        }
        return bean;
    }
}
