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

        long startTime = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();

            double proceedTime = ((double) System.currentTimeMillis() - startTime) / 1_000;
            if (result != null) {
                log.info("Закончили вызов метода {} внутри аспекта | время выполнения - {} секунд | result={}", methodName, proceedTime, result);
            } else {
                log.info("Метод {} внутри аспекта вернул пустой результат | время выполнения - {} секунд", methodName, proceedTime);
            }

            return result;
        } catch (Throwable e) {
            log.error("Неизвестная ошибка при вызове метода {} ", methodName, e);
            throw e;
        }
    }
}
