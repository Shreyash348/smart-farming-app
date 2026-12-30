package com.example.smartfarmingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ShoppingMartActivity extends AppCompatActivity {
	
	private TextView txtCart;
	private Button btnCheckout;
	private List<ProductModel> allProducts;
	private List<ProductModel> filteredList;
	private ProductAdapter adapter;
	
	private List<CartItem> cartList = new ArrayList<>();
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_shopping_mart);
		
		txtCart = findViewById(R.id.cartStatus);
		RecyclerView recyclerView = findViewById(R.id.productRecyclerView);
		SearchView searchView = findViewById(R.id.searchView);
		btnCheckout = findViewById(R.id.btnCheckout);
		
		recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
		
		allProducts = new ArrayList<>();
		loadProfessionalInventory();
		filteredList = new ArrayList<>(allProducts);
		
		adapter = new ProductAdapter(filteredList, product -> addToCart(product));
		recyclerView.setAdapter(adapter);
		
		// ---------------- Search Fix ----------------
		searchView.setIconifiedByDefault(false); // clickable anywhere
		searchView.setFocusable(true);
		searchView.setFocusableInTouchMode(true);
		searchView.requestFocus();
		searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
			@Override
			public boolean onQueryTextSubmit(String query) {
				filterProducts(query);
				return true;
			}
			
			@Override
			public boolean onQueryTextChange(String newText) {
				filterProducts(newText);
				return true;
			}
		});
		
		btnCheckout.setOnClickListener(v -> {
			if (cartList.isEmpty()) {
				Toast.makeText(this, "Cart is empty!", Toast.LENGTH_SHORT).show();
				return;
			}
			
			Intent intent = new Intent(this, CartActivity.class);
			intent.putExtra("CART_LIST", new ArrayList<>(cartList));
			startActivity(intent);
		});
	}
	
	private void filterProducts(String text) {
		filteredList.clear();
		if (text.isEmpty()) {
			filteredList.addAll(allProducts);
		} else {
			String lower = text.toLowerCase();
			for (ProductModel item : allProducts) {
				if (item.name.toLowerCase().contains(lower)) {
					filteredList.add(item);
				}
			}
		}
		adapter.notifyDataSetChanged();
	}
	
	private void addToCart(ProductModel p) {
		double price = Double.parseDouble(p.price.replaceAll("[^\\d.]", ""));
		boolean found = false;
		for (CartItem item : cartList) {
			if (item.getName().equals(p.name)) {
				item.incrementQuantity();
				found = true;
				Toast.makeText(this, "Quantity updated", Toast.LENGTH_SHORT).show();
				break;
			}
		}
		
		if (!found) {
			cartList.add(new CartItem(p.name, price, 1, p.imageRes));
			Toast.makeText(this, p.name + " added to cart", Toast.LENGTH_SHORT).show();
		}
		updateCartCount();
	}
	
	private void updateCartCount() {
		int count = 0;
		for (CartItem c : cartList) count += c.getQuantity();
		txtCart.setText("Cart: " + count);
	}
	
	private void loadProfessionalInventory() {
		allProducts.add(new ProductModel("Hybrid Tomato Seeds", "₹120", R.drawable.hybrid_to));
		allProducts.add(new ProductModel("Premium Wheat Seeds", "₹450", R.drawable.wheat));
		allProducts.add(new ProductModel("Corn Seeds (1kg)", "₹210", R.drawable.corn_seeds));
		allProducts.add(new ProductModel("Nano Urea (500ml)", "₹240", R.drawable.nano_urea));
		allProducts.add(new ProductModel("Organic Compost (5kg)", "₹320", R.drawable.compost));
		allProducts.add(new ProductModel("NPK 19:19:19", "₹180", R.drawable.npk));
		allProducts.add(new ProductModel("Garden Hand Trowel", "₹150", R.drawable.trowel));
		allProducts.add(new ProductModel("16L Sprayer Pump", "₹1250", R.drawable.pump));
		allProducts.add(new ProductModel("Moisture Sensor Pro", "₹450", R.drawable.sensor));
		allProducts.add(new ProductModel("Pruning Shears", "₹290", R.drawable.shears));
	}
	
	// ---------------- Models ----------------
	public static class ProductModel {
		String name, price;
		int imageRes;
		
		ProductModel(String name, String price, int imageRes) {
			this.name = name;
			this.price = price;
			this.imageRes = imageRes;
		}
	}
	
	// ---------------- Adapter ----------------
	public static class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {
		
		private final List<ProductModel> products;
		private final OnItemClickListener listener;
		
		public interface OnItemClickListener { void onAddClick(ProductModel product); }
		
		public ProductAdapter(List<ProductModel> products, OnItemClickListener listener) {
			this.products = products;
			this.listener = listener;
		}
		
		@Override
		public ViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
			android.view.View view = android.view.LayoutInflater.from(parent.getContext())
					.inflate(R.layout.item_product, parent, false);
			return new ViewHolder(view);
		}
		
		@Override
		public void onBindViewHolder(ViewHolder holder, int position) {
			ProductModel p = products.get(position);
			holder.name.setText(p.name);
			holder.price.setText(p.price);
			holder.img.setImageResource(p.imageRes);
			holder.btn.setOnClickListener(v -> listener.onAddClick(p));
		}
		
		@Override
		public int getItemCount() { return products.size(); }
		
		public static class ViewHolder extends RecyclerView.ViewHolder {
			android.widget.TextView name, price;
			android.widget.ImageView img;
			android.widget.Button btn;
			
			public ViewHolder(android.view.View itemView) {
				super(itemView);
				name = itemView.findViewById(R.id.productName);
				price = itemView.findViewById(R.id.productPrice);
				img = itemView.findViewById(R.id.productImage);
				btn = itemView.findViewById(R.id.btnAddToCart);
			}
		}
	}
}
