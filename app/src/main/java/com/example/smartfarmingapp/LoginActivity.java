package com.example.smartfarmingapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {
	
	EditText edtEmail, edtPassword;
	Button btnLogin;
	TextView txtRegister;
	CheckBox chkRemember;
	FirebaseAuth mAuth;
	SharedPreferences preferences;
	
	private static final String PREFS_NAME = "MyPrefs";
	private static final String KEY_REMEMBER = "remember";
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_login);
		
		mAuth = FirebaseAuth.getInstance();
		preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
		
		// ✅ AUTO LOGIN (Only if email is verified)
		FirebaseUser currentUser = mAuth.getCurrentUser();
		if (preferences.getBoolean(KEY_REMEMBER, false) && currentUser != null) {
			if (currentUser.isEmailVerified()) {
				startActivity(new Intent(this, MainActivity.class));
				finish();
				return;
			} else {
				mAuth.signOut();
			}
		}
		
		edtEmail = findViewById(R.id.edtEmail);
		edtPassword = findViewById(R.id.edtPassword);
		btnLogin = findViewById(R.id.btnLogin);
		txtRegister = findViewById(R.id.txtRegister);
		chkRemember = findViewById(R.id.chkRemember);
		
		btnLogin.setOnClickListener(v -> {
			loginUser();
		});
		
		txtRegister.setOnClickListener(v ->
				startActivity(new Intent(this, RegisterActivity.class))
		);
	}
	
	private void loginUser() {
		String email = edtEmail.getText().toString().trim();
		String password = edtPassword.getText().toString().trim();
		
		if (email.isEmpty() || password.isEmpty()) {
			Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
			return;
		}
		
		mAuth.signInWithEmailAndPassword(email, password)
				.addOnSuccessListener(authResult -> {
					FirebaseUser user = mAuth.getCurrentUser();
					
					if (user != null && user.isEmailVerified()) {
						// ✅ REMEMBER ME SAVE
						if (chkRemember.isChecked()) {
							preferences.edit().putBoolean(KEY_REMEMBER, true).apply();
						} else {
							preferences.edit().putBoolean(KEY_REMEMBER, false).apply();
						}
						
						Toast.makeText(LoginActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();
						
						// ✅ GO TO MAIN ACTIVITY
						startActivity(new Intent(LoginActivity.this, MainActivity.class));
						finish();
					} else {
						// Email not verified
						mAuth.signOut();
						showEmailVerificationDialog(user);
					}
				})
				.addOnFailureListener(e -> {
					Toast.makeText(this, "Login failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
				});
	}

	private void showEmailVerificationDialog(FirebaseUser user) {
		new AlertDialog.Builder(this)
				.setTitle("Verify your email")
				.setMessage("Your email is not verified. Please check your inbox for the verification link.")
				.setPositiveButton("Resend Email", (dialog, which) -> {
					if (user != null) {
						user.sendEmailVerification().addOnCompleteListener(task -> {
							if (task.isSuccessful()) {
								Toast.makeText(LoginActivity.this, "Verification email sent!", Toast.LENGTH_SHORT).show();
							} else {
								Toast.makeText(LoginActivity.this, "Failed to send email.", Toast.LENGTH_SHORT).show();
							}
						});
					}
				})
				.setNegativeButton("OK", null)
				.show();
	}
}
