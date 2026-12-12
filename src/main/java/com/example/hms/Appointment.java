package com.example.hms;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Appointment {
    public enum Status { BOOKED, CANCELLED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) private User patient;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) private User doctor;
    @Column(nullable = false) private LocalDateTime startTime;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status = Status.BOOKED;

    protected Appointment() {}
    public Appointment(User patient, User doctor, LocalDateTime startTime) {
        this.patient = patient; this.doctor = doctor; this.startTime = startTime;
    }
    public void cancel() { status = Status.CANCELLED; }
    public Long getId() { return id; }
    public User getPatient() { return patient; }
    public User getDoctor() { return doctor; }
    public LocalDateTime getStartTime() { return startTime; }
    public Status getStatus() { return status; }
}
