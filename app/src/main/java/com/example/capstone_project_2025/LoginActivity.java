package com.example.capstone_project_2025;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseStorage storage;

    EditText etEmail, etPassword;
    Button btnLogin, btnSignup, btnUploadId;
    TextView tvUploadStatus;
    RadioGroup rgRole;
    RadioButton rbFarmer, rbBuyer;

    Uri fileUri;
    private static final int PICK_IMAGE_REQUEST = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        // UI
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnSignup = findViewById(R.id.btnSignup);
        btnUploadId = findViewById(R.id.btnUploadId);
        tvUploadStatus = findViewById(R.id.tvUploadStatus);
        rgRole = findViewById(R.id.rgRole);
        rbFarmer = findViewById(R.id.rbFarmer);
        rbBuyer = findViewById(R.id.rbBuyer);

        // Button actions
        btnUploadId.setOnClickListener(v -> selectFile());
        btnSignup.setOnClickListener(v -> signupUser());
        btnLogin.setOnClickListener(v -> loginUser());
    }

    // Pick ID proof image
    private void selectFile() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Select ID Proof"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            fileUri = data.getData();
            tvUploadStatus.setText("Selected: " + fileUri.getLastPathSegment());
        }
    }

    // Signup with Firebase
    private void signupUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String role = rbFarmer.isChecked() ? "Farmer" : (rbBuyer.isChecked() ? "Buyer" : "");

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Enter email & password", Toast.LENGTH_SHORT).show();
            return;
        }
        if (role.isEmpty()) {
            Toast.makeText(this, "Select Farmer or Buyer", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(LoginActivity.this, task -> {
                    if (!task.isSuccessful()) {
                        Toast.makeText(LoginActivity.this,
                                "Signup failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user == null) {
                        Toast.makeText(LoginActivity.this, "Signup OK but user is null", Toast.LENGTH_LONG).show();
                        return;
                    }

                    String uid = user.getUid();
                    Toast.makeText(LoginActivity.this, "Firebase Auth success, UID: " + uid, Toast.LENGTH_LONG).show();

                    // ⚡ Debugging step: First confirm Firestore save works even without file upload
                    if ("Farmer".equals(role) && fileUri != null) {
                        StorageReference ref = storage.getReference("farmer_ids/" + uid + ".jpg");
                        ref.putFile(fileUri)
                                .addOnSuccessListener(ss -> {
                                    Toast.makeText(LoginActivity.this, "File uploaded successfully", Toast.LENGTH_SHORT).show();
                                    ref.getDownloadUrl().addOnSuccessListener(uri ->
                                            saveUser(uid, email, role, uri.toString()));
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(LoginActivity.this,
                                            "Upload failed: " + e.getMessage(),
                                            Toast.LENGTH_LONG).show();
                                    // Still save user without file if upload fails
                                    saveUser(uid, email, role, null);
                                });
                    } else {
                        // No file selected or role is Buyer → save directly
                        saveUser(uid, email, role, null);
                    }
                });
    }


    // Save user info to Firestore
    private void saveUser(String uid, String email, String role, @Nullable String idProofUrl) {
        Map<String, Object> map = new HashMap<>();
        map.put("email", email);
        map.put("role", role);
        if (idProofUrl != null) map.put("idProofUrl", idProofUrl);

        db.collection("users").document(uid).set(map)
                .addOnSuccessListener(v -> {
                    Toast.makeText(LoginActivity.this,
                            "Signup successful! Role: " + role,
                            Toast.LENGTH_SHORT).show();

                    // Debug log for Firestore
                    android.util.Log.d("FIRESTORE_DEBUG", "User saved: " + map.toString());

                    // Move to MainActivity
                    goToMain(role);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(LoginActivity.this,
                            "Save failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();

                    // Debug log for Firestore failure
                    android.util.Log.e("FIRESTORE_DEBUG", "Error saving user", e);
                });
    }


    // Login with Firebase
    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Enter email & password", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(LoginActivity.this, task -> {
                    if (!task.isSuccessful()) {
                        Toast.makeText(LoginActivity.this,
                                "Login failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    String uid = mAuth.getCurrentUser().getUid();
                    db.collection("users").document(uid).get()
                            .addOnSuccessListener(doc -> {
                                if (doc.exists()) {
                                    String role = doc.getString("role");
                                    goToMain(role);
                                } else {
                                    Toast.makeText(LoginActivity.this,
                                            "User role not found", Toast.LENGTH_LONG).show();
                                }
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(LoginActivity.this,
                                            "Fetch role failed: " + e.getMessage(),
                                            Toast.LENGTH_LONG).show());
                });
    }

    // Move to MainActivity
    private void goToMain(String role) {
        Intent i = new Intent(LoginActivity.this, MainActivity.class);
        i.putExtra("role", role);
        startActivity(i);
        finish(); // don’t allow back navigation
    }
}
