package com.example.hms;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/appointments")
public class AppointmentController {
    public record BookRequest(@NotNull Long doctorId, @NotNull LocalDateTime startTime) {}
    private final AppointmentService service;
    public AppointmentController(AppointmentService service) { this.service = service; }

    @PostMapping @PreAuthorize("hasRole('PATIENT')") @ResponseStatus(HttpStatus.CREATED)
    public AppointmentService.View book(@Valid @RequestBody BookRequest r, Authentication auth) {
        return service.book(auth.getName(), r.doctorId(), r.startTime());
    }

    @GetMapping
    public List<AppointmentService.View> mine(Authentication auth) { return service.mine(auth.getName()); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long id, Authentication auth) {
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        service.cancel(id, auth.getName(), admin);
    }
}
