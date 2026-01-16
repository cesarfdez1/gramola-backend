package com.gramola.backend.controller;

import com.gramola.backend.dto.CreateCheckoutRequest;
import com.gramola.backend.dto.CreateCheckoutResponse;
import com.gramola.backend.dto.PlanDto;
import com.gramola.backend.repository.SubscriptionPlanRepository;
import com.gramola.backend.service.PaymentService;
import com.stripe.exception.SignatureVerificationException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final SubscriptionPlanRepository planRepo;
    private final PaymentService paymentService;

    public PaymentController(SubscriptionPlanRepository planRepo, PaymentService paymentService) {
        this.planRepo = planRepo;
        this.paymentService = paymentService;
    }

    @GetMapping("/plans")
    public List<PlanDto> plans() {
        return planRepo.findByActiveTrueOrderByIdAsc()
                .stream()
                .map(p -> new PlanDto(
                        p.getId(),
                        p.getCode(),
                        p.getName(),
                        p.getPeriod().name(),
                        p.getPrice(),
                        p.getCurrency()
                ))
                .toList();
    }

    @PostMapping("/checkout")
    public CreateCheckoutResponse checkout(@RequestBody CreateCheckoutRequest req) {
        String url = paymentService.createCheckoutSession(req.getToken(), req.getPlanId());
        return new CreateCheckoutResponse(url);
    }

    // Stripe necesita el body RAW para verificar firma
    @PostMapping(value = "/webhook", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> webhook(HttpServletRequest request,
                                          @RequestHeader("Stripe-Signature") String sig) throws Exception {

        byte[] bodyBytes = request.getInputStream().readAllBytes();
        String payload = new String(bodyBytes, StandardCharsets.UTF_8);

        try {
            paymentService.handleStripeWebhook(payload, sig);
            return ResponseEntity.ok("ok");
        } catch (SignatureVerificationException ex) {
            // Firma inválida => Stripe debería ver 400
            return ResponseEntity.badRequest().body("invalid signature");
        } catch (Exception ex) {
            // Error interno => Stripe reintentará
            return ResponseEntity.internalServerError().body("error");
        }
    }
}
