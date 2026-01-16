package com.gramola.backend.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bar_subscriptions")
public class BarSubscription {

    public enum Status { PENDING, PAID, FAILED, CANCELED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private BarUser bar;

    @ManyToOne(optional = false)
    private SubscriptionPlan plan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDING;

    // Stripe session id (checkout session)
    @Column(nullable = false, unique = true)
    private String providerSessionId;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime paidAt;

    public BarSubscription() {}

    public Long getId() { return id; }

    public BarUser getBar() { return bar; }
    public void setBar(BarUser bar) { this.bar = bar; }

    public SubscriptionPlan getPlan() { return plan; }
    public void setPlan(SubscriptionPlan plan) { this.plan = plan; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getProviderSessionId() { return providerSessionId; }
    public void setProviderSessionId(String providerSessionId) { this.providerSessionId = providerSessionId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }
}
