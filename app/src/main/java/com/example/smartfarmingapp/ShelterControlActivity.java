package com.example.smartfarmingapp;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ShelterControlActivity extends AppCompatActivity {

	TextView txtShelterStatus;
	Button btnOpen, btnClose;

	boolean isOpen = false;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_shelter_control);

		txtShelterStatus = findViewById(R.id.txtShelterStatus);
		btnOpen = findViewById(R.id.btnOpen);
		btnClose = findViewById(R.id.btnClose);

		btnOpen.setOnClickListener(v -> {
			isOpen = true;
			txtShelterStatus.setText("Shelter is OPEN");
			txtShelterStatus.setTextColor(Color.parseColor("#2E7D32"));
		});

		btnClose.setOnClickListener(v -> {
			isOpen = false;
			txtShelterStatus.setText("Shelter is CLOSED");
			txtShelterStatus.setTextColor(Color.parseColor("#C62828"));
		});
	}
}
