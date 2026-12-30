package com.example.smartfarmingapp;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class SettingsActivity extends AppCompatActivity {
	
	private SettingsManager settingsManager;
	
	private SwitchMaterial cbDarkTheme, cbNotifications, cbSync, cbKeepScreen;
	
	private Button btnReset, btnBackup, btnRestore, btnLogout;
	private TextView txtUserName, txtUserEmail, txtCurrentLanguage;
	private ImageButton btnEditProfile;
	private View layoutLanguage;
	
	// Bottom Navigation
	private View navHome, navAnalytics, navAI, navSettings;
	
	private DatabaseReference dbSettings, dbUsers;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		
		settingsManager = SettingsManager.getInstance(this);
		settingsManager.applyLanguage(this);
		settingsManager.applyTheme();
		
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_settings);
		
		dbSettings = FirebaseDatabase.getInstance().getReference("usersettings");
		dbUsers = FirebaseDatabase.getInstance().getReference("Users");
		
		bindViews();
		loadUserInfo();
		loadSwitchStates();
		setupListeners();
		setupBottomNav();
		applyFuturisticAnimations();
		
		settingsManager.applyAllSettings(this);
	}
	
	private void bindViews() {
		
		txtUserName = findViewById(R.id.txtUserName);
		txtUserEmail = findViewById(R.id.txtUserEmail);
		btnEditProfile = findViewById(R.id.btnEditProfile);
		
		layoutLanguage = findViewById(R.id.layoutLanguage);
		txtCurrentLanguage = findViewById(R.id.txtCurrentLanguage);
		
		cbDarkTheme = findViewById(R.id.cb_dark_theme);
		cbNotifications = findViewById(R.id.cb_notifications);
		cbSync = findViewById(R.id.cb_auto_sync);
		cbKeepScreen = findViewById(R.id.cb_keep_screen_on);
		
		btnBackup = findViewById(R.id.btn_backup);
		btnRestore = findViewById(R.id.btn_restore);
		btnReset = findViewById(R.id.btn_reset);
		btnLogout = findViewById(R.id.btnLogout);
		
		navHome = findViewById(R.id.navHome);
		navAnalytics = findViewById(R.id.navAnalytics);
		navAI = findViewById(R.id.navAI);
		navSettings = findViewById(R.id.navSettings);

		updateLanguageText();
	}

	private void updateLanguageText() {
		String lang = settingsManager.getString("language", "en");
		switch (lang) {
			case "hi": txtCurrentLanguage.setText(R.string.hindi); break;
			case "mr": txtCurrentLanguage.setText(R.string.marathi); break;
			default: txtCurrentLanguage.setText(R.string.english); break;
		}
	}

	private void applyFuturisticAnimations() {
		// Header Slide down
		View header = findViewById(R.id.headerSettings);
		header.setTranslationY(-300f);
		header.animate().translationY(0f).setDuration(800).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();

		// Cards Fade in Zoom with delay
		View profileCard = findViewById(R.id.txtUserName).getParent().getParent().getParent() instanceof androidx.cardview.widget.CardView ? (View)findViewById(R.id.txtUserName).getParent().getParent().getParent() : null;
		
		// Fix animation logic to avoid complex hierarchy traversal
		View container = findViewById(R.id.cb_dark_theme).getParent() instanceof View ? (View)findViewById(R.id.cb_dark_theme).getParent() : null;
		if (container != null) {
			container.setAlpha(0f);
			container.animate().alpha(1f).setDuration(800).setStartDelay(300).start();
		}
		
		btnLogout.setTranslationY(100f);
		btnLogout.animate().translationY(0f).alpha(1f).setDuration(600).setStartDelay(500).start();
	}
	
	private void setupBottomNav() {
		navHome.setOnClickListener(v -> {
			startActivity(new Intent(this, MainActivity.class));
			overridePendingTransition(R.anim.slide_in_right, R.anim.fade_in_zoom);
			finish();
		});
		
		navAnalytics.setOnClickListener(v -> {
			startActivity(new Intent(this, PumpControlActivity.class));
			overridePendingTransition(R.anim.slide_in_right, R.anim.fade_in_zoom);
			finish();
		});
		
		navAI.setOnClickListener(v -> {
			startActivity(new Intent(this, AIModeActivity.class));
			overridePendingTransition(R.anim.slide_in_right, R.anim.fade_in_zoom);
			finish();
		});
		
		navSettings.setOnClickListener(v -> {
			// Already here
		});
	}
	
	private void loadUserInfo() {
		
		FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
		
		if (user != null) {
			String uid = user.getUid();
			dbUsers.child(uid).child("name").get().addOnCompleteListener(task -> {
				if (task.isSuccessful() && task.getResult().exists()) {
					String name = task.getResult().getValue(String.class);
					txtUserName.setText(name);
				} else {
					txtUserName.setText(user.getDisplayName() != null ? user.getDisplayName() : getString(R.string.farmer_name));
				}
			});
			txtUserEmail.setText(user.getEmail());
		} else {
			txtUserName.setText("Guest User");
			txtUserEmail.setText("Not Logged In");
		}
		
		btnEditProfile.setOnClickListener(v -> showEditNameDialog());
	}
	
	private void loadSwitchStates() {
		cbDarkTheme.setChecked(settingsManager.getBoolean("dark", false));
		cbNotifications.setChecked(settingsManager.getBoolean("notify", true));
		cbSync.setChecked(settingsManager.getBoolean("sync", true));
		cbKeepScreen.setChecked(settingsManager.getBoolean("keepscreen", false));
	}
	
	private void setupListeners() {
		setSwitch(cbDarkTheme, "dark");
		setSwitch(cbNotifications, "notify");
		setSwitch(cbSync, "sync");
		
		cbKeepScreen.setOnCheckedChangeListener((b, v) -> {
			settingsManager.setBoolean("keepscreen", v);
			settingsManager.applyKeepScreen(this);
		});

		layoutLanguage.setOnClickListener(v -> showLanguageDialog());
		
		btnBackup.setOnClickListener(v -> backupToFirebase());
		btnRestore.setOnClickListener(v -> restoreFromFirebase());
		btnReset.setOnClickListener(v -> resetAll());
		btnLogout.setOnClickListener(v -> {
			FirebaseAuth.getInstance().signOut();
			Intent intent = new Intent(this, LoginActivity.class);
			startActivity(intent);
			overridePendingTransition(R.anim.fade_in_zoom, R.anim.slide_up_fade);
			finishAffinity();
		});
	}

	private void showLanguageDialog() {
		String[] languages = {getString(R.string.english), getString(R.string.hindi), getString(R.string.marathi)};
		String[] codes = {"en", "hi", "mr"};
		
		int current = 0;
		String currentCode = settingsManager.getString("language", "en");
		for (int i = 0; i < codes.length; i++) {
			if (codes[i].equals(currentCode)) current = i;
		}

		new AlertDialog.Builder(this)
				.setTitle(R.string.select_language)
				.setSingleChoiceItems(languages, current, (dialog, which) -> {
					settingsManager.setString("language", codes[which]);
					dialog.dismiss();
					recreateApp();
				})
				.show();
	}

	private void recreateApp() {
		Intent intent = new Intent(this, MainActivity.class);
		intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
		startActivity(intent);
		finish();
	}
	
	private void setSwitch(SwitchMaterial sw, String key) {
		sw.setOnCheckedChangeListener((b, v) ->
				settingsManager.setBoolean(key, v)
		);
	}
	
	private void resetAll() {
		settingsManager.getPrefs().edit().clear().apply();
		recreate();
		Toast.makeText(this, "All settings reset", Toast.LENGTH_SHORT).show();
	}
	
	private void showEditNameDialog() {
		FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
		if (user == null) return;
		
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setTitle("Edit Name");
		
		EditText input = new EditText(this);
		input.setInputType(InputType.TYPE_CLASS_TEXT);
		input.setText(txtUserName.getText().toString());
		builder.setView(input);
		
		builder.setPositiveButton("Save", (d, w) -> {
			String newName = input.getText().toString().trim();
			if (newName.isEmpty()) {
				Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
				return;
			}
			
			// 1. Update Firebase Auth Profile
			UserProfileChangeRequest request = new UserProfileChangeRequest.Builder()
							.setDisplayName(newName)
							.build();
			
			user.updateProfile(request).addOnCompleteListener(task -> {
				if (task.isSuccessful()) {
					// 2. Update Firebase Realtime Database
					dbUsers.child(user.getUid()).child("name").setValue(newName)
							.addOnCompleteListener(dbTask -> {
								if (dbTask.isSuccessful()) {
									txtUserName.setText(newName);
									Toast.makeText(this, "Name Updated Everywhere", Toast.LENGTH_SHORT).show();
								}
							});
				}
			});
		});
		
		builder.setNegativeButton("Cancel", null);
		builder.show();
	}
	
	private void backupToFirebase() {
		FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
		if (user == null) return;
		
		Map<String, Object> data = new HashMap<>();
		data.put("settings", settingsManager.getPrefs().getAll());
		
		dbSettings.child(user.getUid()).setValue(data);
		Toast.makeText(this, "Backup Successful ☁", Toast.LENGTH_SHORT).show();
	}
	
	private void restoreFromFirebase() {
		FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
		if (user == null) return;
		
		dbSettings.child(user.getUid()).child("settings").get()
				.addOnCompleteListener(task -> {
					if (task.isSuccessful() && task.getResult().exists()) {
						Map<String, Object> data = (Map<String, Object>) task.getResult().getValue();
						if (data == null) return;
						for (String key : data.keySet()) {
							Object value = data.get(key);
							if (value instanceof Boolean) {
								settingsManager.setBoolean(key, (Boolean) value);
							}
						}
						recreate();
						Toast.makeText(this, "Restore Successful", Toast.LENGTH_SHORT).show();
					}
				});
	}
}