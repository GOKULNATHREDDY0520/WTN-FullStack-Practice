package com.payroll.auth;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    record Credentials(@NotBlank @Email String email, @NotBlank @Size(min = 8) String password) {}

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String secret;

    public AuthController(UserRepository users, PasswordEncoder encoder, @Value("${jwt.secret}") String secret) {
        this.users = users; this.encoder = encoder; this.secret = secret;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody Credentials c) {
        if (users.findByEmail(c.email()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        User u = new User();
        u.email = c.email();
        u.password = encoder.encode(c.password());
        u.role = "EMPLOYEE";
        users.save(u);
    }

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody Credentials c) {
        User u = users.findByEmail(c.email())
            .filter(x -> encoder.matches(c.password(), x.password))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        String token = Jwts.builder().subject(u.email).claim("role", u.role)
            .expiration(new Date(System.currentTimeMillis() + 3_600_000))
            .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)), Jwts.SIG.HS256)
            .compact();
        return Map.of("token", token, "role", u.role);
    }
}
