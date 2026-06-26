package ru.belov.todolistmanager.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey secretKey;
    @Value("${app.security.jwt.ttl-seconds}")
    private final long ttlSeconds;
    @Value("${app.security.jwt.issuer}")
    private final String issuer;

    public JwtService(@Value("${app.security.jwt.signing-key}") String jwtSigningKey,
                      @Value("${app.security.jwt.ttl-seconds}") long ttlSeconds,
                      @Value("${app.security.jwt.issuer}") String issuer) {
        this.secretKey = Keys.hmacShaKeyFor(jwtSigningKey.getBytes(StandardCharsets.UTF_8));
        this.ttlSeconds = ttlSeconds;
        this.issuer = issuer;
    }

    public String generateAccessToken(String username) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(ttlSeconds);

        return Jwts.builder()
                .issuer(issuer)
                .subject(username)
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    public Jws<Claims> parseAndValidate(String jwt) {
        JwtParser parser = Jwts.parser()
                .verifyWith(secretKey)
                .requireIssuer(issuer)
                .build();

        return parser.parseSignedClaims(jwt);
    }
}
