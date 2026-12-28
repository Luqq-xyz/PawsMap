package com.example.pawsmap;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MapPickerActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final int LOCATION_PERMISSION_REQUEST = 501;
    private static final LatLng DEFAULT_LOCATION = new LatLng(3.1390, 101.6869);

    private GoogleMap map;
    private TextView tvSelectedCoordinates;
    private TextView tvSelectedAddress;
    private FusedLocationProviderClient fusedLocationClient;
    private final ExecutorService geocoderExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private boolean firstCameraMove = true;
    private LatLng selectedPoint = DEFAULT_LOCATION;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_picker);
        SystemBarInsets.apply(this, findViewById(R.id.mapPickerRoot), findViewById(R.id.pickerHeader), true);

        tvSelectedCoordinates = findViewById(R.id.tvSelectedCoordinates);
        tvSelectedAddress = findViewById(R.id.tvSelectedAddress);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        Button btnConfirm = findViewById(R.id.btnConfirmLocation);
        TextView btnZoomIn = findViewById(R.id.btnZoomIn);
        TextView btnZoomOut = findViewById(R.id.btnZoomOut);
        Button btnMyLocation = findViewById(R.id.btnMyLocation);

        btnConfirm.setOnClickListener(v -> {
            Intent result = new Intent();
            result.putExtra("latitude", selectedPoint.latitude);
            result.putExtra("longitude", selectedPoint.longitude);
            setResult(RESULT_OK, result);
            finish();
        });

        btnZoomIn.setOnClickListener(v -> {
            if (map != null) map.animateCamera(CameraUpdateFactory.zoomIn());
        });
        btnZoomOut.setOnClickListener(v -> {
            if (map != null) map.animateCamera(CameraUpdateFactory.zoomOut());
        });
        btnMyLocation.setOnClickListener(v -> moveToCurrentLocation());

        double lat = getIntent().getDoubleExtra("latitude", 0);
        double lng = getIntent().getDoubleExtra("longitude", 0);
        if (lat != 0 || lng != 0) selectedPoint = new LatLng(lat, lng);

        SupportMapFragment fragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.locationPickerMap);
        if (fragment != null) fragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;
        map.getUiSettings().setZoomControlsEnabled(false);
        map.getUiSettings().setCompassEnabled(true);
        map.getUiSettings().setZoomGesturesEnabled(true);
        map.getUiSettings().setMapToolbarEnabled(false);

        map.moveCamera(CameraUpdateFactory.newCameraPosition(
                new CameraPosition.Builder().target(selectedPoint).zoom(16f).build()));

        // The chosen point is always the centre of the map; the map moves underneath the pin.
        map.setOnCameraIdleListener(() -> {
            if (map.getCameraPosition() != null) {
                selectedPoint = map.getCameraPosition().target;
                updateSelectionPreview();
            }
        });

        if (hasLocationPermission()) {
            try {
                map.setMyLocationEnabled(true);
            } catch (SecurityException ignored) { }
        }
        updateSelectionPreview();
    }

    private void moveToCurrentLocation() {
        if (!hasLocationPermission()) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
            return;
        }
        try {
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null && map != null) {
                    LatLng current = new LatLng(location.getLatitude(), location.getLongitude());
                    map.animateCamera(CameraUpdateFactory.newLatLngZoom(current, 17f));
                } else {
                    Toast.makeText(this, "Current location is not available yet.", Toast.LENGTH_LONG).show();
                }
            });
        } catch (SecurityException e) {
            Toast.makeText(this, "Location permission is required.", Toast.LENGTH_LONG).show();
        }
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void updateSelectionPreview() {
        tvSelectedCoordinates.setText(String.format(Locale.US,
                "Coordinates: %.6f, %.6f", selectedPoint.latitude, selectedPoint.longitude));
        tvSelectedAddress.setText("Finding address...");
        geocoderExecutor.execute(() -> {
            String addressText = "Address unavailable";
            if (Geocoder.isPresent()) {
                try {
                    Geocoder geocoder = new Geocoder(getApplicationContext(), Locale.getDefault());
                    List<Address> results = geocoder.getFromLocation(
                            selectedPoint.latitude, selectedPoint.longitude, 1);
                    if (results != null && !results.isEmpty()) {
                        Address address = results.get(0);
                        String line = address.getAddressLine(0);
                        if (line != null && !line.trim().isEmpty()) addressText = line;
                    }
                } catch (IOException | IllegalArgumentException ignored) { }
            }
            final String finalAddress = addressText;
            mainHandler.post(() -> {
                if (!isFinishing() && !isDestroyed()) tvSelectedAddress.setText(finalAddress);
            });
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST && hasLocationPermission()) {
            if (map != null) {
                try { map.setMyLocationEnabled(true); } catch (SecurityException ignored) { }
            }
            moveToCurrentLocation();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        geocoderExecutor.shutdownNow();
    }
}
