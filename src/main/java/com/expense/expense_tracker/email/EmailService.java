package com.expense.expense_tracker.email;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Async("emailExecutor")
    public void sendEmail(String recipientEmail, String recipientName, String resetUrl) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipientEmail);
        message.setSubject("Password Reset Request");
        message.setText("Hi " + recipientName + ",\n\n" +
                "Please find the link below to reset your password:\n" + resetUrl + "\n\n" +
                "If you did not request a password reset, please ignore this email.\n\n" +
                "Regards,\n" +
                "Pennywise");
        mailSender.send(message);
    }

    @Async("emailExecutor")
    public void sendDeletionEmail(String recipientEmail, String recipientName, String resetUrl) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipientEmail);
        message.setSubject("Account Deletion Request");
        message.setText("Hi " + recipientName + ",\n\n" +
                "Please find the link below to delete your account:\n" + resetUrl + "\n\n" +
                "Please note this action is irreversible. If you did not request an account deletion, please ignore this email.\n\n" +
                "Regards,\n" +
                "Pennywise");
        mailSender.send(message);
    }

    @Async("emailExecutor")
    public void sendVerificationEmail(String recipientEmail, String recipientName, String verificationUrl) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipientEmail);
        message.setSubject("Email Verification Request");
        message.setText("Hi " + recipientName + ",\n\n" +
                "Please verify your email by clicking the link below:\n" + verificationUrl + "\n\n" +
                "If you did not sign up for Pennywise, please ignore this email.\n\n" +
                "Regards,\n" +
                "Pennywise Team");
        mailSender.send(message);
    }
}
