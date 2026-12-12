package com.example.hms;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequestMapping("/api")
public class AuthController {
    public record Register(@NotBlank @Email String email, @NotBlank @Size(min = 8, max = 72) String password,
                           @NotBlank String name) {}
    public record Login(@NotBlank String email, @NotBlank String password) {}

    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwt;

    public AuthController(UserRepository users, PasswordEncoder passwords, JwtEncoder jwt) {
        this.users = users; this.passwords = passwords; this.jwt = jwt;
    }

    @PostMapping("/auth/register") @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Long> register(@Valid @RequestBody Register r) { return create(r, Role.PATIENT); }

    @PostMapping("/admin/doctors") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Long> addDoctor(@Valid @RequestBody Register r) { return create(r, Role.DOCTOR); }

    @PostMapping("/auth/login")
    public Map<String, String> login(@Valid @RequestBody Login r) {
        User u = users.findByEmail(r.email().toLowerCase())
                .filter(x -> passwords.matches(r.password(), x.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Bad credentials"));
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder().subject(u.getEmail()).claim("role", u.getRole().name())
                .issuedAt(now).expiresAt(now.plusSeconds(3600)).build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return Map.of("token", jwt.encode(JwtEncoderParameters.from(header, claims)).getTokenValue());
    }

    private Map<String, Long> create(Register r, Role role) {
        String email = r.email().toLowerCase();
        if (users.existsByEmail(email)) throw duplicate();
        try {
            User u = users.save(new User(email, passwords.encode(r.password()), r.name(), role));
            return Map.of("id", u.getId());
        } catch (DataIntegrityViolationException e) {   // two requests raced
            throw duplicate();
        }
    }
    private ResponseStatusException duplicate() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
    }
}
