package com.example.petfinder.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.petfinder.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapSelectionActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private LatLng selectedLocation;
    private Button btnConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_selection);

        btnConfirm = findViewById(R.id.btnConfirmLocation);

        // Initialize Map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        btnConfirm.setOnClickListener(v -> {
            if (selectedLocation != null) {
                Intent resultIntent = new Intent();
                resultIntent.putExtra("latitude", selectedLocation.latitude);
                resultIntent.putExtra("longitude", selectedLocation.longitude);
                setResult(RESULT_OK, resultIntent);
                finish();
            }
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Optional: Move camera to a default location (e.g., your city)
        // LatLng defaultLocation = new LatLng(36.8065, 10.1815); // Tunis
        // mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10));

        // Configure map settings
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);

        // Set initial camera position (Tunis center)
        LatLng tunis = new LatLng(36.8065, 10.1815);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(tunis, 12));

        // Listener for map clicks
        mMap.setOnMapClickListener(latLng -> {
            // 1. Clear previous markers
            mMap.clear();

            // 2. Save the location
            selectedLocation = latLng;

            // 3. Add a marker at the clicked spot
            mMap.addMarker(new MarkerOptions().position(latLng).title("Selected Location"));

            // 4. Enable the confirm button
            btnConfirm.setEnabled(true);
            btnConfirm.setText("Confirm Selection");
        });
    }
}