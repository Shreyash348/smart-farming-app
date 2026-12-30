package com.example.smartfarmingapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {
	
	private final List<CartItem> cartItems;
	private final OnItemChangeListener listener;
	
	public interface OnItemChangeListener {
		void onQuantityChanged();
		void onItemRemoved(CartItem item);
	}
	
	public CartAdapter(List<CartItem> cartItems, OnItemChangeListener listener) {
		this.cartItems = cartItems;
		this.listener = listener;
	}
	
	@NonNull
	@Override
	public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
		View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.cart_item, parent, false);
		return new ViewHolder(view);
	}
	
	@Override
	public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
		CartItem item = cartItems.get(position);
		holder.name.setText(item.getName());
		holder.price.setText("₹" + String.format("%.2f", item.getPrice()));
		holder.quantity.setText(String.valueOf(item.getQuantity()));
		holder.img.setImageResource(item.getImageRes());
		
		holder.btnPlus.setOnClickListener(v -> {
			item.incrementQuantity();
			holder.quantity.setText(String.valueOf(item.getQuantity()));
			listener.onQuantityChanged();
		});
		
		holder.btnMinus.setOnClickListener(v -> {
			if (item.getQuantity() > 1) {
				item.setQuantity(item.getQuantity() - 1);
				holder.quantity.setText(String.valueOf(item.getQuantity()));
				listener.onQuantityChanged();
			}
		});
		
		holder.btnRemove.setOnClickListener(v -> {
			cartItems.remove(item);
			listener.onItemRemoved(item);
			notifyDataSetChanged();
		});
	}
	
	@Override
	public int getItemCount() { return cartItems.size(); }
	
	public static class ViewHolder extends RecyclerView.ViewHolder {
		TextView name, price, quantity;
		ImageView img;
		Button btnPlus, btnMinus, btnRemove;
		
		public ViewHolder(@NonNull View itemView) {
			super(itemView);
			name = itemView.findViewById(R.id.cartItemName);
			price = itemView.findViewById(R.id.cartItemPrice);
			quantity = itemView.findViewById(R.id.cartItemQuantity);
			img = itemView.findViewById(R.id.cartItemImage);
			btnPlus = itemView.findViewById(R.id.btnPlus);
			btnMinus = itemView.findViewById(R.id.btnMinus);
			btnRemove = itemView.findViewById(R.id.btnRemove);
		}
	}
}
