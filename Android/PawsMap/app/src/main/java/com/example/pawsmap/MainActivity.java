package com.example.pawsmap;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity
        implements OnMapReadyCallback {

    private static final int LOCATION_PERMISSION_REQUEST = 100;
    private static final int REPORT_REQUEST = 200;

    // Laravel API address for Android emulator
    private static final String API_URL =
            "http://10.0.2.2:8000/api/reports";

    private GoogleMap mMap;
    private Button btnReport;
    private Button btnRefresh;
    private android.widget.TextView btnAbout;

    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private LocationRequest locationRequest;

    private boolean hasCenteredMap = false;
    private boolean hasCurrentLocation = false;

    private double currentLatitude = 0;
    private double currentLongitude = 0;

    // Keep track of report markers for refreshing
    private final List<Marker> reportMarkers = new ArrayList<>();

    // Background network requests
    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Fix spacing around Android status bar and navigation bar.
        SystemBarInsets.apply(this, findViewById(R.id.main), findViewById(R.id.headerLayout), true);

        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);

        // Configure GPS updates
        locationRequest = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                10000
        )
                .setMinUpdateIntervalMillis(5000)
                .build();

        // Listen for GPS location changes
        locationCallback = new LocationCallback() {

            @Override
            public void onLocationResult(
                    @NonNull LocationResult locationResult) {

                Location location = locationResult.getLastLocation();

                if (location != null) {

                    updateCurrentLocation(location);

                    if (mMap != null && !hasCenteredMap) {

                        LatLng currentLocation = new LatLng(
                                currentLatitude,
                                currentLongitude
                        );

                        mMap.animateCamera(
                                CameraUpdateFactory.newLatLngZoom(
                                        currentLocation, 16f
                                )
                        );

                        hasCenteredMap = true;
                    }
                }
            }
        };

        // Initialize Google Maps
        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // Report and map refresh buttons
        btnReport = findViewById(R.id.btnReport);
        btnRefresh = findViewById(R.id.btnRefresh);

        btnReport.setOnClickListener(view -> openReportForm());
        btnRefresh.setOnClickListener(view -> {
            btnRefresh.setEnabled(false);
            btnRefresh.setText("Refreshing...");
            fetchAnimalReports();
        });

        btnAbout = findViewById(R.id.navAbout);
        btnAbout.setOnClickListener(view ->
                startActivity(new Intent(MainActivity.this, AboutActivity.class))
        );
    }

    // ----------------------------------------------------
    // CURRENT LOCATION
    // ----------------------------------------------------

    private void updateCurrentLocation(Location location) {

        currentLatitude = location.getLatitude();
        currentLongitude = location.getLongitude();
        hasCurrentLocation = true;
    }

    // ----------------------------------------------------
    // GOOGLE MAPS
    // ----------------------------------------------------

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {

        mMap = googleMap;

        // Default camera location while waiting for GPS
        LatLng defaultLocation = new LatLng(3.0738, 101.5183);

        mMap.moveCamera(
                CameraUpdateFactory.newLatLngZoom(
                        defaultLocation, 14f
                )
        );

        // Use a custom marker window so report details, especially status,
        // are displayed clearly instead of being truncated in the default window.
        mMap.setInfoWindowAdapter(new GoogleMap.InfoWindowAdapter() {
            @Override
            public View getInfoWindow(Marker marker) {
                return null; // Keep Google's standard marker frame and pointer.
            }

            @Override
            public View getInfoContents(Marker marker) {
                Object tag = marker.getTag();
                if (!(tag instanceof ReportInfo)) return null;

                ReportInfo info = (ReportInfo) tag;
                LinearLayout card = new LinearLayout(MainActivity.this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(14), dp(12), dp(14), dp(12));
                card.setMinimumWidth(dp(250));
                card.setLayoutParams(new ViewGroup.LayoutParams(dp(290), ViewGroup.LayoutParams.WRAP_CONTENT));

                GradientDrawable background = new GradientDrawable();
                background.setColor(Color.WHITE);
                background.setCornerRadius(dp(12));
                background.setStroke(dp(1), Color.rgb(220, 230, 226));
                card.setBackground(background);
                card.setElevation(dp(4));

                TextView title = infoText(info.category, 17, true, Color.rgb(20, 75, 63));
                card.addView(title);

                TextView description = infoText(info.description, 14, false, Color.rgb(55, 65, 63));
                description.setMaxLines(4);
                LinearLayout.LayoutParams descriptionParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                descriptionParams.topMargin = dp(6);
                card.addView(description, descriptionParams);

                TextView status = infoText("Status: " + info.status, 13, true, statusColor(info.status));
                LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                statusParams.topMargin = dp(9);
                card.addView(status, statusParams);

                card.addView(infoText("Reporter: " + info.username, 12, false, Color.DKGRAY));
                if (!info.contactNumber.isEmpty() && !"null".equalsIgnoreCase(info.contactNumber)) {
                    card.addView(infoText("Contact: " + info.contactNumber, 12, false, Color.DKGRAY));
                }
                if (!info.date.isEmpty()) {
                    card.addView(infoText("Date: " + info.date, 11, false, Color.GRAY));
                }
                return card;
            }
        });

        // Map controls
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);

        // Enable GPS detection
        checkLocationPermission();

        // Download existing animal reports
        fetchAnimalReports();
    }

    // ----------------------------------------------------
    // GPS PERMISSION
    // ----------------------------------------------------

    private void checkLocationPermission() {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED) {

            enableMyLocation();

        } else {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    LOCATION_PERMISSION_REQUEST
            );
        }
    }

    // Enable automatic GPS detection
    private void enableMyLocation() {

        if (mMap == null) return;

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        try {

            // Show Google's blue current-location indicator
            mMap.setMyLocationEnabled(true);

            // Request a fresh GPS location
            CancellationTokenSource cancellationTokenSource =
                    new CancellationTokenSource();

            fusedLocationClient.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    cancellationTokenSource.getToken()
            ).addOnSuccessListener(this, location -> {

                if (location != null && mMap != null) {

                    updateCurrentLocation(location);

                    LatLng currentLocation = new LatLng(
                            currentLatitude,
                            currentLongitude
                    );

                    mMap.animateCamera(
                            CameraUpdateFactory.newLatLngZoom(
                                    currentLocation, 16f
                            )
                    );

                    hasCenteredMap = true;

                } else {

                    Toast.makeText(
                            this,
                            "Waiting for GPS location...",
                            Toast.LENGTH_SHORT
                    ).show();
                }

            }).addOnFailureListener(this, e -> {

                Toast.makeText(
                        this,
                        "Unable to detect current location.",
                        Toast.LENGTH_SHORT
                ).show();

            });

            // Start continuous GPS updates
            startLocationUpdates();

        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    // Start continuous GPS updates
    private void startLocationUpdates() {

        if (mMap == null) return;

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        try {

            fusedLocationClient.requestLocationUpdates(
                    locationRequest,
                    locationCallback,
                    getMainLooper()
            );

        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    // Handle permission result
    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == LOCATION_PERMISSION_REQUEST) {

            boolean locationGranted = false;

            for (int result : grantResults) {

                if (result == PackageManager.PERMISSION_GRANTED) {
                    locationGranted = true;
                    break;
                }
            }

            if (locationGranted) {

                enableMyLocation();

            } else {

                Toast.makeText(
                        this,
                        "Location permission denied. You can still browse the map.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    // Resume GPS updates when application becomes active
    @Override
    protected void onStart() {
        super.onStart();

        if (mMap != null &&
                (ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED ||
                        ActivityCompat.checkSelfPermission(
                                this,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED)) {

            startLocationUpdates();
        }
    }

    // Stop GPS updates when app goes into background
    @Override
    protected void onStop() {
        super.onStop();

        if (fusedLocationClient != null &&
                locationCallback != null) {

            fusedLocationClient.removeLocationUpdates(
                    locationCallback
            );
        }
    }

    // ----------------------------------------------------
    // OPEN REPORT FORM
    // ----------------------------------------------------

    private void openReportForm() {
        Intent intent = new Intent(MainActivity.this, ReportActivity.class);
        // Pass the latest known GPS fix if available. Users can still choose
        // a location manually when GPS is unavailable.
        intent.putExtra("latitude", hasCurrentLocation ? currentLatitude : 0);
        intent.putExtra("longitude", hasCurrentLocation ? currentLongitude : 0);
        startActivityForResult(intent, REPORT_REQUEST);
    }

    // Refresh map after a successful report submission
    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(
                requestCode,
                resultCode,
                data
        );

        if (requestCode == REPORT_REQUEST &&
                resultCode == RESULT_OK) {

            fetchAnimalReports();
        }
    }

    // ----------------------------------------------------
    // LARAVEL API - DOWNLOAD ANIMAL REPORTS
    // ----------------------------------------------------

    private void fetchAnimalReports() {

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {

                URL url = new URL(API_URL);

                connection =
                        (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                connection.setRequestProperty(
                        "Accept",
                        "application/json"
                );

                int responseCode = connection.getResponseCode();

                InputStream inputStream;

                if (responseCode >= 200 && responseCode < 300) {
                    inputStream = connection.getInputStream();
                } else {
                    inputStream = connection.getErrorStream();
                }

                if (inputStream == null) {
                    throw new Exception(
                            "Server returned HTTP " + responseCode
                    );
                }

                StringBuilder response = new StringBuilder();

                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                inputStream,
                                StandardCharsets.UTF_8
                        ))) {

                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                }

                if (responseCode < 200 || responseCode >= 300) {
                    throw new Exception(
                            "Server error: HTTP " + responseCode
                    );
                }

                JSONObject jsonResponse =
                        new JSONObject(response.toString());

                boolean success =
                        jsonResponse.optBoolean("success", false);

                if (!success) {
                    throw new Exception(
                            "The API returned an unsuccessful response."
                    );
                }

                JSONArray reports =
                        jsonResponse.optJSONArray("data");

                if (reports == null) {
                    throw new Exception(
                            "The API response does not contain a reports list."
                    );
                }

                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        displayAnimalReports(reports);
                        setRefreshButtonReady();
                        Toast.makeText(this, "Reports refreshed.", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {

                e.printStackTrace();

                runOnUiThread(() -> {

                    if (!isFinishing() && !isDestroyed()) {
                        setRefreshButtonReady();
                        Toast.makeText(
                                MainActivity.this,
                                "Unable to load reports: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }


    private void setRefreshButtonReady() {
        if (btnRefresh != null) {
            btnRefresh.setEnabled(true);
            btnRefresh.setText("↻ Refresh");
        }
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView infoText(String text, int sp, boolean bold, int color) {
        TextView view = new TextView(this);
        view.setText(text == null ? "" : text);
        view.setTextSize(sp);
        view.setTextColor(color);
        view.setPadding(0, dp(2), 0, dp(2));
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private int statusColor(String status) {
        if ("Resolved".equalsIgnoreCase(status)) return Color.rgb(34, 139, 87);
        if ("In Progress".equalsIgnoreCase(status)) return Color.rgb(37, 99, 180);
        return Color.rgb(177, 119, 16);
    }

    private static class ReportInfo {
        final String category, description, status, username, contactNumber, date;

        ReportInfo(String category, String description, String status,
                   String username, String contactNumber, String date) {
            this.category = category;
            this.description = description;
            this.status = status;
            this.username = username;
            this.contactNumber = contactNumber == null ? "" : contactNumber;
            this.date = date;
        }
    }

    // ----------------------------------------------------
    // DISPLAY REPORTS AS MAP MARKERS
    // ----------------------------------------------------

    private void displayAnimalReports(JSONArray reports) {

        if (mMap == null) return;

        // Remove previously displayed report markers
        for (Marker marker : reportMarkers) {
            marker.remove();
        }

        reportMarkers.clear();

        int displayedCount = 0;

        for (int i = 0; i < reports.length(); i++) {

            try {

                JSONObject report = reports.getJSONObject(i);

                String category =
                        report.optString("category", "Unknown");

                String description =
                        report.optString("description", "No description");

                String username =
                        report.optString("username", "Anonymous");

                String date =
                        report.optString("created_at", "");

                String status =
                        report.optString("status", "Pending");

                String contactNumber =
                        report.optString("contact_number", "");

                double latitude = report.getDouble("latitude");
                double longitude = report.getDouble("longitude");

                LatLng reportLocation =
                        new LatLng(latitude, longitude);

                // Select marker colour based on category
                float markerColour;

                switch (category) {

                    case "Needs Help":
                        markerColour =
                                BitmapDescriptorFactory.HUE_RED;
                        break;

                    case "Feeding Spot":
                        markerColour =
                                BitmapDescriptorFactory.HUE_YELLOW;
                        break;

                    case "Up for Adoption":
                        markerColour =
                                BitmapDescriptorFactory.HUE_GREEN;
                        break;

                    default:
                        markerColour =
                                BitmapDescriptorFactory.HUE_AZURE;
                        break;
                }

                // Add marker; structured details are attached for the custom info window.
                Marker marker = mMap.addMarker(
                        new MarkerOptions()
                                .position(reportLocation)
                                .title(category)
                                .snippet(description)
                                .icon(BitmapDescriptorFactory.defaultMarker(markerColour))
                );

                if (marker != null) {
                    marker.setTag(new ReportInfo(
                            category, description, status, username, contactNumber, date));
                    reportMarkers.add(marker);
                }

                displayedCount++;

            } catch (Exception e) {
                // Skip an individual report if its data is invalid
                e.printStackTrace();
            }
        }

        Toast.makeText(
                this,
                displayedCount + " animal report(s) loaded.",
                Toast.LENGTH_SHORT
        ).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mMap != null) {
            fetchAnimalReports();
        }
    }

    // ----------------------------------------------------
    // CLEAN UP
    // ----------------------------------------------------

    @Override
    protected void onDestroy() {

        if (executor != null) {
            executor.shutdownNow();
        }

        super.onDestroy();
    }
}
