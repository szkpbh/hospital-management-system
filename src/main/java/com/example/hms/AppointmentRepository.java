package com.example.hms;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.*;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    boolean existsByDoctorAndStartTimeAndStatus(User doctor, LocalDateTime t, Appointment.Status s);
    boolean existsByPatientAndStartTimeAndStatus(User patient, LocalDateTime t, Appointment.Status s);

    @EntityGraph(attributePaths = {"patient", "doctor"})
    List<Appointment> findByStartTimeBetweenAndStatus(LocalDateTime from, LocalDateTime to, Appointment.Status s);

    @EntityGraph(attributePaths = {"patient", "doctor"})
    List<Appointment> findByPatientEmailOrDoctorEmail(String patientEmail, String doctorEmail);
}
