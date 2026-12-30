package com.example.smartfarmingapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.Holder> {
	
	private final List<OrderModel> list;
	
	public OrderAdapter(List<OrderModel> list) {
		this.list = list;
	}
	
	@NonNull
	@Override
	public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
		View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
		return new Holder(v);
	}
	
	@Override
	public void onBindViewHolder(@NonNull Holder h, int pos) {
		OrderModel o = list.get(pos);
		
		// ===== Order ID =====
		h.orderId.setText(o.getOrderId() != null ? "Order ID: " + o.getOrderId() : "Order ID: N/A");
		
		// ===== Items =====
		h.items.setText(o.getItems() != null ? o.getItems() : "No items");
		
		// ===== Total =====
		double totalValue = 0.0;
		try {
			String totalStr = String.valueOf(o.getTotal());
			if (totalStr != null && !totalStr.isEmpty()) {
				totalValue = Double.parseDouble(totalStr);
			}
		} catch (NumberFormatException e) {
			totalValue = 0.0; // fallback if parsing fails
		}
		h.total.setText("Total: ₹" + String.format("%.2f", totalValue));
		
		// ===== Address =====
		h.address.setText(o.getAddress() != null ? "📍 Delivery: " + o.getAddress() : "Address not available");
		
		// ===== Status =====
		h.status.setText(o.getStatus() != null ? "Status: " + o.getStatus() : "Status unknown");
		
		// ===== Timestamp =====
		if (o.getTimestamp() != null) {
			SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
			h.timestamp.setText(sdf.format(o.getTimestamp()));
		} else {
			h.timestamp.setText("Date not available");
		}
	}
	
	@Override
	public int getItemCount() {
		return list.size();
	}
	
	static class Holder extends RecyclerView.ViewHolder {
		TextView orderId, items, total, address, status, timestamp;
		
		Holder(View v) {
			super(v);
			orderId = v.findViewById(R.id.tvOrderId);
			items = v.findViewById(R.id.tvItems);
			total = v.findViewById(R.id.tvTotal);
			address = v.findViewById(R.id.tvAddress);
			status = v.findViewById(R.id.tvStatus);
			timestamp = v.findViewById(R.id.tvTimestamp);
		}
	}
}
