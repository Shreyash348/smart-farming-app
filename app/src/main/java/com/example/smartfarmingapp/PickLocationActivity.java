package com.example.smartfarmingapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import com.google.android.gms.maps.GoogleMap.OnMapLongClickListener;

public class PickLocationActivity extends FragmentActivity implements OnMapReadyCallback {
	
	private GoogleMap mMap;
	private LatLng selectedLatLng;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_pick_location);
		
		SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
				.findFragmentById(R.id.mapFragment);
		if(mapFragment != null) mapFragment.getMapAsync(this);
	}
	
	@Override
	public void onMapReady(@NonNull GoogleMap googleMap) {
		mMap = googleMap;
		
		// Optional: Move camera to default location
		LatLng defaultLocation = new LatLng(19.0760, 72.8777); // Mumbai
		mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10f));
		
		mMap.setOnMapLongClickListener(latLng -> {
			mMap.clear();
			mMap.addMarker(new MarkerOptions().position(latLng).title("Delivery Point"));
			selectedLatLng = latLng;
			
			// Return to CheckoutActivity
			Intent data = new Intent();
			data.putExtra("lat", latLng.latitude);
			data.putExtra("lng", latLng.longitude);
			setResult(Activity.RESULT_OK, data);
			finish();
		});
	}
}
