package models;

import java.sql.Timestamp;

public class Order {
    private int id;
    private double totalAmount;
    private String paymentMethod;
    private String paymentToken;
    private String status;
    private Timestamp createdAt;

    public Order() {}

    public Order(double totalAmount, String paymentMethod, String paymentToken, String status) {
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.paymentToken = paymentToken;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    
    public String getPaymentToken() { return paymentToken; }
    public void setPaymentToken(String paymentToken) { this.paymentToken = paymentToken; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
