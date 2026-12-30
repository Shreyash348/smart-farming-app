package com.example.smartfarmingapp;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Locale;

public class WelcomeActivity extends AppCompatActivity {
	
	private static final String TAG = "WelcomeActivity";
	private static final int LOCATION_PERMISSION_REQUEST = 100;
	private static final String WEATHER_API_KEY = "YOUR_KEY_HERE";
	
	private FirebaseAuth mAuth;
	private SharedPreferences preferences;
	private FusedLocationProviderClient fusedLocationClient;
	
	private TextView txtLocation, txtWeather;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_welcome);
		
		txtLocation = findViewById(R.id.txtLocation);
		txtWeather = findViewById(R.id.txtWeather);
		
		// Default placeholders as in XML
		txtLocation.setText("Location: Fetching");
		txtWeather.setText("Weather: Fetching");
		
		// Initialize Firebase safely
		try {
			FirebaseApp.initializeApp(this);
			mAuth = FirebaseAuth.getInstance();
		} catch (Exception e) {
			Log.e(TAG, "Firebase initialization failed", e);
		}
		
		preferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
		fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
		
		// Request location permission if not granted
		if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
				|| ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
			ActivityCompat.requestPermissions(this,
					new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
					LOCATION_PERMISSION_REQUEST);
		} else {
			getLocationAndWeather();
		}
		
		// Navigate after 4 seconds
		new Handler().postDelayed(this::goNext, 4000);
	}
	
	@RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
	private void getLocationAndWeather() {
		try {
			fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
				if (location != null) {
					String cityName = getCityName(location);
					txtLocation.setText("Location: " + cityName);
					fetchWeather(location.getLatitude(), location.getLongitude());
				}
			});
		} catch (Exception e) {
			Log.e(TAG, "Location fetch error", e);
		}
	}
	
	private String getCityName(Location location) {
		try {
			Geocoder geocoder = new Geocoder(this, Locale.getDefault());
			List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
			if (addresses != null && !addresses.isEmpty()) {
				return addresses.get(0).getLocality();
			}
		} catch (Exception e) {
			Log.e(TAG, "Geocoder error", e);
		}
		return "Unknown";
	}
	
	private void fetchWeather(double lat, double lon) {
		new Thread(() -> {
			try {
				String urlStr = "https://api.openweathermap.org/data/2.5/weather?lat=" + lat +
						"&lon=" + lon +
						"&appid=" + WEATHER_API_KEY +
						"&units=metric";
				
				HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
				conn.setRequestMethod("GET");
				
				BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
				StringBuilder result = new StringBuilder();
				String line;
				while ((line = reader.readLine()) != null) {
					result.append(line);
				}
				reader.close();
				
				JSONObject json = new JSONObject(result.toString());
				JSONObject main = json.getJSONObject("main");
				double temp = main.getDouble("temp");
				String description = json.getJSONArray("weather").getJSONObject(0).getString("description");
				
				runOnUiThread(() -> txtWeather.setText("Weather: " + temp + "°C, " + description));
				
			} catch (Exception e) {
				Log.e(TAG, "Weather fetch error", e);
				runOnUiThread(() -> txtWeather.setText("Weather: Not available"));
			}
		}).start();
	}
	
	private void goNext() {
		try {
			if (mAuth != null && mAuth.getCurrentUser() != null && preferences.getBoolean("remember", false)) {
				startActivity(new Intent(this, MainActivity.class));
			} else {
				startActivity(new Intent(this, LoginActivity.class));
			}
		} catch (Exception e) {
			Log.e(TAG, "Navigation error", e);
			startActivity(new Intent(this, LoginActivity.class));
		}
		finish();
	}
	
	@Override
	public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
		super.onRequestPermissionsResult(requestCode, permissions, grantResults);
		if (requestCode == LOCATION_PERMISSION_REQUEST) {
			if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
				getLocationAndWeather();
			}
		}
	}
}
