package com.example.smartfarmingapp;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.database.FirebaseDatabase;

import java.util.Locale;

public class SettingsManager {
	
	private static SettingsManager instance;
	private final SharedPreferences prefs;
	private final Context context;
	
	private SettingsManager(Context ctx) {
		context = ctx.getApplicationContext();
		prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE);
	}
	
	public static synchronized SettingsManager getInstance(Context ctx) {
		if (instance == null) {
			instance = new SettingsManager(ctx);
		}
		return instance;
	}
	
	// ========================= SAVE =========================
	
	public void setBoolean(String key, boolean value) {
		prefs.edit().putBoolean(key, value).apply();
		applySetting(key);
	}
	
	public boolean getBoolean(String key, boolean def) {
		return prefs.getBoolean(key, def);
	}
	
	public void setString(String key, String value) {
		prefs.edit().putString(key, value).apply();
		applySetting(key);
	}
	
	public String getString(String key, String def) {
		return prefs.getString(key, def);
	}
	
	public SharedPreferences getPrefs() {
		return prefs;
	}
	
	// ========================= APPLY ALL =========================
	
	public void applyAllSettings(Activity activity) {
		applyTheme();
		applySync();
		applyKeepScreen(activity);
		applyLanguage(activity);
	}
	
	// ========================= APPLY SINGLE =========================
	
	private void applySetting(String key) {
		
		switch (key) {
			
			case "dark":
				applyTheme();
				break;
			
			case "sync":
				applySync();
				break;
		}
	}
	
	// ========================= THEME =========================
	
	public void applyTheme() {
		boolean dark = prefs.getBoolean("dark", false);
		
		AppCompatDelegate.setDefaultNightMode(
				dark ? AppCompatDelegate.MODE_NIGHT_YES
						: AppCompatDelegate.MODE_NIGHT_NO
		);
	}
	
	// ========================= SYNC =========================
	
	public void applySync() {
		boolean sync = prefs.getBoolean("sync", true);
		
		if (sync)
			FirebaseDatabase.getInstance().goOnline();
		else
			FirebaseDatabase.getInstance().goOffline();
	}
	
	// ========================= KEEP SCREEN =========================
	
	public void applyKeepScreen(Activity activity) {
		
		boolean keep = prefs.getBoolean("keepscreen", false);
		
		if (keep) {
			activity.getWindow().addFlags(
					WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
			);
		} else {
			activity.getWindow().clearFlags(
					WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
			);
		}
	}

	// ========================= LANGUAGE =========================

	public void applyLanguage(Context context) {
		String langCode = prefs.getString("language", "en");
		Locale locale = new Locale(langCode);
		Locale.setDefault(locale);
		Resources resources = context.getResources();
		Configuration config = resources.getConfiguration();
		config.setLocale(locale);
		context.createConfigurationContext(config);
		resources.updateConfiguration(config, resources.getDisplayMetrics());
	}
	
	// ========================= TEMPERATURE =========================
	
	public String formatTemperature(double tempC) {
		
		if (prefs.getBoolean("celsius", true)) {
			return String.format(Locale.getDefault(), "%.1f °C", tempC);
		} else {
			double f = (tempC * 9 / 5) + 32;
			return String.format(Locale.getDefault(), "%.1f °F", f);
		}
	}
	
	// ========================= NOTIFICATIONS =========================
	
	public boolean isNotificationsEnabled() {
		return prefs.getBoolean("notify", true);
	}
	
	// ========================= SOUND =========================
	
	public boolean isSoundEnabled() {
		return prefs.getBoolean("sound", true);
	}
	
	// ========================= CONFIRM EXIT =========================
	
	public boolean isConfirmExitEnabled() {
		return prefs.getBoolean("confirmexit", true);
	}
}