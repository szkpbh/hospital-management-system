package com.example.hms;

import java.time.*;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AppointmentService {
    public record View(Long id, String patient, String doctor, LocalDateTime startTime, Appointment.Status status) {
        static View of(Appointment a) {
            return new View(a.getId(), a.getPatient().getName(), a.getDoctor().getName(), a.getStartTime(), a.getStatus());
        }
    }

    private final AppointmentRepository appointments;
    private final UserRepository users;
    private final ApplicationEventPublisher events;

    public AppointmentService(AppointmentRepository appointments, UserRepository users,
                              ApplicationEventPublisher events) {
        this.appointments = appointments; this.users = users;
        this.events = events;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public View book(String email, Long doctorId, LocalDateTime start) {
        validateSlot(start);
        // Lock order is always patient, then doctor, which avoids deadlocks
        User patient = users.lockByEmail(email).orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "Unknown user"));
        User doctor = users.lockById(doctorId).filter(u -> u.getRole() == Role.DOCTOR)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Doctor not found"));
        if (appointments.existsByDoctorAndStartTimeAndStatus(doctor, start, Appointment.Status.BOOKED))
            throw error(HttpStatus.CONFLICT, "Doctor is already booked");
        if (appointments.existsByPatientAndStartTimeAndStatus(patient, start, Appointment.Status.BOOKED))
            throw error(HttpStatus.CONFLICT, "You already have an appointment then");
        Appointment saved = appointments.save(new Appointment(patient, doctor, start));
        events.publishEvent(new BookingMailer.Booked(patient.getEmail(), patient.getName(), doctor.getName(), start));
        return View.of(saved);
    }

    @Transactional(readOnly = true)
    public List<View> mine(String email) {
        return appointments.findByPatientEmailOrDoctorEmail(email, email).stream().map(View::of).toList();
    }

    @Transactional
    public void cancel(Long id, String email, boolean admin) {
        Appointment a = appointments.findById(id)
                .filter(x -> admin || x.getPatient().getEmail().equals(email) || x.getDoctor().getEmail().equals(email))
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Appointment not found"));
        if (!a.getStartTime().isAfter(LocalDateTime.now()))
            throw error(HttpStatus.CONFLICT, "Past appointments cannot be cancelled");
        if (a.getStatus() == Appointment.Status.CANCELLED)
            throw error(HttpStatus.CONFLICT, "Appointment is already cancelled");
        a.cancel();
        events.publishEvent(new BookingMailer.Cancelled(a.getPatient().getEmail(), a.getDoctor().getName(), a.getStartTime()));
    }

    // Fixed 30-minute slots, 09:00 to 16:30, so "overlap" means "same start time"
    private void validateSlot(LocalDateTime t) {
        boolean valid = t.isAfter(LocalDateTime.now()) && t.getMinute() % 30 == 0
                && t.getSecond() == 0 && t.getNano() == 0 && t.getHour() >= 9 && t.getHour() < 17;
        if (!valid) throw error(HttpStatus.BAD_REQUEST, "Choose a future 30-minute slot between 09:00 and 17:00");
    }

    private static ResponseStatusException error(HttpStatus s, String m) { return new ResponseStatusException(s, m); }
}
