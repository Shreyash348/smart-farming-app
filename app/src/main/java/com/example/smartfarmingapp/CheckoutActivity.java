package com.example.smartfarmingapp;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteActivity;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.*;

public class CheckoutActivity extends AppCompatActivity {
	
	private TextView tvReviewItems, tvSubtotal, tvDiscount, tvTotal;
	private EditText editAddress;
	private RadioGroup paymentGroup;
	private Button btnPay;
	private View btnPickLocation;
	
	private FirebaseFirestore db;
	private FirebaseAuth mAuth;
	
	private ArrayList<CartItem> cartList;
	
	private double DISCOUNT_RATE = 0.0;
	private double finalTotal;
	
	private static final int AUTOCOMPLETE_REQUEST_CODE = 100;
	
	@Override
	protected void onCreate(@Nullable Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_checkout);
		
		// ===== Bind UI =====
		tvReviewItems = findViewById(R.id.tvReviewItemName);
		tvSubtotal = findViewById(R.id.tvSubtotalValue);
		tvDiscount = findViewById(R.id.tvDiscountValue);
		tvTotal = findViewById(R.id.tvTotalValue);
		editAddress = findViewById(R.id.editAddress);
		paymentGroup = findViewById(R.id.paymentGroup);
		btnPay = findViewById(R.id.btnFinalPay);
		btnPickLocation = findViewById(R.id.btnPickLocation);
		
		// ===== Firebase =====
		db = FirebaseFirestore.getInstance();
		mAuth = FirebaseAuth.getInstance();
		
		// ===== Places API =====
		if (!Places.isInitialized()) {
			Places.initialize(getApplicationContext(), "YOUR_GOOGLE_API_KEY"); // <-- Add your Maps API Key here
		}
		
		// ===== Get Cart =====
		cartList = (ArrayList<CartItem>) getIntent().getSerializableExtra("CART_LIST");
		if (cartList == null || cartList.isEmpty()) {
			Toast.makeText(this, "Cart is empty!", Toast.LENGTH_LONG).show();
			finish();
			return;
		}
		
		// ===== Calculate totals =====
		calculateTotals();
		
		// ===== Location picker =====
		btnPickLocation.setOnClickListener(v -> openPlacePicker());
		
		// ===== Place order button =====
		btnPay.setOnClickListener(v -> {
			String address = editAddress.getText().toString().trim();
			if (address.isEmpty()) {
				editAddress.setError("Enter delivery address");
				editAddress.requestFocus();
				return;
			}
			
			int selectedId = paymentGroup.getCheckedRadioButtonId();
			RadioButton selectedPayment = findViewById(selectedId);
			String paymentMethod = selectedPayment != null ? selectedPayment.getText().toString() : "Unknown";
			
			StringBuilder itemsStr = new StringBuilder();
			for (CartItem item : cartList) {
				itemsStr.append(item.getName()).append(" x").append(item.getQuantity()).append("\n");
			}
			
			processOrder(itemsStr.toString(), address, finalTotal, paymentMethod);
		});
	}
	
	// ===== Calculate totals =====
	private void calculateTotals() {
		double subtotal = 0.0;
		StringBuilder reviewText = new StringBuilder();
		
		for (CartItem item : cartList) {
			double itemTotal = item.getPrice() * item.getQuantity();
			subtotal += itemTotal;
			reviewText.append(item.getName())
					.append(" x").append(item.getQuantity())
					.append(" = ₹").append(itemTotal)
					.append("\n");
		}
		
		double discount = subtotal * DISCOUNT_RATE;
		finalTotal = subtotal - discount;
		
		tvReviewItems.setText(reviewText.toString());
		tvSubtotal.setText("₹" + subtotal);
		tvDiscount.setText("₹" + discount);
		tvTotal.setText("₹" + finalTotal);
	}
	
	// ===== Open Google Place Picker =====
	private void openPlacePicker() {
		List<Place.Field> fields = Arrays.asList(
				Place.Field.NAME,
				Place.Field.ADDRESS,
				Place.Field.LAT_LNG
		);
		
		Intent intent = new Autocomplete.IntentBuilder(
				AutocompleteActivityMode.OVERLAY,
				fields
		).build(this);
		
		startActivityForResult(intent, AUTOCOMPLETE_REQUEST_CODE);
	}
	
	@Override
	protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
		super.onActivityResult(requestCode, resultCode, data);
		
		if (requestCode == AUTOCOMPLETE_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
			Place place = Autocomplete.getPlaceFromIntent(data);
			editAddress.setText(place.getAddress());
		} else if (resultCode == AutocompleteActivity.RESULT_ERROR) {
			Toast.makeText(this, "Failed to pick location", Toast.LENGTH_SHORT).show();
		}
	}
	
	// ===== Process order and save to Firestore =====
	private void processOrder(String items, String address, double total, String method) {
		ProgressDialog pd = new ProgressDialog(this);
		pd.setMessage("Placing order...");
		pd.setCancelable(false);
		pd.show();
		
		String orderId = "SF-" + (100000 + new Random().nextInt(900000));
		
		String userEmail = mAuth.getCurrentUser() != null
				? mAuth.getCurrentUser().getEmail()
				: "guest@user.com";
		
		Map<String, Object> order = new HashMap<>();
		order.put("userEmail", userEmail);
		order.put("items", items);
		order.put("total", total);
		order.put("address", address);
		order.put("payment", method);
		order.put("orderId", orderId);
		order.put("timestamp", FieldValue.serverTimestamp());
		order.put("status", "Placed");
		
		// 🔥 Save using orderId as document ID
		db.collection("orders")
				.document(orderId)
				.set(order)
				.addOnSuccessListener(unused -> {
					pd.dismiss();
					Toast.makeText(this, "Order Placed!", Toast.LENGTH_LONG).show();
					
					// ⚡ Start OrderSuccessActivity as ROOT of stack
					Intent intent = new Intent(this, OrderSuccessActivity.class);
					intent.putExtra("ORDER_ID", orderId);
					intent.putExtra("TOTAL", total);
					intent.putExtra("ADDRESS", address);
					intent.putExtra("ITEMS", items);
					
					// 🔹 This is key: clear previous stack
					intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
					
					startActivity(intent);
					
				})
				.addOnFailureListener(e -> {
					pd.dismiss();
					Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
				});
	}
	
}
