package com.example.smartfarmingapp;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import android.util.Log;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class RegisterActivity extends AppCompatActivity {
	
	EditText edtName, edtEmail, edtPassword;
	Button btnRegister;
	FirebaseAuth mAuth;
	DatabaseReference dbRef;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		Log.e("REGISTER", "RegisterActivity OPENED");
		
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_register);
		
		ImageButton btnBack = findViewById(R.id.btnBack);
		btnBack.setOnClickListener(v -> finish());
		
		mAuth = FirebaseAuth.getInstance();
		dbRef = FirebaseDatabase.getInstance().getReference("Users");
		
		edtName = findViewById(R.id.edtName);
		edtEmail = findViewById(R.id.edtEmail);
		edtPassword = findViewById(R.id.edtPassword);
		btnRegister = findViewById(R.id.btnRegister);
		
		
		btnRegister.setOnClickListener(v -> {
			Log.e("REGISTER", "Register button CLICKED");
			
			String name = edtName.getText().toString().trim();
			String email = edtEmail.getText().toString().trim();
			String password = edtPassword.getText().toString().trim();
			
			if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
				showMessage("Error", "Fill all fields");
				return;
			}
			
			registerUser(name, email, password);
		});
	}
	private void registerUser(String name, String email, String password) {
		
		mAuth.createUserWithEmailAndPassword(email, password)
				.addOnCompleteListener(task -> {
					
					if (task.isSuccessful()) {
						FirebaseUser user = mAuth.getCurrentUser();
						if (user != null) {
							// Update Firebase Auth Display Name
							UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
									.setDisplayName(name)
									.build();
							
							user.updateProfile(profileUpdates).addOnCompleteListener(profileTask -> {
								user.sendEmailVerification()
										.addOnCompleteListener(emailTask -> {
											if (emailTask.isSuccessful()) {
												Toast.makeText(RegisterActivity.this, "Verification email sent to " + email, Toast.LENGTH_LONG).show();
												
												String uid = user.getUid();
												UserModel userModel = new UserModel(name, email);
												
												dbRef.child(uid).setValue(userModel).addOnCompleteListener(dbTask -> {
													if (dbTask.isSuccessful()) {
														mAuth.signOut(); // Logout after registration until verified
														showVerificationDialog();
													} else {
														Toast.makeText(RegisterActivity.this, "DB FAIL: " + dbTask.getException().getMessage(), Toast.LENGTH_LONG).show();
													}
												});
											} else {
												Toast.makeText(RegisterActivity.this, "Failed to send verification email.", Toast.LENGTH_SHORT).show();
											}
										});
							});
						}
						
					} else {
						Toast.makeText(RegisterActivity.this, "AUTH FAIL: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
					}
				});
	}

	private void showVerificationDialog() {
		new AlertDialog.Builder(this)
				.setTitle("Verify your email")
				.setMessage("A verification link has been sent to your email. Please verify and then login.")
				.setPositiveButton("Go to Login", (dialog, which) -> {
					startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
					finish();
				})
				.setCancelable(false)
				.show();
	}
	
	private void showMessage(String title, String message) {
		new AlertDialog.Builder(this)
				.setTitle(title)
				.setMessage(message)
				.setPositiveButton("OK", null)
				.show();
	}
}
