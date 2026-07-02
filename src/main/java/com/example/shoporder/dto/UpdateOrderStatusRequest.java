package com.example.shoporder.dto;

public class UpdateOrderStatusRequest {

    private String status;   // "PAID" / "SHIPPED" / "COMPLETED" / "CANCELLED"

    public UpdateOrderStatusRequest() {
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
