package com.example.smartfarmingapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class PumpControlActivity extends AppCompatActivity {
	
	private final String BLYNK_TOKEN = "YOUR_KEY_HERE";
	
	private SwitchCompat swFan, swPump, swShelter, swAutoIrr;
	private TextView statusFan, statusPump, statusShelter, statusAutoIrr;
	private View dotFan, dotPump, dotShelter, dotAutoIrr;

	private View navHome, navAnalytics, navAI, navSettings;
	
	private OkHttpClient client = new OkHttpClient();
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_pump_control);

		swFan = findViewById(R.id.switchFan);
		swPump = findViewById(R.id.switchPump);
		swShelter = findViewById(R.id.switchShelter);
		swAutoIrr = findViewById(R.id.switchAutoIrr);

		statusFan = findViewById(R.id.statusFan);
		statusPump = findViewById(R.id.statusPump);
		statusShelter = findViewById(R.id.statusShelter);
		statusAutoIrr = findViewById(R.id.statusAutoIrr);

		dotFan = findViewById(R.id.dotFan);
		dotPump = findViewById(R.id.dotPump);
		dotShelter = findViewById(R.id.dotShelter);
		dotAutoIrr = findViewById(R.id.dotAutoIrr);

		setupSwitch(swFan, "V7", statusFan, dotFan, "Cooling Fan", "ON", "OFF");
		setupSwitch(swPump, "V6", statusPump, dotPump, "Water Pump", "ON", "OFF");
		setupSwitch(swShelter, "V5", statusShelter, dotShelter, "Smart Shelter", "OPEN", "CLOSED");
		setupSwitch(swAutoIrr, "V8", statusAutoIrr, dotAutoIrr, "Auto Irrigation", "ENABLED", "DISABLED");

		navHome = findViewById(R.id.navHome);
		navAnalytics = findViewById(R.id.navAnalytics);
		navAI = findViewById(R.id.navAI);
		navSettings = findViewById(R.id.navSettings);
		
		setupBottomNav();
		applyFuturisticAnimations();
	}

	private void applyFuturisticAnimations() {
		// Header Slide down
		View header = findViewById(R.id.headerSection);
		header.setTranslationY(-300f);
		header.animate().translationY(0f).setDuration(800).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();

		// Cards Grid staggered entry
		GridLayout grid = findViewById(R.id.controlsGrid);
		if (grid != null) {
			for (int i = 0; i < grid.getChildCount(); i++) {
				View child = grid.getChildAt(i);
				child.setAlpha(0f);
				child.setTranslationY(100f);
				child.animate()
						.alpha(1f)
						.translationY(0f)
						.setDuration(600)
						.setStartDelay(200 + (i * 100))
						.start();
			}
		}

		// Bottom Bar
		View bottomBar = findViewById(R.id.bottomBar);
		bottomBar.setAlpha(0f);
		bottomBar.animate().alpha(1f).setDuration(800).setStartDelay(500).start();
	}
	
	private void setupBottomNav() {
		navHome.setOnClickListener(v -> {
			startActivity(new Intent(this, MainActivity.class));
			overridePendingTransition(R.anim.slide_in_right, R.anim.fade_in_zoom);
			finish();
		});
		
		navAnalytics.setOnClickListener(v -> {
			// Already here
		});
		
		navAI.setOnClickListener(v -> {
			startActivity(new Intent(this, AIModeActivity.class));
			overridePendingTransition(R.anim.slide_in_right, R.anim.fade_in_zoom);
			finish();
		});
		
		navSettings.setOnClickListener(v -> {
			startActivity(new Intent(this, SettingsActivity.class));
			overridePendingTransition(R.anim.slide_in_right, R.anim.fade_in_zoom);
			finish();
		});
	}
	
	private void setupSwitch(SwitchCompat sw, String pin,
	                         TextView statusView, View dotView,
	                         String name,
	                         String onText,
	                         String offText) {
		
		sw.setOnCheckedChangeListener((buttonView, isChecked) -> {
			sendToBlynk(pin, isChecked);
			statusView.setText(isChecked ? onText : offText);
			dotView.setBackgroundResource(isChecked ? R.drawable.status_on_dot : R.drawable.status_off_dot);
			
			// Small bounce animation on switch
			buttonView.animate().scaleX(1.1f).scaleY(1.1f).setDuration(100).withEndAction(() -> 
				buttonView.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start()
			).start();

			Toast.makeText(this, name + " " + (isChecked ? "ON" : "OFF"), Toast.LENGTH_SHORT).show();
		});
	}
	
	private void sendToBlynk(String pin, boolean state) {
		String value = state ? "1" : "0";
		String url = "https://blynk.cloud/external/api/update?token=" + BLYNK_TOKEN + "&" + pin + "=" + value;
		Request request = new Request.Builder().url(url).build();
		client.newCall(request).enqueue(new Callback() {
			@Override
			public void onFailure(Call call, IOException e) {
				runOnUiThread(() -> Toast.makeText(PumpControlActivity.this, "Network Error", Toast.LENGTH_SHORT).show());
			}
			@Override public void onResponse(Call call, Response response) { response.close(); }
		});
	}
}
