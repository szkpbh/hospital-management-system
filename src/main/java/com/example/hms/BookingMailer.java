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
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component @EnableAsync
public class BookingMailer {
    public record Booked(String email, String patient, String doctor, LocalDateTime start) {}

    private static final Logger log = LoggerFactory.getLogger(BookingMailer.class);
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH);
    private final JavaMailSender sender;

    public BookingMailer(JavaMailSender sender) { this.sender = sender; }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void send(Booked e) {
        var mail = new SimpleMailMessage();
        mail.setFrom("no-reply@hms.local");
        mail.setTo(e.email());
        mail.setSubject("Appointment confirmed");
        mail.setText("Hello " + e.patient() + ",\n\nYour appointment with " + e.doctor()
                + " is confirmed for " + FORMAT.format(e.start()) + ".");
        try {
            sender.send(mail);
        } catch (MailException ex) {
            log.warn("Confirmation email could not be sent: {}", ex.getClass().getSimpleName());
        }
    }
}
