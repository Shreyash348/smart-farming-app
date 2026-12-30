package com.example.smartfarmingapp;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class OrderHistoryActivity extends AppCompatActivity {
	
	private RecyclerView recyclerView;
	private TextView tvEmpty;
	private OrderAdapter adapter;
	private List<OrderModel> orderList = new ArrayList<>();
	
	private FirebaseFirestore db;
	private FirebaseAuth mAuth;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_order_history);
		
		recyclerView = findViewById(R.id.recyclerOrders);
		recyclerView.setLayoutManager(new LinearLayoutManager(this));
		tvEmpty = findViewById(R.id.tvEmptyOrders);
		
		adapter = new OrderAdapter(orderList);
		recyclerView.setAdapter(adapter);
		
		db = FirebaseFirestore.getInstance();
		mAuth = FirebaseAuth.getInstance();
		
		loadOrders();
	}
	
	private void loadOrders() {
		if (mAuth.getCurrentUser() == null) {
			tvEmpty.setText("Please log in to view orders.");
			tvEmpty.setVisibility(TextView.VISIBLE);
			return;
		}
		
		String userEmail = mAuth.getCurrentUser().getEmail();
		
		db.collection("orders")
				.whereEqualTo("userEmail", userEmail)
				.orderBy("timestamp", Query.Direction.DESCENDING)
				.get()
				.addOnSuccessListener(queryDocumentSnapshots -> {
					orderList.clear();
					
					if (queryDocumentSnapshots.isEmpty()) {
						tvEmpty.setText("You have no orders yet!");
						tvEmpty.setVisibility(TextView.VISIBLE);
						adapter.notifyDataSetChanged();
						return;
					}
					
					tvEmpty.setVisibility(TextView.GONE);
					
					for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
						OrderModel order = doc.toObject(OrderModel.class);
						orderList.add(order);
					}
					
					adapter.notifyDataSetChanged();
					recyclerView.scrollToPosition(0); // show latest order first
				})
				.addOnFailureListener(e -> {
					Toast.makeText(this, "Failed to load orders: " + e.getMessage(), Toast.LENGTH_LONG).show();
				});
	}
}
