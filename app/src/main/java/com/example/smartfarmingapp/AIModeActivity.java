package com.example.smartfarmingapp;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.provider.MediaStore;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AIModeActivity extends AppCompatActivity {
	
	private EditText edtMessage;
	private ImageButton btnSend, btnPlus, btnMic, btnClear, btnMenu;
	private ProgressBar progress;
	private LinearLayout chatContainer, historyContainer;
	private ScrollView chatScroll;
	private DrawerLayout drawerLayout;
	private Button btnNewChat;
	
	private View navHome, navAnalytics, navAI, navSettings;
	
	private static final int REQ_GALLERY = 102;
	private static final int REQUEST_MIC_PERMISSION = 200;
	
	private SpeechRecognizer speechRecognizer;
	private Intent speechIntent;
	
	private JSONArray currentChatHistory = new JSONArray();
	private String currentSessionId;

	// Note: Without an API Key, the AI functionality will not work.
	// Please insert your own OpenRouter key here.
	private final String API_KEY = "YOUR_KEY_HERE";

	// List of models to rotate through if one is busy
	private final String[] MODELS = {
			"openai/gpt-4o-mini",
			"google/gemini-2.0-flash-lite-preview-02-05:free",
			"meta-llama/llama-3.1-8b-instruct:free",
			"qwen/qwen-2.5-7b-instruct:free",
			"google/gemini-flash-1.5-8b:free",
			"mistralai/mistral-7b-instruct:free",
			"microsoft/phi-3-mini-128k-instruct:free",
			"deepseek/deepseek-r1:free"
	};

	private SharedPreferences chatPrefs;
	private static final String CHAT_STORAGE = "MultiChatStorage";
	private String userName;

	private boolean isRequesting = false;
	private OkHttpClient client;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		SettingsManager settingsManager = SettingsManager.getInstance(this);
		settingsManager.applyLanguage(this);
		settingsManager.applyTheme();
		
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_aimode);

		// Initialize OkHttp for better networking
		client = new OkHttpClient.Builder()
				.connectTimeout(15, TimeUnit.SECONDS)
				.readTimeout(15, TimeUnit.SECONDS)
				.build();
		
		chatPrefs = getSharedPreferences(CHAT_STORAGE, MODE_PRIVATE);
		SharedPreferences userPrefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);
		userName = userPrefs.getString("username", getString(R.string.farmer_name));
		
		drawerLayout = findViewById(R.id.drawerLayout);
		btnMenu = findViewById(R.id.btnMenu);
		btnNewChat = findViewById(R.id.btnNewChat);
		historyContainer = findViewById(R.id.historyContainer);
		edtMessage = findViewById(R.id.edtMessage);
		btnSend = findViewById(R.id.btnSend);
		btnPlus = findViewById(R.id.btnPlus);
		btnMic = findViewById(R.id.btnMic);
		btnClear = findViewById(R.id.btnClear);
		progress = findViewById(R.id.progress);
		chatContainer = findViewById(R.id.chatContainer);
		chatScroll = findViewById(R.id.chatScroll);
		navHome = findViewById(R.id.navHome);
		navAnalytics = findViewById(R.id.navAnalytics);
		navAI = findViewById(R.id.navAI);
		navSettings = findViewById(R.id.navSettings);
		
		setupBottomNav();
		setupDrawer();
		
		String lastSid = chatPrefs.getString("last_session_id", "");
		if (lastSid.isEmpty()) createNewSession();
		else loadSession(lastSid);
		
		refreshHistoryList();
		
		btnSend.setOnClickListener(v -> {
			if (isRequesting) return;
			String question = edtMessage.getText().toString().trim();
			if (!question.isEmpty()) {
				edtMessage.setText("");
				askAI(question);
			}
		});
		
		btnPlus.setOnClickListener(v -> {
			if (isRequesting) return;
			Intent pick = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
			startActivityForResult(pick, REQ_GALLERY);
		});
		
		btnClear.setOnClickListener(v -> confirmDeleteCurrentChat());
		setupVoiceInput();
	}

	private void setupDrawer() {
		btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(Gravity.LEFT));
		btnNewChat.setOnClickListener(v -> {
			createNewSession();
			drawerLayout.closeDrawers();
		});
	}

	private void createNewSession() {
		currentSessionId = UUID.randomUUID().toString();
		currentChatHistory = new JSONArray();
		resetSystemPrompt();
		chatContainer.removeAllViews();
		saveCurrentSession();
		chatPrefs.edit().putString("last_session_id", currentSessionId).apply();
		refreshHistoryList();
	}

	private void resetSystemPrompt() {
		try {
			JSONObject sys = new JSONObject();
			sys.put("role", "system");
			sys.put("content", "You are a specialized AI for Farming and Agriculture only. Rules: 1. You ONLY talk about farming, crops, soil, pests, and agriculture. 2. If the user asks about growing a crop or what to do if a crop is infected, you MUST provide exactly 7 numbered points covering the solution. 3. Do NOT respond to any non-farming topics. 4. Keep conversations professional and strictly agricultural.");
			currentChatHistory.put(sys);
		} catch (Exception ignored) {}
	}

	private void loadSession(String sessionId) {
		String sessionData = chatPrefs.getString("session_" + sessionId, "");
		if (sessionData.isEmpty()) { createNewSession(); return; }
		try {
			JSONObject sessionObj = new JSONObject(sessionData);
			currentSessionId = sessionId;
			currentChatHistory = sessionObj.getJSONArray("history");
			chatContainer.removeAllViews();
			for (int i = 0; i < currentChatHistory.length(); i++) {
				JSONObject msg = currentChatHistory.getJSONObject(i);
				String role = msg.getString("role");
				String content = msg.optString("content");
				if (role.equals("user")) {
					if (content.contains("[IMAGE]")) appendChat(userName, "Image shared", false, content.replace("[IMAGE]", ""));
					else appendChat(userName, content, false, null);
				} else if (role.equals("assistant")) {
					appendChat(getString(R.string.ai_assistant), beautifyText(content), true, null);
				}
			}
			chatPrefs.edit().putString("last_session_id", currentSessionId).apply();
		} catch (Exception e) { createNewSession(); }
	}

	private void saveCurrentSession() {
		try {
			JSONObject sessionObj = new JSONObject();
			sessionObj.put("id", currentSessionId);
			String title = "New Chat";
			for (int i = 0; i < currentChatHistory.length(); i++) {
				JSONObject msg = currentChatHistory.getJSONObject(i);
				if (msg.getString("role").equals("user")) {
					String content = msg.optString("content");
					if (!content.contains("[IMAGE]")) {
						title = content.length() > 25 ? content.substring(0, 22) + "..." : content;
						break;
					}
				}
			}
			sessionObj.put("title", title);
			sessionObj.put("history", currentChatHistory);
			chatPrefs.edit().putString("session_" + currentSessionId, sessionObj.toString()).apply();
		} catch (Exception ignored) {}
	}

	private JSONArray getCleanHistoryForAPI() {
		JSONArray clean = new JSONArray();
		try {
			if (currentChatHistory.length() > 0) {
				JSONObject first = currentChatHistory.getJSONObject(0);
				if ("system".equals(first.optString("role"))) clean.put(first);
			}
			int start = Math.max(0, currentChatHistory.length() - 4);
			for (int i = start; i < currentChatHistory.length(); i++) {
				JSONObject msg = currentChatHistory.getJSONObject(i);
				if ("system".equals(msg.optString("role"))) continue;
				JSONObject cleanMsg = new JSONObject();
				cleanMsg.put("role", msg.optString("role"));
				String text = msg.optString("content");
				cleanMsg.put("content", text.startsWith("[IMAGE]") ? "User shared an image." : text);
				clean.put(cleanMsg);
			}
		} catch (Exception ignored) {}
		return clean;
	}

	private void askAI(String question) {
		isRequesting = true;
		progress.setVisibility(View.VISIBLE);
		appendChat(userName, question, false, null);
		try {
			JSONObject userMsg = new JSONObject();
			userMsg.put("role", "user");
			userMsg.put("content", question);
			currentChatHistory.put(userMsg);
			saveCurrentSession();
		} catch (Exception ignored) {}
		tryNextModel(0);
	}

	private void tryNextModel(final int index) {
		if (index >= MODELS.length) {
			runOnUiThread(() -> {
				isRequesting = false;
				progress.setVisibility(View.GONE);
				Toast.makeText(this, "All AI models are busy. Try again soon.", Toast.LENGTH_LONG).show();
			});
			return;
		}

		try {
			JSONObject body = new JSONObject();
			body.put("model", MODELS[index]);
			body.put("messages", getCleanHistoryForAPI());

			Request request = new Request.Builder()
					.url("https://openrouter.ai/api/v1/chat/completions")
					.post(RequestBody.create(body.toString(), MediaType.parse("application/json; charset=utf-8")))
					.addHeader("Authorization", "Bearer " + API_KEY)
					.addHeader("HTTP-Referer", "https://smartfarming.app")
					.addHeader("X-Title", "Smart Farming Assistant")
					.build();

			client.newCall(request).enqueue(new Callback() {
				@Override
				public void onFailure(@NonNull Call call, @NonNull IOException e) { tryNextModel(index + 1); }

				@Override
				public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
					String respBody = response.body() != null ? response.body().string() : "";
					if (response.isSuccessful() && !respBody.isEmpty()) {
						try {
							JSONObject res = new JSONObject(respBody);
							String reply = res.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
							JSONObject aiMsg = new JSONObject();
							aiMsg.put("role", "assistant");
							aiMsg.put("content", reply);
							currentChatHistory.put(aiMsg);
							saveCurrentSession();
							runOnUiThread(() -> {
								isRequesting = false;
								progress.setVisibility(View.GONE);
								appendChat(getString(R.string.ai_assistant), beautifyText(reply), true, null);
								refreshHistoryList();
							});
						} catch (Exception e) { tryNextModel(index + 1); }
					} else {
						response.close();
						tryNextModel(index + 1);
					}
				}
			});
		} catch (Exception e) { tryNextModel(index + 1); }
	}

	private void analyzePlantImage(Bitmap bitmap) {
		isRequesting = true;
		progress.setVisibility(View.VISIBLE);
		String base64 = bitmapToBase64(bitmap);
		appendChat(userName, "Analyzing image...", false, base64);
		
		try {
			JSONArray contents = new JSONArray();
			JSONObject t = new JSONObject(); t.put("type", "text"); t.put("text", "Identify this crop and any diseases. Provide your advice in exactly 7 numbered points.");
			JSONObject i = new JSONObject(); i.put("type", "image_url"); 
			JSONObject u = new JSONObject(); u.put("url", "data:image/jpeg;base64," + base64);
			i.put("image_url", u);
			contents.put(t).put(i);

			JSONObject body = new	 JSONObject();
			body.put("model", "openai/gpt-4o-mini");
			JSONArray msgs = new JSONArray();
			JSONObject m = new JSONObject(); m.put("role", "user"); m.put("content", contents);
			msgs.put(m);
			body.put("messages", msgs);

			Request req = new Request.Builder()
					.url("https://openrouter.ai/api/v1/chat/completions")
					.post(RequestBody.create(body.toString(), MediaType.parse("application/json; charset=utf-8")))
					.addHeader("Authorization", "Bearer " + API_KEY)
					.addHeader("HTTP-Referer", "https://smartfarming.app")
					.build();

			client.newCall(req).enqueue(new Callback() {
				@Override
				public void onFailure(@NonNull Call call, @NonNull IOException e) {
					runOnUiThread(() -> { isRequesting = false; progress.setVisibility(View.GONE); Toast.makeText(AIModeActivity.this, "Network Error", Toast.LENGTH_SHORT).show(); });
				}
				@Override
				public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
					if (response.isSuccessful() && response.body() != null) {
						try {
							JSONObject res = new JSONObject(response.body().string());
							String reply = res.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
							runOnUiThread(() -> {
								isRequesting = false;
								progress.setVisibility(View.GONE);
								appendChat(getString(R.string.ai_assistant), beautifyText(reply), true, null);
							});
						} catch (Exception ignored) {}
					} else { response.close(); runOnUiThread(() -> { isRequesting = false; progress.setVisibility(View.GONE); Toast.makeText(AIModeActivity.this, "Analysis Busy", Toast.LENGTH_SHORT).show(); }); }
				}
			});
		} catch (Exception e) { isRequesting = false; progress.setVisibility(View.GONE); }
	}

	private String bitmapToBase64(Bitmap bitmap) {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		bitmap.compress(Bitmap.CompressFormat.JPEG, 40, baos);
		return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
	}

	private void appendChat(String sender, String message, boolean isAI, String base64) {
		View v = getLayoutInflater().inflate(R.layout.item_chat_bubble, null);
		((TextView) v.findViewById(R.id.txtSender)).setText(sender);
		((TextView) v.findViewById(R.id.txtContent)).setText(message);
		if (base64 != null) {
			try {
				byte[] b = Base64.decode(base64, Base64.DEFAULT);
				((ImageView) v.findViewById(R.id.imgChat)).setImageBitmap(BitmapFactory.decodeByteArray(b, 0, b.length));
				v.findViewById(R.id.imgChat).setVisibility(View.VISIBLE);
			} catch (Exception ignored) {}
		}
		LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) v.findViewById(R.id.chatBubble).getLayoutParams();
		p.gravity = isAI ? Gravity.START : Gravity.END;
		v.findViewById(R.id.chatBubble).setBackgroundResource(isAI ? R.drawable.bg_bubble_ai : R.drawable.bg_bubble_user);
		v.findViewById(R.id.chatBubble).setLayoutParams(p);
		chatContainer.addView(v);
		chatScroll.post(() -> chatScroll.fullScroll(View.FOCUS_DOWN));
	}

	private String beautifyText(String r) {
		return r.replaceAll("(?s)<think>.*?</think>", "").replace("###", "").replace("**", "").trim();
	}

	private void setupBottomNav() {
		navHome.setOnClickListener(v -> { startActivity(new Intent(this, MainActivity.class)); finish(); });
		navAnalytics.setOnClickListener(v -> { startActivity(new Intent(this, PumpControlActivity.class)); finish(); });
		navSettings.setOnClickListener(v -> { startActivity(new Intent(this, SettingsActivity.class)); finish(); });
	}

	private void setupVoiceInput() {
		btnMic.setOnClickListener(v -> {
			if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
				ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_MIC_PERMISSION);
				return;
			}
			speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
			speechIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
			speechIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
			speechRecognizer.startListening(speechIntent);
		});
	}

	private void refreshHistoryList() {
		historyContainer.removeAllViews();
		for (java.util.Map.Entry<String, ?> entry : chatPrefs.getAll().entrySet()) {
			if (entry.getKey().startsWith("session_")) {
				try {
					JSONObject s = new JSONObject(entry.getValue().toString());
					View v = getLayoutInflater().inflate(R.layout.item_chat_history, null);
					((TextView) v.findViewById(R.id.txtHistoryTitle)).setText(s.getString("title"));
					v.setOnClickListener(v1 -> { loadSession(s.optString("id")); drawerLayout.closeDrawers(); });
					historyContainer.addView(v);
				} catch (Exception ignored) {}
			}
		}
	}

	private void confirmDeleteCurrentChat() {
		new AlertDialog.Builder(this).setTitle("Delete Chat").setMessage("Delete this chat?").setPositiveButton("Delete", (d, w) -> {
			chatPrefs.edit().remove("session_" + currentSessionId).apply();
			createNewSession();
		}).setNegativeButton("Cancel", null).show();
	}
}
