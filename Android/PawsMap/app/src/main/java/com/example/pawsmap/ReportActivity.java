package com.example.pawsmap;

import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReportActivity extends AppCompatActivity {

    private static final String API_URL =
            "http://10.0.2.2:8000/api/reports";

    private EditText etUsername;
    private EditText etContactNumber;
    private EditText etDescription;

    private Spinner spCategory;

    private static final int MAP_PICKER_REQUEST = 301;
    private Button btnSubmitReport;
    private Button btnUseCurrentLocation;
    private Button btnChooseOnMap;

    private TextView tvLocation;
    private TextView tvContactLabel;

    private double latitude;
    private double longitude;
    private double initialLatitude;
    private double initialLongitude;
    private boolean locationSelected = false;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);
        SystemBarInsets.apply(this, findViewById(R.id.reportRoot), null, false);

        etUsername = findViewById(R.id.etUsername);
        etContactNumber = findViewById(R.id.etContactNumber);
        etDescription = findViewById(R.id.etDescription);

        spCategory = findViewById(R.id.spCategory);

        btnSubmitReport = findViewById(R.id.btnSubmitReport);
        btnUseCurrentLocation = findViewById(R.id.btnUseCurrentLocation);
        btnChooseOnMap = findViewById(R.id.btnChooseOnMap);

        tvLocation = findViewById(R.id.tvLocation);
        tvContactLabel = findViewById(R.id.tvContactLabel);

        // Keep the initial GPS fix as one of the user's location choices.
        initialLatitude = getIntent().getDoubleExtra("latitude", 0);
        initialLongitude = getIntent().getDoubleExtra("longitude", 0);
        latitude = initialLatitude;
        longitude = initialLongitude;

        if (hasValidLocation(latitude, longitude)) {
            locationSelected = true;
            showSelectedLocation();
        } else {
            tvLocation.setText("No location selected. Use GPS or choose a point on the map.");
        }

        btnUseCurrentLocation.setOnClickListener(v -> {
            if (!hasValidLocation(initialLatitude, initialLongitude)) {
                Toast.makeText(this,
                        "Current GPS location is unavailable. Choose a point on the map instead.",
                        Toast.LENGTH_LONG).show();
                return;
            }
            latitude = initialLatitude;
            longitude = initialLongitude;
            locationSelected = true;
            showSelectedLocation();
        });

        btnChooseOnMap.setOnClickListener(v -> {
            Intent picker = new Intent(ReportActivity.this, MapPickerActivity.class);
            double startLat = locationSelected ? latitude : initialLatitude;
            double startLng = locationSelected ? longitude : initialLongitude;
            picker.putExtra("latitude", startLat);
            picker.putExtra("longitude", startLng);
            startActivityForResult(picker, MAP_PICKER_REQUEST);
        });

        // Report categories
        String[] categories = {
                "Needs Help",
                "Feeding Spot",
                "Up for Adoption"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        categories
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spCategory.setAdapter(adapter);

        // Show contact field only for adoption reports
        spCategory.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        boolean adoptionSelected =
                                "Up for Adoption".equals(
                                        spCategory.getSelectedItem().toString()
                                );

                        int visibility = adoptionSelected
                                ? View.VISIBLE
                                : View.GONE;

                        tvContactLabel.setVisibility(visibility);
                        etContactNumber.setVisibility(visibility);

                        if (!adoptionSelected) {
                            etContactNumber.setText("");
                            etContactNumber.setError(null);
                        }
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                }
        );

        btnSubmitReport.setOnClickListener(
                view -> submitReport()
        );
    }

    private boolean hasValidLocation(double lat, double lng) {
        return (lat != 0 || lng != 0) && lat >= -90 && lat <= 90 && lng >= -180 && lng <= 180;
    }

    private void showSelectedLocation() {
        tvLocation.setText(String.format(Locale.US,
                "Selected location: %.6f, %.6f", latitude, longitude));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == MAP_PICKER_REQUEST && resultCode == RESULT_OK && data != null) {
            latitude = data.getDoubleExtra("latitude", 0);
            longitude = data.getDoubleExtra("longitude", 0);
            locationSelected = hasValidLocation(latitude, longitude);
            if (locationSelected) showSelectedLocation();
        }
    }

    // ----------------------------------------------------
    // SUBMIT REPORT
    // ----------------------------------------------------

    private void submitReport() {

        String username =
                etUsername.getText().toString().trim();

        String category =
                spCategory.getSelectedItem().toString();

        String contactNumber =
                etContactNumber.getText().toString().trim();

        String description =
                etDescription.getText().toString().trim();

        if (username.isEmpty()) {
            etUsername.setError("Please enter your name");
            etUsername.requestFocus();
            return;
        }

        if ("Up for Adoption".equals(category)
                && contactNumber.isEmpty()) {

            etContactNumber.setError(
                    "Contact number is required for adoption"
            );

            etContactNumber.requestFocus();
            return;
        }

        if (description.isEmpty()) {
            etDescription.setError("Please enter a description");
            etDescription.requestFocus();
            return;
        }

        if (!locationSelected || !hasValidLocation(latitude, longitude)) {
            Toast.makeText(this, "Please choose a report location.", Toast.LENGTH_LONG).show();
            return;
        }

        btnSubmitReport.setEnabled(false);
        btnSubmitReport.setText("Submitting...");

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {

                // Get a readable place name from GPS
                String locationName =
                        getLocationName(latitude, longitude);

                URL url = new URL(API_URL);

                connection =
                        (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setDoOutput(true);

                connection.setRequestProperty(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                );

                connection.setRequestProperty(
                        "Accept",
                        "application/json"
                );

                JSONObject report = new JSONObject();

                report.put("username", username);
                report.put("category", category);
                report.put("description", description);

                report.put("latitude", latitude);
                report.put("longitude", longitude);

                report.put("location", locationName);

                report.put(
                        "contact_number",
                        contactNumber.isEmpty()
                                ? JSONObject.NULL
                                : contactNumber
                );

                report.put(
                        "device_info",
                        android.os.Build.MANUFACTURER + " "
                                + android.os.Build.MODEL
                );

                // Send JSON to Laravel
                try (OutputStream outputStream =
                             connection.getOutputStream()) {

                    outputStream.write(
                            report.toString().getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );
                }

                int responseCode =
                        connection.getResponseCode();

                InputStream inputStream;

                if (responseCode >= 200 && responseCode < 300) {
                    inputStream = connection.getInputStream();
                } else {
                    inputStream = connection.getErrorStream();
                }

                StringBuilder response = new StringBuilder();

                if (inputStream != null) {

                    try (BufferedReader reader =
                                 new BufferedReader(
                                         new InputStreamReader(
                                                 inputStream,
                                                 StandardCharsets.UTF_8
                                         ))) {

                        String line;

                        while ((line = reader.readLine()) != null) {
                            response.append(line);
                        }
                    }
                }

                if (responseCode >= 200 && responseCode < 300) {

                    JSONObject jsonResponse =
                            new JSONObject(response.toString());

                    if (!jsonResponse.optBoolean("success", false)) {
                        throw new Exception(
                                "The server did not accept the report."
                        );
                    }

                    runOnUiThread(() -> {

                        Toast.makeText(
                                ReportActivity.this,
                                "Animal report submitted successfully!",
                                Toast.LENGTH_LONG
                        ).show();

                        setResult(RESULT_OK);
                        finish();
                    });

                } else {

                    String errorMessage =
                            "Server error: HTTP " + responseCode;

                    try {

                        JSONObject errorJson =
                                new JSONObject(response.toString());

                        if (errorJson.has("message")) {
                            errorMessage =
                                    errorJson.getString("message");
                        }

                    } catch (Exception ignored) {
                    }

                    throw new Exception(errorMessage);
                }

            } catch (Exception e) {

                e.printStackTrace();

                runOnUiThread(() -> {

                    btnSubmitReport.setEnabled(true);
                    btnSubmitReport.setText("Submit Report");

                    Toast.makeText(
                            ReportActivity.this,
                            "Submission failed: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    // ----------------------------------------------------
    // REVERSE GEOCODING
    // ----------------------------------------------------

    private String getLocationName(
            double latitude,
            double longitude) {

        Geocoder geocoder =
                new Geocoder(this, Locale.getDefault());

        try {

            List<Address> addresses =
                    geocoder.getFromLocation(
                            latitude,
                            longitude,
                            1
                    );

            if (addresses != null && !addresses.isEmpty()) {

                Address address = addresses.get(0);

                String location = address.getAddressLine(0);

                if (location != null && !location.trim().isEmpty()) {
                    return location.length() > 255
                            ? location.substring(0, 255)
                            : location;
                }

                String locality = address.getLocality();

                if (locality != null && !locality.trim().isEmpty()) {
                    return locality.length() > 255
                            ? locality.substring(0, 255)
                            : locality;
                }
            }

        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
        }

        // Fallback if location name cannot be determined
        return String.format(
                Locale.US,
                "GPS: %.6f, %.6f",
                latitude,
                longitude
        );
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}