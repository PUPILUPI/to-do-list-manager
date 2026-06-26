package ru.belov.todolistmanager.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

@RequiredArgsConstructor
@Getter
public enum UnstableMode {

    TIMEOUT("timeout"),
    INTERNAL_SERVER_ERROR("500"),
    RATE_LIMITER("429"),
    HTML("html")
    ;

    private final String code;

    public static Optional<UnstableMode> valueOfCode(String code) {
        for (var value : values()) {
            if (value.code.equals(code)) {
                return Optional.of(value);
            }
        }
        return Optional.empty();
    }
}
