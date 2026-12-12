package com.example.hms;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
    boolean existsByAppointment(Appointment appointment);
    Optional<MedicalRecord> findByAppointment(Appointment appointment);
}
