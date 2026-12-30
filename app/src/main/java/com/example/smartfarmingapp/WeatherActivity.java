package com.example.smartfarmingapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.json.JSONArray;
import org.json.JSONObject;

public class WeatherActivity extends AppCompatActivity {
	
	// UI Elements
	EditText edtCity;
	ImageButton btnSearch;
	TextView txtCity, txtTemp, txtCondition, txtFeelsLike, txtHumidity, txtWind, txtPressure, txtVisibility, txtUV, txtRainChance;
	ImageView imgWeather;
	LinearLayout rootLayout;
	
	// Location
	FusedLocationProviderClient fusedLocationClient;
	
	// OpenWeather API Key
	String API_KEY = "YOUR_KEY_HERE"; // 🔴 Use your key
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_weather);
		
		// Link UI
		edtCity = findViewById(R.id.edtCity);
		btnSearch = findViewById(R.id.btnSearch); // search icon
		txtCity = findViewById(R.id.txtCity);
		txtTemp = findViewById(R.id.txtTemp);
		txtCondition = findViewById(R.id.txtCondition);
		txtFeelsLike = findViewById(R.id.txtFeelsLike);
		txtHumidity = findViewById(R.id.txtHumidity);
		txtWind = findViewById(R.id.txtWind);
		txtPressure = findViewById(R.id.txtPressure);
		txtVisibility = findViewById(R.id.txtVisibility);
		txtUV = findViewById(R.id.txtUV);
		txtRainChance = findViewById(R.id.txtRainChance);
		imgWeather = findViewById(R.id.imgWeather);
		rootLayout = findViewById(R.id.rootLayout);
		
		fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
		
		// 🔍 Search button click
		btnSearch.setOnClickListener(v -> {
			String city = edtCity.getText().toString().trim();
			if (!city.isEmpty()) {
				getWeatherByCity(city);
			} else {
				Toast.makeText(this, "Please enter a city name", Toast.LENGTH_SHORT).show();
			}
		});
		
		// Load weather by current location
		getLocationWeather();
	}
	
	// ================= LOCATION =================
	private void getLocationWeather() {
		if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
			ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
			return;
		}
		
		fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
			if (location != null) {
				double lat = location.getLatitude();
				double lon = location.getLongitude();
				getWeatherByLatLon(lat, lon);
				getUVandRain(lat, lon); // ✅ fetch UV + rain
			} else {
				getWeatherByCity("Mumbai"); // fallback
			}
		});
	}
	
	// ================= API CALLS =================
	private void getWeatherByCity(String city) {
		String url = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&units=metric&appid=" + API_KEY;
		
		JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
				response -> {
					try {
						JSONObject main = response.getJSONObject("main");
						JSONObject wind = response.getJSONObject("wind");
						JSONArray weatherArray = response.getJSONArray("weather");
						JSONObject weather = weatherArray.getJSONObject(0);
						
						String condition = weather.getString("main");
						double temp = main.getDouble("temp");
						double feels = main.getDouble("feels_like");
						int humidity = main.getInt("humidity");
						int pressure = main.getInt("pressure");
						double windSpeed = wind.getDouble("speed");
						int visibility = response.getInt("visibility");
						String cityName = response.getString("name");
						
						// Update UI
						txtCity.setText(cityName);
						txtTemp.setText((int) temp + "°");
						txtFeelsLike.setText("Feels like " + (int) feels + "°");
						txtHumidity.setText(humidity + "%");
						txtPressure.setText(pressure + " hPa");
						txtWind.setText((int) (windSpeed * 3.6) + " km/h");
						txtVisibility.setText((visibility / 1000) + " km");
						txtCondition.setText(condition);
						
						setWeatherIconAndTheme(condition);
						
						// ✅ get lat/lon for OneCall UV & rain
						JSONObject coord = response.getJSONObject("coord");
						double lat = coord.getDouble("lat");
						double lon = coord.getDouble("lon");
						getUVandRain(lat, lon);
						
					} catch (Exception e) {
						e.printStackTrace();
						Toast.makeText(this, "Parsing error", Toast.LENGTH_SHORT).show();
						txtUV.setText("--");
						txtRainChance.setText("0%");
					}
				},
				error -> {
					Toast.makeText(this, "City not found / API error", Toast.LENGTH_SHORT).show();
					txtUV.setText("--");
					txtRainChance.setText("0%");
				}
		);
		
		Volley.newRequestQueue(this).add(request);
	}
	
	private void getWeatherByLatLon(double lat, double lon) {
		String url = "https://api.openweathermap.org/data/2.5/weather?lat=" + lat + "&lon=" + lon + "&units=metric&appid=" + API_KEY;
		
		JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
				response -> {
					try {
						JSONObject main = response.getJSONObject("main");
						JSONObject wind = response.getJSONObject("wind");
						JSONArray weatherArray = response.getJSONArray("weather");
						JSONObject weather = weatherArray.getJSONObject(0);
						
						String condition = weather.getString("main");
						double temp = main.getDouble("temp");
						double feels = main.getDouble("feels_like");
						int humidity = main.getInt("humidity");
						int pressure = main.getInt("pressure");
						double windSpeed = wind.getDouble("speed");
						int visibility = response.getInt("visibility");
						String cityName = response.getString("name");
						
						// Update UI
						txtCity.setText(cityName);
						txtTemp.setText((int) temp + "°");
						txtFeelsLike.setText("Feels like " + (int) feels + "°");
						txtHumidity.setText(humidity + "%");
						txtPressure.setText(pressure + " hPa");
						txtWind.setText((int) (windSpeed * 3.6) + " km/h");
						txtVisibility.setText((visibility / 1000) + " km");
						txtCondition.setText(condition);
						
						setWeatherIconAndTheme(condition);
						
						getUVandRain(lat, lon); // ✅ fetch UV + rain
						
					} catch (Exception e) {
						e.printStackTrace();
						Toast.makeText(this, "Parsing error", Toast.LENGTH_SHORT).show();
						txtUV.setText("--");
						txtRainChance.setText("0%");
					}
				},
				error -> {
					Toast.makeText(this, "API error", Toast.LENGTH_SHORT).show();
					txtUV.setText("--");
					txtRainChance.setText("0%");
				}
		);
		
		Volley.newRequestQueue(this).add(request);
	}
	
	// ================= UV & Rain =================
	private void getUVandRain(double lat, double lon) {
		String url = "https://api.openweathermap.org/data/2.5/onecall?lat=" + lat + "&lon=" + lon +
				"&exclude=minutely,daily,alerts&units=metric&appid=" + API_KEY;
		
		JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
				response -> {
					try {
						// UV Index
						double uvi = response.getJSONObject("current").getDouble("uvi");
						txtUV.setText(String.valueOf(uvi));
						
						// Rain chance (first hour)
						JSONArray hourly = response.getJSONArray("hourly");
						double rainChance = 0;
						if (hourly.length() > 0) {
							rainChance = hourly.getJSONObject(0).optDouble("pop", 0) * 100;
						}
						txtRainChance.setText((int) rainChance + "%");
						
					} catch (Exception e) {
						e.printStackTrace();
						txtUV.setText("--");
						txtRainChance.setText("0%");
					}
				},
				error -> {
					txtUV.setText("--");
					txtRainChance.setText("0%");
				}
		);
		
		Volley.newRequestQueue(this).add(request);
	}
	
	// ================= THEME + ICON =================
	private void setWeatherIconAndTheme(String condition) {
		condition = condition.toLowerCase();
		
		switch (condition) {
			case "clear":
				imgWeather.setImageResource(R.drawable.ic_clear);
				rootLayout.setBackgroundResource(R.drawable.bg_clear);
				break;
			
			case "clouds":
				imgWeather.setImageResource(R.drawable.ic_cloudy);
				rootLayout.setBackgroundResource(R.drawable.bg_cloudy);
				break;
			
			case "rain":
			case "drizzle":
				imgWeather.setImageResource(R.drawable.ic_rain);
				rootLayout.setBackgroundResource(R.drawable.bg_rain);
				break;
			
			case "thunderstorm":
				imgWeather.setImageResource(R.drawable.ic_storm);
				rootLayout.setBackgroundResource(R.drawable.bg_storm);
				break;
			
			case "snow":
				imgWeather.setImageResource(R.drawable.ic_snow);
				rootLayout.setBackgroundResource(R.drawable.bg_snow);
				break;
			
			case "mist":
			case "fog":
			case "haze":
			case "smoke":
			case "dust":
			case "sand":
			case "ash":
				imgWeather.setImageResource(R.drawable.ic_mist); // new icon for fog/mist/haze/smoke/dust
				rootLayout.setBackgroundResource(R.drawable.bg_mist); // optional mist background
				break;
			
			case "squall":
			case "tornado":
				imgWeather.setImageResource(R.drawable.ic_storm); // tornado or squall uses storm icon
				rootLayout.setBackgroundResource(R.drawable.bg_storm);
				break;
			
			default:
				imgWeather.setImageResource(R.drawable.ic_cloudy); // fallback
				rootLayout.setBackgroundResource(R.drawable.bg_clear);
				break;
		}
	}
	
	
	// ================= PERMISSION =================
	@Override
	public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
		super.onRequestPermissionsResult(requestCode, permissions, grantResults);
		if (requestCode == 101 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
			getLocationWeather();
		}
	}
}
