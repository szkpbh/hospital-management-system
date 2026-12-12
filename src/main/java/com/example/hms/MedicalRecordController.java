package com.example.hms;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/appointments/{id}/record")
public class MedicalRecordController {
    public record Request(@NotBlank @Size(max = 500) String diagnosis, @Size(max = 2000) String notes,
                          @NotNull List<@NotNull @Valid Prescription> prescriptions) {}

    private final MedicalRecordService service;
    public MedicalRecordController(MedicalRecordService service) { this.service = service; }

    @PostMapping @PreAuthorize("hasRole('DOCTOR')") @ResponseStatus(HttpStatus.CREATED)
    public MedicalRecordService.View create(@PathVariable Long id, @Valid @RequestBody Request r, Authentication auth) {
        return service.create(id, auth.getName(), r.diagnosis(), r.notes(), r.prescriptions());
    }

    @GetMapping
    public MedicalRecordService.View get(@PathVariable Long id, Authentication auth) {
        return service.get(id, auth.getName());
    }
}
