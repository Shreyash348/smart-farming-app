package com.example.smartfarmingapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class CartActivity extends AppCompatActivity {
	
	private LinearLayout cartItemContainer;
	private TextView txtTotal;
	private Button btnCheckoutFinal;
	
	private List<CartItem> cartList;
	private double totalPrice = 0.0;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_cart);
		
		cartItemContainer = findViewById(R.id.cartItemContainer);
		txtTotal = findViewById(R.id.txtTotal);
		btnCheckoutFinal = findViewById(R.id.btnCheckoutFinal);
		
		cartList = (ArrayList<CartItem>) getIntent().getSerializableExtra("CART_LIST");
		if (cartList == null) cartList = new ArrayList<>();
		
		displayCartItems();
		
		btnCheckoutFinal.setOnClickListener(v -> {
			if (cartList.isEmpty()) {
				Toast.makeText(this, "Cart is empty!", Toast.LENGTH_SHORT).show();
				return;
			}
			
			Intent intent = new Intent(CartActivity.this, CheckoutActivity.class);
			intent.putExtra("CART_LIST", new ArrayList<>(cartList));
			startActivity(intent);
		});
		
	}
	
	private void displayCartItems() {
		cartItemContainer.removeAllViews();
		totalPrice = 0.0;
		
		LayoutInflater inflater = LayoutInflater.from(this);
		
		for (CartItem item : cartList) {
			
			// ⚠️ USE item_cart (NOT cart_item)
			View itemView = inflater.inflate(R.layout.cart_item, cartItemContainer, false);
			
			ImageView img = itemView.findViewById(R.id.cartItemImage);
			TextView name = itemView.findViewById(R.id.cartItemName);
			TextView price = itemView.findViewById(R.id.cartItemPrice);
			TextView quantityText = itemView.findViewById(R.id.cartItemQuantity);
			ImageButton btnMinus = itemView.findViewById(R.id.btnMinus);
			ImageButton btnPlus = itemView.findViewById(R.id.btnPlus);
			ImageButton btnRemove = itemView.findViewById(R.id.btnRemove);
			
			img.setImageResource(item.getImageRes());
			name.setText(item.getName());
			price.setText("₹" + String.format("%.2f", item.getPrice()));
			quantityText.setText(String.valueOf(item.getQuantity()));
			
			// ➕ Increase
			btnPlus.setOnClickListener(v -> {
				item.incrementQuantity();
				quantityText.setText(String.valueOf(item.getQuantity()));
				updateTotal();
			});
			
			// ➖ Decrease
			btnMinus.setOnClickListener(v -> {
				if (item.getQuantity() > 1) {
					item.setQuantity(item.getQuantity() - 1);
					quantityText.setText(String.valueOf(item.getQuantity()));
					updateTotal();
				}
			});
			
			// ❌ Remove
			btnRemove.setOnClickListener(v -> {
				cartList.remove(item);
				displayCartItems();
				Toast.makeText(this, item.getName() + " removed", Toast.LENGTH_SHORT).show();
			});
			
			cartItemContainer.addView(itemView);
			
			totalPrice += item.getPrice() * item.getQuantity();
		}
		
		txtTotal.setText("Total: ₹" + String.format("%.2f", totalPrice));
	}
	
	private void updateTotal() {
		totalPrice = 0.0;
		for (CartItem item : cartList) {
			totalPrice += item.getPrice() * item.getQuantity();
		}
		txtTotal.setText("Total: ₹" + String.format("%.2f", totalPrice));
	}
}
