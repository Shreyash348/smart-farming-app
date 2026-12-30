package com.example.smartfarmingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class OrderSuccessActivity extends AppCompatActivity {
	
	private TextView tvOrderId, tvTotal, tvAddress, tvItems;
	private Button btnBackShopping, btnOrderHistory;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_order_success);
		
		tvOrderId = findViewById(R.id.tvOrderId);
		tvTotal = findViewById(R.id.tvTotalAmount);
		tvAddress = findViewById(R.id.tvDeliveryAddress);
		tvItems = findViewById(R.id.tvItems);
		
		btnBackShopping = findViewById(R.id.btnBackShopping);
		btnOrderHistory = findViewById(R.id.btnOrderHistory);
		
		// ===== Get data from Intent =====
		String orderId = getIntent().getStringExtra("ORDER_ID");
		double total = getIntent().getDoubleExtra("TOTAL", 0);
		String address = getIntent().getStringExtra("ADDRESS");
		String items = getIntent().getStringExtra("ITEMS");
		
		tvOrderId.setText("Order ID: " + orderId);
		tvTotal.setText("Total: ₹" + String.format("%.2f", total));
		tvAddress.setText("📍 Delivery Address: " + address);
		tvItems.setText("🧾 Items:\n" + items);
		
		// ===== Back to Shopping =====
		btnBackShopping.setOnClickListener(v -> {
			Intent intent = new Intent(OrderSuccessActivity.this, ShoppingMartActivity.class);
			
			// ⚡ Clear entire stack and start shopping fresh
			intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
			
			startActivity(intent);
		});
		
		// ===== View My Orders =====
		btnOrderHistory.setOnClickListener(v -> {
			Intent intent = new Intent(OrderSuccessActivity.this, OrderHistoryActivity.class);
			
			// ⚡ Normal start, back button will return to this OrderSuccessActivity
			startActivity(intent);
		});
	}
}
