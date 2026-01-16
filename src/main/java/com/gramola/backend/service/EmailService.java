package com.gramola.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String from;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendConfirmationEmail(String to, String barName, String confirmLink) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject("Bienvenido a La Gramola - Confirma tu cuenta");

        message.setText(
            "Hola " + barName + ",\n\n" +
            "Gracias por registrarte en La Gramola.\n\n" +
            "Para confirmar tu cuenta y continuar con el pago del servicio, " +
            "haz clic en el siguiente enlace:\n\n" +
            confirmLink + "\n\n" +
            "Un saludo,\nEquipo La Gramola"
        );

        mailSender.send(message);
    }

    public void sendResetPasswordEmail(String to, String resetLink) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject("La Gramola - Recuperación de contraseña");

        message.setText(
            "Hola,\n\n" +
            "Has solicitado restablecer tu contraseña.\n\n" +
            "Para continuar, haz clic en este enlace:\n\n" +
            resetLink + "\n\n" +
            "Si no lo has solicitado tú, ignora este correo.\n\n" +
            "Un saludo,\nEquipo La Gramola"
        );

        mailSender.send(message);
    }
}
