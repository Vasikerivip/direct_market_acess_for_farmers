package com.example.capstone_project_2025;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    // TextViews (view mode)
    private TextView tvFullName, tvEmail, tvPhone, tvAddress, tvUpi;

    // EditTexts (edit mode)
    private EditText etFullName, etEmail, etPhone, etAddress, etUpi;

    private Button btnEditSave, btnCancel;
    private ProgressBar progressBar;

    private boolean isEditMode = false;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String uid;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        uid = mAuth.getCurrentUser().getUid();

        // Bind views
        tvFullName = findViewById(R.id.tvFullName);
        tvEmail    = findViewById(R.id.tvEmail);
        tvPhone    = findViewById(R.id.tvPhone);
        tvAddress  = findViewById(R.id.tvAddress);
        tvUpi      = findViewById(R.id.tvUpi);

        etFullName = findViewById(R.id.etFullName);
        etEmail    = findViewById(R.id.etEmail);
        etPhone    = findViewById(R.id.etPhone);
        etAddress  = findViewById(R.id.etAddress);
        etUpi      = findViewById(R.id.etUpi);

        btnEditSave   = findViewById(R.id.btnEditSave);
        btnCancel     = findViewById(R.id.btnCancel);
        progressBar   = findViewById(R.id.progressProfile);

        loadProfile();

        btnEditSave.setOnClickListener(v -> {
            if (isEditMode) {
                saveProfile();   // currently in edit mode → save
            } else {
                switchToEditMode();
            }
        });

        btnCancel.setOnClickListener(v -> switchToViewMode());
    }

    /** Load data from Firestore (users / uid) */
    private void loadProfile() {
        progressBar.setVisibility(View.VISIBLE);

        db.collection("users").document(uid).get()
                .addOnSuccessListener(this::applySnapshotToViews)
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to load profile: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void applySnapshotToViews(DocumentSnapshot snap) {
        progressBar.setVisibility(View.GONE);

        String name    = snap.getString("name");
        String email   = snap.getString("email");
        String phone   = snap.getString("phone");
        String address = snap.getString("address");
        String upi     = snap.getString("upiId");

        tvFullName.setText(!TextUtils.isEmpty(name) ? name : "-");
        tvEmail.setText(!TextUtils.isEmpty(email) ? email : "-");
        tvPhone.setText(!TextUtils.isEmpty(phone) ? phone : "-");
        tvAddress.setText(!TextUtils.isEmpty(address) ? address : "-");
        tvUpi.setText(!TextUtils.isEmpty(upi) ? upi : "Not set");

        // Put same values into EditTexts for editing later
        etFullName.setText(name);
        etEmail.setText(email);
        etPhone.setText(phone);
        etAddress.setText(address);
        etUpi.setText(upi);
    }

    /** Switch UI to edit mode */
    private void switchToEditMode() {
        isEditMode = true;
        btnEditSave.setText("Save");
        btnCancel.setVisibility(View.VISIBLE);

        // Show EditTexts
        etFullName.setVisibility(View.VISIBLE);
        etEmail.setVisibility(View.VISIBLE);
        etPhone.setVisibility(View.VISIBLE);
        etAddress.setVisibility(View.VISIBLE);
        etUpi.setVisibility(View.VISIBLE);

        // Hide TextViews
        tvFullName.setVisibility(View.GONE);
        tvEmail.setVisibility(View.GONE);
        tvPhone.setVisibility(View.GONE);
        tvAddress.setVisibility(View.GONE);
        tvUpi.setVisibility(View.GONE);
    }

    /** Switch UI back to view mode (no editing) */
    private void switchToViewMode() {
        isEditMode = false;
        btnEditSave.setText("Edit Profile");
        btnCancel.setVisibility(View.GONE);

        // Hide EditTexts
        etFullName.setVisibility(View.GONE);
        etEmail.setVisibility(View.GONE);
        etPhone.setVisibility(View.GONE);
        etAddress.setVisibility(View.GONE);
        etUpi.setVisibility(View.GONE);

        // Show TextViews
        tvFullName.setVisibility(View.VISIBLE);
        tvEmail.setVisibility(View.VISIBLE);
        tvPhone.setVisibility(View.VISIBLE);
        tvAddress.setVisibility(View.VISIBLE);
        tvUpi.setVisibility(View.VISIBLE);
    }

    /** Validate + save to Firestore */
    private void saveProfile() {
        String name    = etFullName.getText().toString().trim();
        String email   = etEmail.getText().toString().trim();
        String phone   = etPhone.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String upi     = etUpi.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Name and Email are required", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        Map<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("email", email);
        map.put("phone", phone);
        map.put("address", address);
        map.put("upiId", upi);

        db.collection("users").document(uid)
                .update(map)
                .addOnSuccessListener(unused -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
                    // Update TextViews with latest data and go back to view mode
                    tvFullName.setText(name);
                    tvEmail.setText(email);
                    tvPhone.setText(!TextUtils.isEmpty(phone) ? phone : "-");
                    tvAddress.setText(!TextUtils.isEmpty(address) ? address : "-");
                    tvUpi.setText(!TextUtils.isEmpty(upi) ? upi : "Not set");

                    switchToViewMode();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
