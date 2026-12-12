package com.example.hms;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;

@Embeddable
public record Prescription(@NotBlank String medicine, @NotBlank String dosage, @NotBlank String duration) {}
