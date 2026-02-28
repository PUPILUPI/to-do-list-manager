package ru.belov.todolistmanager.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class LoggingAspect {
    @Around("execution(* ru.belov.todolistmanager.service..*(..))")
    public Object logServiceMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();

        log.info("Поймали через аспект вызов метода {}", methodName);

        Object result = joinPoint.proceed();

        if (result != null) {
            log.info("Закончили вызов метода {} внутри аспекта | result={}", methodName, result);
        } else {
            log.info("Метод {} внутри аспекта вернул пустой результат", methodName);
        }

        return result;
    }
}
