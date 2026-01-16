package com.gramola.backend.service;

import com.gramola.backend.domain.BarUser;
import com.gramola.backend.domain.UserToken;
import com.gramola.backend.dto.RegisterRequest;
import com.gramola.backend.dto.RegisterResponse;
import com.gramola.backend.repository.BarUserRepository;
import com.gramola.backend.repository.UserTokenRepository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    private final BarUserRepository barRepo;
    private final UserTokenRepository tokenRepo;
    private final BCryptPasswordEncoder encoder;

    public AuthService(BarUserRepository barRepo, UserTokenRepository tokenRepo, BCryptPasswordEncoder encoder) {
        this.barRepo = barRepo;
        this.tokenRepo = tokenRepo;
        this.encoder = encoder;
    }

    public RegisterResponse register(RegisterRequest req) {

        if (req.getEmail() == null || req.getEmail().isBlank())
            throw new RuntimeException("Email is required");

        BarUser existing = barRepo.findByEmail(req.getEmail()).orElse(null);
        if (existing != null) {
            if (!existing.isEmailConfirmed() || !existing.isPaid()) {
                tokenRepo.deleteByBar(existing);
                barRepo.delete(existing);
            } else {
                throw new RuntimeException("Email already registered");
            }
        }

        if (req.getPassword() == null || req.getConfirmPassword() == null
                || req.getPassword().isBlank() || req.getConfirmPassword().isBlank())
            throw new RuntimeException("Password is required");

        if (!req.getPassword().equals(req.getConfirmPassword()))
            throw new RuntimeException("Passwords do not match");

        BarUser bar = new BarUser();
        bar.setBarName(req.getBarName());
        bar.setEmail(req.getEmail());
        bar.setPasswordHash(encoder.encode(req.getPassword()));

        bar.setEmailConfirmed(false);
        bar.setPaid(false);
        bar.setEnabled(false);

        barRepo.save(bar);

        String token = UUID.randomUUID().toString();
        UserToken confirm = new UserToken(
                bar,
                token,
                UserToken.TokenType.CONFIRM,
                LocalDateTime.now().plusHours(24)
        );
        tokenRepo.save(confirm);

        return new RegisterResponse("Registration OK. Confirm your account.", token);
    }

    @Transactional
    public String confirmAndCreatePaymentToken(String confirmToken) {

        UserToken t = tokenRepo.findByTokenAndType(confirmToken, UserToken.TokenType.CONFIRM)
                .orElseThrow(() -> new RuntimeException("Invalid token"));

        if (t.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new RuntimeException("Token expired");

        BarUser bar = t.getBar();

        bar.setEmailConfirmed(true);
        bar.setEnabled(bar.isEmailConfirmed() && bar.isPaid());
        barRepo.save(bar);

        tokenRepo.delete(t);

        String paymentToken = UUID.randomUUID().toString();
        UserToken pay = new UserToken(
                bar,
                paymentToken,
                UserToken.TokenType.PAYMENT,
                LocalDateTime.now().plusHours(2)
        );
        tokenRepo.save(pay);

        return paymentToken;
    }

    @Transactional
    public String forgotPassword(String email) {

        if (email == null || email.isBlank())
            throw new RuntimeException("Email is required");

        BarUser bar = barRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email not found"));

        tokenRepo.deleteByBarAndType(bar, UserToken.TokenType.RESET);

        String token = UUID.randomUUID().toString();
        UserToken reset = new UserToken(
                bar,
                token,
                UserToken.TokenType.RESET,
                LocalDateTime.now().plusHours(1)
        );
        tokenRepo.save(reset);

        return token;
    }

    @Transactional
    public void resetPassword(String token, String password, String confirmPassword) {

        if (password == null || confirmPassword == null || password.isBlank() || confirmPassword.isBlank())
            throw new RuntimeException("Password is required");

        if (!password.equals(confirmPassword))
            throw new RuntimeException("Passwords do not match");

        UserToken t = tokenRepo.findByTokenAndType(token, UserToken.TokenType.RESET)
                .orElseThrow(() -> new RuntimeException("Invalid token"));

        if (t.getExpiresAt() != null && t.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new RuntimeException("Token expired");

        BarUser bar = t.getBar();

        bar.setPasswordHash(encoder.encode(password));
        barRepo.save(bar);

        tokenRepo.delete(t);
    }
}
