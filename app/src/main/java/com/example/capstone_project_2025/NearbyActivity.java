package com.example.capstone_project_2025;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * NearbyActivity
 * - saves current user's location to "farmers" or "buyers" depending on users/{uid}.role
 * - queries the opposite collection and shows nearby users within SEARCH_RADIUS_KM
 * - updates RadarView with detected points
 *
 * Call with:
 * startActivity(new Intent(this, NearbyActivity.class));
 */
public class NearbyActivity extends AppCompatActivity {

    // SEARCH_RADIUS_KM defined once
    private static final double SEARCH_RADIUS_KM = 10.0;

    private RadarView radarView;
    private TextView tvFoundCount;
    private LinearLayout usersContainer;

    private FusedLocationProviderClient fused;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private double myLat = Double.NaN, myLng = Double.NaN;
    private boolean isFarmer = false; // determined from users/{uid}.role

    private ActivityResultLauncher<String> requestPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nearby);

        radarView = findViewById(R.id.radarView);
        tvFoundCount = findViewById(R.id.tvFoundCount);
        usersContainer = findViewById(R.id.usersContainer);

        fused = LocationServices.getFusedLocationProviderClient(this);
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // Request permission helper (modern API)
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        obtainLocationAndStart();
                    } else {
                        Toast.makeText(this, "Location permission is required.", Toast.LENGTH_LONG).show();
                    }
                });

        // 1) load user role then continue
        loadUserRoleAndStart();
    }

    private void loadUserRoleAndStart() {
        String uid = getUidSafe();
        if (uid == null) {
            Toast.makeText(this, "Please login to use Nearby feature.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc != null && doc.exists()) {
                        String role = doc.getString("role");
                        isFarmer = role != null && role.equalsIgnoreCase("Farmer");
                    } else {
                        isFarmer = false;
                    }
                    // Now ensure permission + location
                    checkPermissionAndProceed();
                })
                .addOnFailureListener(e -> {
                    // If error reading role, assume buyer (safe)
                    isFarmer = false;
                    checkPermissionAndProceed();
                });
    }

    private void checkPermissionAndProceed() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            obtainLocationAndStart();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    @SuppressWarnings("MissingPermission")
    private void obtainLocationAndStart() {
        // Try last known location first
        fused.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                myLat = location.getLatitude();
                myLng = location.getLongitude();
                saveMyLocationToFirestore(myLat, myLng);
                startScanAndRender();
            } else {
                // Request single high-accuracy update
                LocationRequest req = LocationRequest.create()
                        .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                        .setInterval(2000)
                        .setNumUpdates(1)
                        .setFastestInterval(1000);

                fused.requestLocationUpdates(req, new LocationCallback() {
                    @Override
                    public void onLocationResult(LocationResult locationResult) {
                        Location loc = locationResult.getLastLocation();
                        if (loc != null) {
                            myLat = loc.getLatitude();
                            myLng = loc.getLongitude();
                            saveMyLocationToFirestore(myLat, myLng);
                            startScanAndRender();
                        } else {
                            Toast.makeText(NearbyActivity.this, "Unable to get location", Toast.LENGTH_SHORT).show();
                        }
                        fused.removeLocationUpdates(this);
                    }
                }, Looper.getMainLooper());
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to get location: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void saveMyLocationToFirestore(double lat, double lng) {
        String uid = getUidSafe();
        if (uid == null) return;

        Map<String, Object> payload = new HashMap<>();
        payload.put("latitude", lat);
        payload.put("longitude", lng);
        payload.put("lastSeen", System.currentTimeMillis());

        String collection = isFarmer ? "farmers" : "buyers";

        db.collection(collection).document(uid)
                .set(payload, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    // saved
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to save location: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void startScanAndRender() {
        // start radar animation
        radarView.startSweep();

        // query opposite collection and render dots
        String targetCollection = isFarmer ? "buyers" : "farmers";

        // bounding box approx: restrict by latitude to reduce reads
        double latDelta = kmToLatitudeDegrees(SEARCH_RADIUS_KM);
        double minLat = myLat - latDelta;
        double maxLat = myLat + latDelta;

        db.collection(targetCollection)
                .whereGreaterThanOrEqualTo("latitude", minLat)
                .whereLessThanOrEqualTo("latitude", maxLat)
                .get()
                .addOnSuccessListener(q -> {
                    List<RadarView.DetectedPoint> points = new ArrayList<>();
                    usersContainer.removeAllViews();
                    int found = 0;

                    for (DocumentSnapshot doc : q) {
                        if (!doc.exists()) continue;
                        String otherId = doc.getId();
                        if (otherId.equals(getUidSafe())) continue;

                        Number latN = getNumberSafe(doc, "latitude");
                        Number lngN = getNumberSafe(doc, "longitude");
                        if (latN == null || lngN == null) continue;

                        double lat = latN.doubleValue();
                        double lng = lngN.doubleValue();
                        double distKm = distanceKm(myLat, myLng, lat, lng);
                        if (distKm <= SEARCH_RADIUS_KM) {
                            found++;
                            float ratio = (float) (distKm / SEARCH_RADIUS_KM); // 0..1
                            float angle = (float) bearingDegrees(myLat, myLng, lat, lng); // 0..360

                            points.add(new RadarView.DetectedPoint(otherId, ratio, angle));

                            // create simple list item
                            String name = firstNonNull(doc.getString("name"), doc.getString("buyerName"), doc.getString("farmerName"));
                            String phone = firstNonNull(doc.getString("mobile"), doc.getString("mobile no"), doc.getString("phone"));
                            addUserRowToList(name == null ? "User" : name, phone == null ? "N/A" : phone, distKm);
                        }
                    }

                    tvFoundCount.setText("Found: " + found);
                    radarView.setDetectedPoints(points);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Search failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void addUserRowToList(String name, String phone, double distKm) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        int pad = dpToPx(10);
        row.setPadding(pad, pad, pad, pad);

        TextView t1 = new TextView(this);
        t1.setText(name + " — " + String.format("%.2f km", distKm));
        t1.setTextSize(16f);

        TextView t2 = new TextView(this);
        t2.setText("Phone: " + phone);
        t2.setTextSize(13f);

        row.addView(t1);
        row.addView(t2);
        usersContainer.addView(row);
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    // ----------------- Utility functions -----------------

    private Number getNumberSafe(DocumentSnapshot doc, String key) {
        try {
            Object o = doc.get(key);
            if (o instanceof Number) return (Number) o;
            if (o instanceof String) {
                String s = (String) o;
                if (s.contains(".")) return Double.parseDouble(s);
                else return Long.parseLong(s);
            }
        } catch (Exception ignored) {}
        return null;
    }

    private static String firstNonNull(String... arr) {
        if (arr == null) return null;
        for (String s : arr) if (s != null && !s.trim().isEmpty()) return s;
        return null;
    }

    // Haversine formula (km)
    private double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371.0; // km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat/2) * Math.sin(dLat/2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon/2) * Math.sin(dLon/2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
        return R * c;
    }

    // Bearing degrees (0 = north)
    private double bearingDegrees(double lat1, double lon1, double lat2, double lon2) {
        double φ1 = Math.toRadians(lat1), φ2 = Math.toRadians(lat2);
        double Δλ = Math.toRadians(lon2 - lon1);
        double y = Math.sin(Δλ) * Math.cos(φ2);
        double x = Math.cos(φ1)*Math.sin(φ2) - Math.sin(φ1)*Math.cos(φ2)*Math.cos(Δλ);
        double θ = Math.atan2(y, x);
        return (Math.toDegrees(θ) + 360) % 360;
    }

    // Convert km -> degrees latitude approx
    private double kmToLatitudeDegrees(double km) {
        return km / 111.0;
    }

    private String getUidSafe() {
        if (auth == null || auth.getCurrentUser() == null) return null;
        return auth.getCurrentUser().getUid();
    }

    // ----------------- Lifecycle -----------------
    @Override
    protected void onDestroy() {
        super.onDestroy();
        radarView.stopSweep();
    }
}
