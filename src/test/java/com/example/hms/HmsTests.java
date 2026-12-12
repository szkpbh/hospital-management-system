package com.example.hms;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:test;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "app.jwt-secret=test-only-secret-that-is-32-chars-long", "app.admin-password=test-admin-pass"})
class HmsTests {
    @Autowired UserRepository users;
    @Autowired AppointmentRepository appointments;
    @Autowired MedicalRecordRepository records;
    @Autowired AppointmentService booking;
    @Autowired MedicalRecordService medical;
    @MockitoBean JavaMailSender mail;

    private User user(String email, Role role) {
        return users.save(new User(email, "unused", email, role));
    }

    @Test
    void onlyOneOfTwoSimultaneousBookingsWins() throws Exception {
        Long doctor = user("d1@test.local", Role.DOCTOR).getId();
        user("p1@test.local", Role.PATIENT);
        user("p2@test.local", Role.PATIENT);
        LocalDateTime slot = LocalDate.now().plusDays(7).atTime(10, 0);
        var go = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var results = List.of("p1@test.local", "p2@test.local").stream().map(email -> pool.submit(() -> {
                go.await();
                try { booking.book(email, doctor, slot); return true; }
                catch (ResponseStatusException e) { return false; }
            })).toList();
            go.countDown();
            assertNotEquals(results.get(0).get(), results.get(1).get());
        }
    }

    @Test
    void anotherPatientCannotReadARecord() {
        User doctor = user("d2@test.local", Role.DOCTOR);
        User owner = user("owner@test.local", Role.PATIENT);
        user("stranger@test.local", Role.PATIENT);
        var visit = appointments.save(new Appointment(owner, doctor, LocalDateTime.now().minusDays(1)));
        records.save(new MedicalRecord(visit, "Test", null, List.of()));

        assertEquals("Test", medical.get(visit.getId(), "owner@test.local").diagnosis());
        var error = assertThrows(ResponseStatusException.class,
                () -> medical.get(visit.getId(), "stranger@test.local"));
        assertEquals(404, error.getStatusCode().value());
    }
}
