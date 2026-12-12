package com.example.hms;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MedicalRecordService {
    public record View(Long id, Long appointmentId, String diagnosis, String notes,
                       LocalDateTime createdAt, List<Prescription> prescriptions) {
        static View of(MedicalRecord r, Long appointmentId) {
            return new View(r.getId(), appointmentId, r.getDiagnosis(), r.getNotes(),
                    r.getCreatedAt(), List.copyOf(r.getPrescriptions()));
        }
    }

    private final MedicalRecordRepository records;
    private final AppointmentRepository appointments;

    public MedicalRecordService(MedicalRecordRepository records, AppointmentRepository appointments) {
        this.records = records; this.appointments = appointments;
    }

    @Transactional
    public View create(Long appointmentId, String doctorEmail, String diagnosis, String notes,
                       List<Prescription> items) {
        Appointment a = appointments.findById(appointmentId)
                .filter(x -> x.getDoctor().getEmail().equals(doctorEmail))
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Appointment not found"));
        if (a.getStatus() != Appointment.Status.BOOKED)
            throw error(HttpStatus.CONFLICT, "Appointment is cancelled");
        if (a.getStartTime().isAfter(LocalDateTime.now()))
            throw error(HttpStatus.CONFLICT, "Appointment has not started yet");
        if (records.existsByAppointment(a)) throw duplicate();
        try {
            return View.of(records.saveAndFlush(new MedicalRecord(a, diagnosis, notes, items)), appointmentId);
        } catch (DataIntegrityViolationException e) {   // two requests raced
            throw duplicate();
        }
    }

    @Transactional(readOnly = true)
    public View get(Long appointmentId, String email) {
        Appointment a = appointments.findById(appointmentId)
                .filter(x -> x.getPatient().getEmail().equals(email) || x.getDoctor().getEmail().equals(email))
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Record not found"));
        return records.findByAppointment(a).map(r -> View.of(r, appointmentId))
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Record not found"));
    }

    private static ResponseStatusException duplicate() { return error(HttpStatus.CONFLICT, "Record already exists"); }
    private static ResponseStatusException error(HttpStatus s, String m) { return new ResponseStatusException(s, m); }
}
