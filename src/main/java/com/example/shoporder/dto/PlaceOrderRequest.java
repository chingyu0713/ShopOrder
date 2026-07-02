package com.example.shoporder.dto;

public class PlaceOrderRequest {

    private String shippingAddress;

    public PlaceOrderRequest() {
    }

    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
}
