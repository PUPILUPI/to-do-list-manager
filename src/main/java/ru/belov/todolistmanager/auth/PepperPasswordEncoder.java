package ru.belov.todolistmanager.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;

@RequiredArgsConstructor
public class PepperPasswordEncoder implements PasswordEncoder {

    private final PasswordEncoder delegate;
    private final String pepper;

    @Override
    public String encode(CharSequence rawPassword) {
        return delegate.encode(rawPasswordWithPepper(rawPassword));
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        return delegate.matches(rawPasswordWithPepper(rawPassword), encodedPassword);
    }

    private String rawPasswordWithPepper(CharSequence rawPassword) {
        return rawPassword + pepper;
    }
}

