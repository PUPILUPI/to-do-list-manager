package ru.belov.todolistmanager.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ru.belov.todolistmanager.auth.JwtService;

@Component
@RequiredArgsConstructor
public class ExternalTasksApiTokenProvider {

    private final static int MILLIS = 1000;

    private final JwtService jwtService;
    @Value("${app.security.jwt.ttl-seconds}")
    private final long ttlSeconds;

    private long expiresAt;
    private String jwtToken;

    public synchronized String getAccessToken() {
        var now = System.currentTimeMillis();
        if (jwtToken == null || now >= expiresAt) {
            jwtToken = jwtService.generateAccessToken("just-user");
            expiresAt = now + ttlSeconds * MILLIS;
        }
        return jwtToken;
    }
}
