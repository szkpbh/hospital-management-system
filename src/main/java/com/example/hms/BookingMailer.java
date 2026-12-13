package com.example.hms;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import java.time.LocalDate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component @EnableAsync @EnableScheduling
public class BookingMailer {
    public record Booked(String email, String patient, String doctor, LocalDateTime start) {}

    private static final Logger log = LoggerFactory.getLogger(BookingMailer.class);
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH);
    private final JavaMailSender sender;
    private final AppointmentRepository appointments;

    public BookingMailer(JavaMailSender sender, AppointmentRepository appointments) {
        this.sender = sender; this.appointments = appointments;
    }

    public record Cancelled(String email, String doctor, LocalDateTime start) {}

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void cancelled(Cancelled e) {
        deliver(e.email(), "Appointment cancelled",
                "Your appointment with " + e.doctor() + " on " + FORMAT.format(e.start()) + " was cancelled.");
    }

    // Every day at 18:00, remind patients about tomorrow's visits
    @Scheduled(cron = "${app.reminder-cron:0 0 18 * * *}")
    public void remind() {
        LocalDateTime day = LocalDate.now().plusDays(1).atStartOfDay();
        for (Appointment a : appointments.findByStartTimeBetweenAndStatus(
                day, day.plusDays(1).minusSeconds(1), Appointment.Status.BOOKED)) {
            deliver(a.getPatient().getEmail(), "Appointment reminder", "Reminder: you see "
                    + a.getDoctor().getName() + " on " + FORMAT.format(a.getStartTime()) + ".");
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void send(Booked e) {
        deliver(e.email(), "Appointment confirmed", "Hello " + e.patient() + ",\n\nYour appointment with "
                + e.doctor() + " is confirmed for " + FORMAT.format(e.start()) + ".");
    }

    private void deliver(String to, String subject, String text) {
        var mail = new SimpleMailMessage();
        mail.setFrom("no-reply@hms.local");
        mail.setTo(to);
        mail.setSubject(subject);
        mail.setText(text);
        try {
            sender.send(mail);
        } catch (MailException ex) {
            log.warn("Email could not be sent: {}", ex.getClass().getSimpleName());
        }
    }
}
