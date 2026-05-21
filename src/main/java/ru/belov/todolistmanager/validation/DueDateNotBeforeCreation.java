package ru.belov.todolistmanager.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = DueDateNotBeforeCreationValidator.class)
@Target({ ElementType.TYPE }) // обычно для проверки объекта целиком
@Retention(RetentionPolicy.RUNTIME)
public @interface DueDateNotBeforeCreation {
    String message() default "Поле dueDate должно быть минимум на 1 день больше чем createdAt";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
