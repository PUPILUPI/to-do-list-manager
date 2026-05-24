package ru.belov.todolistmanager.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.belov.todolistmanager.controller.api.PreferenceApi;
import ru.belov.todolistmanager.model.ViewPreference;

@RestController
@RequestMapping("/api/preferences")
public class PreferenceController implements PreferenceApi {

    private static final String PREFERENCES_ATTRIBUTE_COOKIE_NAME = "viewPreference";

    @GetMapping("/view")
    public ResponseEntity<String> getViewPreference(
            @CookieValue(value = PREFERENCES_ATTRIBUTE_COOKIE_NAME, defaultValue = "compact") ViewPreference mode) {

        return ResponseEntity.ok(mode.name());
    }

    @PostMapping("/view")
    public ResponseEntity<String> setViewPreference(
            @RequestParam ViewPreference mode,
            HttpServletResponse response) {

        Cookie cookie = new Cookie(PREFERENCES_ATTRIBUTE_COOKIE_NAME, mode.name());
        cookie.setPath("/");
        response.addCookie(cookie);

        return ResponseEntity.ok("Preference обновлены");
    }
}
