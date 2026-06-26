package ru.belov.todolistmanager.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.belov.todolistmanager.exception.UserNotFoundException;
import ru.belov.todolistmanager.model.AppUser;
import ru.belov.todolistmanager.model.Authority;
import ru.belov.todolistmanager.model.Role;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static java.util.Collections.emptyList;

@Service
public class InMemoryUserService {

    private final Map<String, AppUser> users = new ConcurrentHashMap<>();

    public InMemoryUserService(PasswordEncoder passwordEncoder) {
        var hash1 = passwordEncoder.encode("just-user-password");
        users.put(
                "just-user",
                new AppUser("just-user", hash1, Role.USER, emptyList()));
        var hash2 = passwordEncoder.encode("privileged-user-password");
        users.put(
                "privileged-user",
                new AppUser("privileged-user", hash2, Role.USER, List.of(Authority.READ_PRIVILEGE)));
    }

    public AppUser findByLogin(String login) {
        var user = users.get(login);
        if (user == null) {
            throw new UserNotFoundException("User not found " + login);
        }
        return user;
    }
}
