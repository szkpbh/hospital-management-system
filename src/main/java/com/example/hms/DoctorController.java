package com.example.hms;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class DoctorController {
    public record Doctor(Long id, String name, String specialisation) {}
    public record Account(Long id, String name, String email, Role role) {}   // no password hash
    public record Speciality(@NotBlank @Size(max = 80) String specialisation) {}

    private final UserRepository users;
    private final DoctorProfileRepository profiles;
    public DoctorController(UserRepository users, DoctorProfileRepository profiles) {
        this.users = users; this.profiles = profiles;
    }

    @GetMapping("/api/doctors")
    public List<Doctor> search(@RequestParam(defaultValue = "") String q) {
        var special = profiles.findAll().stream()
                .collect(Collectors.toMap(DoctorProfile::getUserId, DoctorProfile::getSpecialisation));
        String term = q.strip().toLowerCase();
        return users.findByRole(Role.DOCTOR).stream()
                .map(u -> new Doctor(u.getId(), u.getName(), special.getOrDefault(u.getId(), "General")))
                .filter(d -> (d.name() + " " + d.specialisation()).toLowerCase().contains(term))
                .toList();
    }

    @GetMapping("/api/admin/users") @PreAuthorize("hasRole('ADMIN')")
    public List<Account> accounts() {
        return users.findAll().stream()
                .map(u -> new Account(u.getId(), u.getName(), u.getEmail(), u.getRole())).toList();
    }

    @PutMapping("/api/admin/doctors/{id}/specialisation") @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void specialise(@PathVariable Long id, @Valid @RequestBody Speciality s) {
        users.findById(id).filter(u -> u.getRole() == Role.DOCTOR)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
        profiles.save(new DoctorProfile(id, s.specialisation().strip()));
    }
}
