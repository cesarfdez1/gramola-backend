package com.gramola.backend.dto;

import java.math.BigDecimal;

public class PlanDto {
    private Long id;
    private String code;
    private String name;
    private String period; // MONTHLY / YEARLY
    private BigDecimal price;
    private String currency;

    public PlanDto() {}

    public PlanDto(Long id, String code, String name, String period, BigDecimal price, String currency) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.period = period;
        this.price = price;
        this.currency = currency;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getPeriod() { return period; }
    public BigDecimal getPrice() { return price; }
    public String getCurrency() { return currency; }

    public void setId(Long id) { this.id = id; }
    public void setCode(String code) { this.code = code; }
    public void setName(String name) { this.name = name; }
    public void setPeriod(String period) { this.period = period; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public void setCurrency(String currency) { this.currency = currency; }
}
