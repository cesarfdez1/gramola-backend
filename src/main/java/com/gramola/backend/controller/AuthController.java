package com.gramola.backend.controller;

import com.gramola.backend.dto.ForgotPasswordRequest;
import com.gramola.backend.dto.MessageResponse;
import com.gramola.backend.dto.RegisterRequest;
import com.gramola.backend.dto.RegisterResponse;
import com.gramola.backend.dto.ResetPasswordRequest;
import com.gramola.backend.service.AuthService;
import com.gramola.backend.service.EmailService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final EmailService emailService;

    @Value("${app.front.confirm-url}")
    private String frontConfirmUrl;

    @Value("${app.front.reset-url}")
    private String frontResetUrl;

    @Value("${app.front.payment-url}")
    private String frontPaymentUrl;

    public AuthController(AuthService authService, EmailService emailService) {
        this.authService = authService;
        this.emailService = emailService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {

        RegisterResponse reg = authService.register(request);

        String token = reg.getConfirmationToken();
        String confirmLink = frontConfirmUrl + token;

        emailService.sendConfirmationEmail(
                request.getEmail(),
                request.getBarName(),
                confirmLink
        );

        return ResponseEntity.ok(new MessageResponse(
                "Registro OK. Te hemos enviado un correo de confirmación. Revisa tu bandeja."
        ));
    }

    // ✅ Al confirmar, generamos PAYMENT token y redirigimos al FRONT /payment?token=...
    @GetMapping("/confirm")
    public void confirm(@RequestParam("token") String token, HttpServletResponse response) throws IOException {
        String paymentToken = authService.confirmAndCreatePaymentToken(token);
        response.sendRedirect(frontPaymentUrl + paymentToken);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest req) {

        String token = authService.forgotPassword(req.getEmail());

        String resetLink = frontResetUrl + token;
        emailService.sendResetPasswordEmail(req.getEmail(), resetLink);

        return ResponseEntity.ok(new MessageResponse(
                "Si el email existe, te hemos enviado un enlace para restablecer la contraseña."
        ));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest req) {

        authService.resetPassword(req.getToken(), req.getPassword(), req.getConfirmPassword());

        return ResponseEntity.ok(new MessageResponse("Contraseña actualizada correctamente."));
    }
}
