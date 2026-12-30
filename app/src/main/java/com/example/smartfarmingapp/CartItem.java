package com.example.smartfarmingapp;

import java.io.Serializable;

public class CartItem implements Serializable {
	private String name;
	private double price;
	private int quantity;
	private int imageRes;
	
	public CartItem(String name, double price, int quantity, int imageRes) {
		this.name = name;
		this.price = price;
		this.quantity = quantity;
		this.imageRes = imageRes;
	}
	
	public String getName() { return name; }
	public double getPrice() { return price; }
	public int getQuantity() { return quantity; }
	public int getImageRes() { return imageRes; }
	
	public void setQuantity(int quantity) { this.quantity = quantity; }
	public void incrementQuantity() { this.quantity++; }
}
