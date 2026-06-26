package ru.belov.todolistmanager.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.belov.todolistmanager.model.AppUser;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private final InMemoryUserService userService;
    private final PasswordEncoder passwordEncoder;

    public boolean checkPassword(String login, String rawPassword) {
        AppUser user = userService.findByLogin(login);
        boolean matches = passwordEncoder.matches(rawPassword, user.getPasswordHash());
        log.info("проверка пароля пользователя | login = {}, matches = {}", login, matches);
        return matches;
    }

    public List<? extends GrantedAuthority> getAuthorities(String login) {
        AppUser user = userService.findByLogin(login);
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole()));
        user.getAuthorities().forEach(it -> authorities.add(new SimpleGrantedAuthority(it.name())));
        log.info(
                "проверка доступов пользователя | login = {}, authorities = {}",
                login,
                authorities.stream().map(GrantedAuthority::getAuthority).toList());
        return authorities;
    }

}
