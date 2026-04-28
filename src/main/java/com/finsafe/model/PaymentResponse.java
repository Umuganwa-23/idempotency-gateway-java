package com.finsafe.model;

public class PaymentResponse {
    private String status;
    private double amount;
    private String currency;
    
    public PaymentResponse() {}
    
    public PaymentResponse(String status, double amount, String currency) {
        this.status = status;
        this.amount = amount;
        this.currency = currency;
    }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
}
