package com.example.smartfarmingapp;

import android.os.Bundle;
import android.os.Handler;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.github.lzyzsd.circleprogress.ArcProgress;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;

public class LiveDataActivity extends AppCompatActivity {
	
	private final String BLYNK_TOKEN = "YOUR_KEY_HERE";
	
	private TextView txtTempLabel, txtHumidityLabel, txtMoistureValue, txtRainStatus, txtWaterLevel, txtProfileName;
	private ArcProgress gaugeTemp, gaugeHumidity;
	private Handler handler = new Handler();
	private Runnable runnable;
	
	private FirebaseAuth mAuth;
	private DatabaseReference dbRef;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_live_data);
		
		// ======= Initialize UI =======
		txtTempLabel = findViewById(R.id.txtTempLabel);
		txtHumidityLabel = findViewById(R.id.txtHumidityLabel);
		txtMoistureValue = findViewById(R.id.txtMoistureValue);
		txtRainStatus = findViewById(R.id.txtRainStatus);
		txtWaterLevel = findViewById(R.id.txtWaterLevel);
		txtProfileName = findViewById(R.id.txtProfileName);
		
		gaugeTemp = findViewById(R.id.gaugeTemp);
		gaugeHumidity = findViewById(R.id.gaugeHumidity);
		
		// ======= Firebase setup =======
		mAuth = FirebaseAuth.getInstance();
		dbRef = FirebaseDatabase.getInstance().getReference("Users"); // Make sure your DB path is "Users"
		
		loadUserName();
		
		// ======= Periodic sensor data fetch =======
		runnable = new Runnable() {
			@Override
			public void run() {
				fetchSensorData("V0", gaugeTemp, txtTempLabel, "Temperature", "°C");
				fetchSensorData("V1", gaugeHumidity, txtHumidityLabel, "Humidity", "%");
				fetchSensorData("V2", txtMoistureValue, "Soil Moisture: ", " %");
				fetchSensorData("V3", txtRainStatus, "Rain Level: ", "");
				fetchSensorData("V4", txtWaterLevel, "Tank Distance: ", " cm");
				
				handler.postDelayed(this, 5000); // every 5 seconds
			}
		};
		handler.post(runnable);
	}
	
	// ======= Load Firebase username =======
	private void loadUserName() {
		if (mAuth.getCurrentUser() != null) {
			String uid = mAuth.getCurrentUser().getUid();
			dbRef.child(uid).child("name").get().addOnCompleteListener(task -> {
				if (task.isSuccessful() && task.getResult() != null) {
					String username = task.getResult().getValue(String.class);
					txtProfileName.setText(username != null ? username : "User");
				} else {
					txtProfileName.setText("User");
				}
			});
		} else {
			txtProfileName.setText("Guest");
		}
	}
	
	// ======= Fetch numeric sensors and update ArcProgress + TextView =======
	private void fetchSensorData(String pin, ArcProgress gauge, TextView labelView, String label, String unit) {
		OkHttpClient client = new OkHttpClient();
		String url = "https://blynk.cloud/external/api/get?token=" + BLYNK_TOKEN + "&" + pin;
		
		Request request = new Request.Builder().url(url).build();
		client.newCall(request).enqueue(new Callback() {
			@Override
			public void onFailure(Call call, IOException e) { e.printStackTrace(); }
			
			@Override
			public void onResponse(Call call, Response response) throws IOException {
				if (response.isSuccessful() && response.body() != null) {
					String valueStr = response.body().string().trim();
					response.close();
					try {
						float value = Float.parseFloat(valueStr);
						runOnUiThread(() -> {
							gauge.setProgress((int) value);
							labelView.setText(label + ": " + value + unit);
						});
					} catch (NumberFormatException e) {
						// handle non-numeric
					}
				}
			}
		});
	}
	
	// ======= Fetch string sensors =======
	private void fetchSensorData(String pin, TextView targetTextView, String prefix, String suffix) {
		OkHttpClient client = new OkHttpClient();
		String url = "https://blynk.cloud/external/api/get?token=" + BLYNK_TOKEN + "&" + pin;
		
		Request request = new Request.Builder().url(url).build();
		client.newCall(request).enqueue(new Callback() {
			@Override
			public void onFailure(Call call, IOException e) { e.printStackTrace(); }
			
			@Override
			public void onResponse(Call call, Response response) throws IOException {
				if (response.isSuccessful() && response.body() != null) {
					String value = response.body().string().trim();
					response.close();
					runOnUiThread(() -> targetTextView.setText(prefix + value + suffix));
				}
			}
		});
	}
	
	@Override
	protected void onDestroy() {
		super.onDestroy();
		handler.removeCallbacks(runnable);
	}
}
