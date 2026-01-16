package com.gramola.backend.dto;

public class CreateCheckoutRequest {
    private String token;
    private Long planId;

    public CreateCheckoutRequest() {}

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }
}
