package com.example.hms;

import jakarta.persistence.*;

@Entity
public class DoctorProfile {
    @Id private Long userId;
    @Column(nullable = false, length = 80) private String specialisation;
    protected DoctorProfile() {}
    public DoctorProfile(Long userId, String specialisation) { this.userId = userId; this.specialisation = specialisation; }
    public Long getUserId() { return userId; }
    public String getSpecialisation() { return specialisation; }
}
