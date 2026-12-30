package com.example.smartfarmingapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

public class MainActivity extends AppCompatActivity {
	
	// ===== DASHBOARD CARDS =====
	CardView cardLive, cardWeather, cardInfo, cardAI;
	
	// ===== USER =====
	TextView txtUserName;
	ImageView imgProfile;
	
	// ===== BOTTOM BAR =====
	View navHome, navAnalytics, navAI, navSettings;
	
	private DatabaseReference userRef;
	private ValueEventListener userListener;
	private SettingsManager settingsManager;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		settingsManager = SettingsManager.getInstance(this);
		settingsManager.applyLanguage(this);
		settingsManager.applyTheme();
		
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);
		
		// ================= FIND VIEWS =================
		
		txtUserName = findViewById(R.id.txtUserName);
		imgProfile = findViewById(R.id.imgProfile);
		
		cardLive = findViewById(R.id.cardLive);
		cardWeather = findViewById(R.id.cardWeather);
		cardInfo = findViewById(R.id.cardInfo);
		cardAI = findViewById(R.id.cardAI);
		
		navHome = findViewById(R.id.navHome);
		navAnalytics = findViewById(R.id.navAnalytics);
		navAI = findViewById(R.id.navAI);
		navSettings = findViewById(R.id.navSettings);
		
		// Set logo as profile image
		imgProfile.setImageResource(R.drawable.logo);
		
		// ================= FIREBASE AUTH & REALTIME SYNC =================
		
		FirebaseAuth auth = FirebaseAuth.getInstance();
		FirebaseUser currentUser = auth.getCurrentUser();
		
		SharedPreferences prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);
		String savedName = prefs.getString("username", "Farmer");
		txtUserName.setText(getString(R.string.welcome_farmer) + ", " + savedName);
		
		if (currentUser != null) {
			String uid = currentUser.getUid();
			userRef = FirebaseDatabase.getInstance().getReference("Users").child(uid);
			
			userListener = new ValueEventListener() {
				@Override
				public void onDataChange(@NonNull DataSnapshot snapshot) {
					if (snapshot.exists()) {
						String name = snapshot.child("name").getValue(String.class);
						if (name != null && !name.isEmpty()) {
							txtUserName.setText(getString(R.string.welcome_farmer) + ", " + name);
							prefs.edit().putString("username", name).apply();
						}
					}
				}
				@Override public void onCancelled(@NonNull DatabaseError error) {}
			};
			userRef.addValueEventListener(userListener);
		}
		
		// ================= CARD CLICKS =================
		
		cardLive.setOnClickListener(v -> {
				startActivity(new Intent(MainActivity.this, LiveDataActivity.class));
				overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
		});
		
		cardWeather.setOnClickListener(v -> {
				startActivity(new Intent(MainActivity.this, WeatherActivity.class));
				overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
		});
		
		cardAI.setOnClickListener(v -> {
				startActivity(new Intent(MainActivity.this, ShoppingMartActivity.class));
				overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
		});
		
		cardInfo.setOnClickListener(v -> {
				startActivity(new Intent(MainActivity.this, AboutActivity.class));
				overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
		});
		
		// ================= BOTTOM BAR =================
		
		navHome.setOnClickListener(v -> {
			// Already on Home
		});
		
		navAnalytics.setOnClickListener(v -> {
				startActivity(new Intent(MainActivity.this, PumpControlActivity.class));
				overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
		});
		
		navAI.setOnClickListener(v -> {
				startActivity(new Intent(MainActivity.this, AIModeActivity.class));
				overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
		});
		
		navSettings.setOnClickListener(v -> {
				startActivity(new Intent(MainActivity.this, SettingsActivity.class));
				overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
		});
		
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		if (userRef != null && userListener != null) {
			userRef.removeEventListener(userListener);
		}
	}

	@Override
	public void onBackPressed() {
		if (settingsManager.isConfirmExitEnabled()) {
			new AlertDialog.Builder(this)
					.setTitle("Exit Application")
					.setMessage("Are you sure you want to exit?")
					.setPositiveButton("Yes", (d, w) -> finishAffinity())
					.setNegativeButton("No", null)
					.show();
		} else {
			super.onBackPressed();
		}
	}
}