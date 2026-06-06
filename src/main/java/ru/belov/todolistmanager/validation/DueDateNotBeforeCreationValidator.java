package ru.belov.todolistmanager.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.extern.slf4j.Slf4j;
import ru.belov.todolistmanager.model.Task;

import java.time.LocalDate;

@Slf4j
public class DueDateNotBeforeCreationValidator implements ConstraintValidator<DueDateNotBeforeCreation, Task> {
    @Override
    public boolean isValid(Task task, ConstraintValidatorContext constraintValidatorContext) {

        if (task.getDueDate() == null || task.getCreatedAt() == null) return true;

        LocalDate createdAt = task.getCreatedAt().toLocalDate();
        LocalDate dueDate = task.getDueDate();

        log.info("Валидация полей createdAt={}, dueDate={}", createdAt, dueDate);
        if (dueDate.isBefore(createdAt)) {
            constraintValidatorContext.disableDefaultConstraintViolation();
            constraintValidatorContext.buildConstraintViolationWithTemplate(
                    String.format("Поле dueDate должно быть минимум на 1 день больше чем createdAt | dueDate=%s, createdAt=%s ",
                            dueDate,
                            createdAt)
            ).addConstraintViolation();

            return false;
        }

        return true;
    }
}
