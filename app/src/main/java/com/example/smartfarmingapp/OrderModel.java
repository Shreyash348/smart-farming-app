package com.example.smartfarmingapp;

import java.io.Serializable;
import java.util.Date;

public class OrderModel implements Serializable {
	
	private String orderId;
	private String userEmail;
	private String items;
	private String address;
	private String payment;
	private String status;
	private double total;      // 🔥 FIX: was String, now double
	private Date timestamp;
	
	public OrderModel() {
		// Firestore needs empty constructor
	}
	
	// ===== Getters =====
	public String getOrderId() { return orderId; }
	public String getUserEmail() { return userEmail; }
	public String getItems() { return items; }
	public String getAddress() { return address; }
	public String getPayment() { return payment; }
	public String getStatus() { return status; }
	public double getTotal() { return total; }
	public Date getTimestamp() { return timestamp; }
	
	// ===== Setters =====
	public void setOrderId(String orderId) { this.orderId = orderId; }
	public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
	public void setItems(String items) { this.items = items; }
	public void setAddress(String address) { this.address = address; }
	public void setPayment(String payment) { this.payment = payment; }
	public void setStatus(String status) { this.status = status; }
	public void setTotal(double total) { this.total = total; }
	public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
}
