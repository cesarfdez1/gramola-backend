package com.gramola.backend.dto;

public class RegisterRequest {

    private String barName;
    private String email;
    private String password;
    private String confirmPassword;

    public RegisterRequest() {}

    public String getBarName() { return barName; }
    public void setBarName(String barName) { this.barName = barName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
