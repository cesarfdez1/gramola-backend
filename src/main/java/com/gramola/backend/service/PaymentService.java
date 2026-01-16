package com.gramola.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gramola.backend.domain.BarSubscription;
import com.gramola.backend.domain.BarUser;
import com.gramola.backend.domain.SubscriptionPlan;
import com.gramola.backend.domain.UserToken;
import com.gramola.backend.repository.BarSubscriptionRepository;
import com.gramola.backend.repository.BarUserRepository;
import com.gramola.backend.repository.SubscriptionPlanRepository;
import com.gramola.backend.repository.UserTokenRepository;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final UserTokenRepository tokenRepo;
    private final BarUserRepository barRepo;
    private final SubscriptionPlanRepository planRepo;
    private final BarSubscriptionRepository subRepo;

    // ✅ NUEVO: para marcar canciones pagadas
    private final SongPaymentService songPaymentService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${app.payments.stripe.secret}")
    private String stripeSecret;

    @Value("${app.payments.stripe.webhook-secret}")
    private String webhookSecret;

    @Value("${app.front.payment-success-url}")
    private String successUrl;

    @Value("${app.front.payment-cancel-url}")
    private String cancelUrl;

    public PaymentService(
            UserTokenRepository tokenRepo,
            BarUserRepository barRepo,
            SubscriptionPlanRepository planRepo,
            BarSubscriptionRepository subRepo,
            SongPaymentService songPaymentService
    ) {
        this.tokenRepo = tokenRepo;
        this.barRepo = barRepo;
        this.planRepo = planRepo;
        this.subRepo = subRepo;
        this.songPaymentService = songPaymentService;
    }

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeSecret;
    }

    @Transactional
    public String createCheckoutSession(String paymentToken, Long planId) {
        if (paymentToken == null || paymentToken.isBlank()) throw new RuntimeException("Token is required");
        if (planId == null) throw new RuntimeException("Plan is required");

        UserToken t = tokenRepo.findByTokenAndType(paymentToken, UserToken.TokenType.PAYMENT)
                .orElseThrow(() -> new RuntimeException("Invalid token"));

        if (t.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new RuntimeException("Token expired");

        BarUser bar = t.getBar();

        if (!bar.isEmailConfirmed()) throw new RuntimeException("Email not confirmed");
        if (bar.isPaid()) throw new RuntimeException("Already paid");

        SubscriptionPlan plan = planRepo.findById(planId)
                .orElseThrow(() -> new RuntimeException("Plan not found"));

        if (!plan.isActive()) throw new RuntimeException("Plan is not active");

        long amountCents = toCents(plan.getPrice());

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl + "?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(cancelUrl)
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency(plan.getCurrency().toLowerCase())
                                                .setUnitAmount(amountCents)
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName("La Gramola - " + plan.getName())
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                )
                .putMetadata("type", "SUBSCRIPTION")
                .putMetadata("barId", String.valueOf(bar.getId()))
                .putMetadata("planId", String.valueOf(plan.getId()))
                .putMetadata("paymentToken", paymentToken)
                .build();

        try {
            Session session = Session.create(params);

            BarSubscription sub = new BarSubscription();
            sub.setBar(bar);
            sub.setPlan(plan);
            sub.setStatus(BarSubscription.Status.PENDING);
            sub.setProviderSessionId(session.getId());
            subRepo.save(sub);

            log.info("Created checkout session {} for barId={} planId={}",
                    session.getId(), bar.getId(), plan.getId());

            return session.getUrl();
        } catch (Exception ex) {
            throw new RuntimeException("Cannot create checkout session: " + ex.getMessage());
        }
    }

    @Transactional
    public void handleStripeWebhook(String payload, String sigHeader) throws Exception {
        Event event;

        try {
            event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
        } catch (SignatureVerificationException e) {
            log.warn("Invalid webhook signature");
            throw e;
        }

        String type = event.getType();
        log.info("Stripe webhook received: type={}", type);

        if (!"checkout.session.completed".equals(type)
                && !"checkout.session.async_payment_succeeded".equals(type)) {
            return;
        }

        Session session = (Session) event.getDataObjectDeserializer().getObject().orElse(null);

        if (session == null) {
            String sessionIdFromJson = extractCheckoutSessionId(payload);
            if (sessionIdFromJson == null) {
                log.warn("Cannot deserialize session and cannot extract session id from payload.");
                return;
            }

            try {
                session = Session.retrieve(sessionIdFromJson);
                log.warn("Session deserialization failed; retrieved via Stripe API. sessionId={}", sessionIdFromJson);
            } catch (Exception ex) {
                log.error("Failed retrieving Session from Stripe API. sessionId={} error={}",
                        sessionIdFromJson, ex.getMessage());
                return;
            }
        }

        String sessionId = session.getId();
        String paymentStatus = session.getPaymentStatus();

        log.info("Checkout session: id={} payment_status={}", sessionId, paymentStatus);

        if (!"paid".equalsIgnoreCase(paymentStatus)
                && !"no_payment_required".equalsIgnoreCase(paymentStatus)) {
            log.warn("Session not paid yet, skipping. sessionId={} payment_status={}",
                    sessionId, paymentStatus);
            return;
        }

        // ✅ 1) Intentamos marcar SongRequest como pagada (si es un pago de canción)
        songPaymentService.markPaidBySessionId(sessionId);

        // ✅ 2) Intentamos marcar Subscription como pagada (si es un pago de plan)
        BarSubscription sub = subRepo.findByProviderSessionId(sessionId).orElse(null);
        if (sub == null) {
            // Puede ser pago de canción, en ese caso ya se marcó arriba
            log.info("No BarSubscription for sessionId={} (maybe song payment).", sessionId);
            return;
        }

        if (sub.getStatus() == BarSubscription.Status.PAID) {
            log.info("Subscription already PAID, skipping. sessionId={}", sessionId);
            return;
        }

        sub.setStatus(BarSubscription.Status.PAID);
        sub.setPaidAt(LocalDateTime.now());
        subRepo.save(sub);

        BarUser bar = sub.getBar();
        bar.setPaid(true);
        bar.setEnabled(bar.isEmailConfirmed() && bar.isPaid());
        barRepo.save(bar);

        log.info("Subscription payment applied OK: barId={} subId={} => PAID", bar.getId(), sub.getId());

        String paymentToken = (session.getMetadata() != null) ? session.getMetadata().get("paymentToken") : null;
        if (paymentToken != null && !paymentToken.isBlank()) {
            tokenRepo.findByTokenAndType(paymentToken, UserToken.TokenType.PAYMENT)
                    .ifPresent(tokenRepo::delete);
            log.info("PAYMENT token consumed: {}", paymentToken);
        }
    }

    private String extractCheckoutSessionId(String payload) {
        try {
            JsonNode root = objectMapper.readTree(payload);
            JsonNode obj = root.path("data").path("object");
            if (obj.isMissingNode()) return null;

            JsonNode idNode = obj.path("id");
            if (idNode.isMissingNode()) return null;

            String id = idNode.asText();
            if (id != null && id.startsWith("cs_")) return id;

            return null;
        } catch (Exception ex) {
            log.warn("Error parsing webhook payload JSON: {}", ex.getMessage());
            return null;
        }
    }

    private long toCents(BigDecimal euros) {
        return euros.movePointRight(2).longValueExact();
    }
}
