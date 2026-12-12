package com.example.hms;

import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
public class DoctorController {
    public record Doctor(Long id, String name) {}   // never expose the User entity
    private final UserRepository users;
    public DoctorController(UserRepository users) { this.users = users; }

    @GetMapping("/api/doctors")
    public List<Doctor> list() {
        return users.findByRole(Role.DOCTOR).stream().map(u -> new Doctor(u.getId(), u.getName())).toList();
    }
}
