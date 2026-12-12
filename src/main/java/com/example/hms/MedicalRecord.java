package com.example.hms;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class MedicalRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "appointment_id", unique = true)
    private Appointment appointment;
    @Column(nullable = false, length = 500) private String diagnosis;
    @Column(length = 2000) private String notes;
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    @ElementCollection
    @CollectionTable(name = "prescription", joinColumns = @JoinColumn(name = "record_id"))
    private List<Prescription> prescriptions = new ArrayList<>();

    protected MedicalRecord() {}
    public MedicalRecord(Appointment appointment, String diagnosis, String notes, List<Prescription> items) {
        this.appointment = appointment; this.diagnosis = diagnosis; this.notes = notes;
        this.prescriptions.addAll(items);
    }
    public Long getId() { return id; }
    public String getDiagnosis() { return diagnosis; }
    public String getNotes() { return notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<Prescription> getPrescriptions() { return prescriptions; }
}
