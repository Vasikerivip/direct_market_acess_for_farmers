package com.example.capstone_project_2025;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.HashMap;
import java.util.Map;

public class AddProductActivity extends AppCompatActivity {

    // UI elements
    private LinearLayout catalogCropForm, customCropForm;
    private TextView tvSelectedCrop, tvCatalogImageStatus, tvOtherImageStatus;
    private EditText etCatalogPrice, etCatalogQuantity, etCropName, etOtherPrice, etOtherQuantity;
    private Spinner spCategory;
    private Button btnCatalogUploadImage, btnCatalogSubmit, btnOtherUploadImage, btnOtherSubmit, btnAddProduct, btnAddOtherCrop;

    // Firebase
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private FirebaseAuth mAuth;

    private Uri catalogImageUri, otherImageUri;
    private static final int PICK_IMAGE_CATALOG = 1001;
    private static final int PICK_IMAGE_OTHER = 1002;
    private String selectedCrop = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Catalog crop UI
        catalogCropForm = findViewById(R.id.catalogCropForm);
        tvSelectedCrop = findViewById(R.id.tvSelectedCrop);
        etCatalogPrice = findViewById(R.id.etCatalogPrice);
        etCatalogQuantity = findViewById(R.id.etCatalogQuantity);
        btnCatalogUploadImage = findViewById(R.id.btnCatalogUploadImage);
        btnCatalogSubmit = findViewById(R.id.btnCatalogSubmit);
        tvCatalogImageStatus = findViewById(R.id.tvCatalogImageStatus);

        // Custom crop UI
        customCropForm = findViewById(R.id.customCropForm);
        etCropName = findViewById(R.id.etCropName);
        spCategory = findViewById(R.id.spCategory);
        etOtherPrice = findViewById(R.id.etOtherPrice);
        etOtherQuantity = findViewById(R.id.etOtherQuantity);
        btnOtherUploadImage = findViewById(R.id.btnOtherUploadImage);
        btnOtherSubmit = findViewById(R.id.btnOtherSubmit);
        tvOtherImageStatus = findViewById(R.id.tvOtherImageStatus);

        // Buttons
        btnAddProduct = findViewById(R.id.btnAddProduct);
        btnAddOtherCrop = findViewById(R.id.btnAddOtherCrop);

        // Category Spinner
        String[] categories = {"Fruits", "Vegetables", "Grains", "Others"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);

        // Select crop from catalog
        findViewById(R.id.itemWheat).setOnClickListener(v -> selectCrop("Wheat"));
        findViewById(R.id.itempaddy).setOnClickListener(v -> selectCrop("Paddy"));
        findViewById(R.id.itempromoganate).setOnClickListener(v -> selectCrop("Pomegranate"));
        findViewById(R.id.itemtomato).setOnClickListener(v -> selectCrop("Tomato"));
        findViewById(R.id.itembanana).setOnClickListener(v -> selectCrop("Banana"));
        findViewById(R.id.itemcorn).setOnClickListener(v -> selectCrop("Corn"));
        findViewById(R.id.itemcotton).setOnClickListener(v -> selectCrop("Cotton"));
        findViewById(R.id.itemgrapes).setOnClickListener(v -> selectCrop("Grapes"));
        findViewById(R.id.itemgroundnut).setOnClickListener(v -> selectCrop("Groundnut"));
        findViewById(R.id.itemsugarcane).setOnClickListener(v -> selectCrop("Sugarcane"));
        findViewById(R.id.itemonion).setOnClickListener(v -> selectCrop("Onion"));
        findViewById(R.id.itemCarrot).setOnClickListener(v -> selectCrop("Carrot"));

        // Buttons actions
        btnAddProduct.setOnClickListener(v -> {
            if (selectedCrop == null) {
                Toast.makeText(this, "Select a crop from catalog", Toast.LENGTH_SHORT).show();
            } else {
                catalogCropForm.setVisibility(View.VISIBLE);
                customCropForm.setVisibility(View.GONE);
                tvSelectedCrop.setText("Selected Crop: " + selectedCrop);
            }
        });

        btnAddOtherCrop.setOnClickListener(v -> {
            customCropForm.setVisibility(View.VISIBLE);
            catalogCropForm.setVisibility(View.GONE);
        });

        btnCatalogUploadImage.setOnClickListener(v -> pickImage(PICK_IMAGE_CATALOG));
        btnOtherUploadImage.setOnClickListener(v -> pickImage(PICK_IMAGE_OTHER));

        btnCatalogSubmit.setOnClickListener(v -> submitCatalogCrop());
        btnOtherSubmit.setOnClickListener(v -> submitCustomCrop());
    }

    private void selectCrop(String cropName) {
        selectedCrop = cropName;
        Toast.makeText(this, "Selected: " + cropName, Toast.LENGTH_SHORT).show();
    }

    private void pickImage(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(intent, requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            if (requestCode == PICK_IMAGE_CATALOG) {
                catalogImageUri = uri;
                tvCatalogImageStatus.setText("Selected: " + uri.getLastPathSegment());
            } else if (requestCode == PICK_IMAGE_OTHER) {
                otherImageUri = uri;
                tvOtherImageStatus.setText("Selected: " + uri.getLastPathSegment());
            }
        }
    }

    private void submitCatalogCrop() {
        if (selectedCrop == null) {
            Toast.makeText(this, "Please select a crop", Toast.LENGTH_SHORT).show();
            return;
        }

        String price = etCatalogPrice.getText().toString().trim();
        String quantity = etCatalogQuantity.getText().toString().trim();

        if (price.isEmpty() || quantity.isEmpty() || catalogImageUri == null) {
            Toast.makeText(this, "Fill all fields & upload an image", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = mAuth.getCurrentUser().getUid();
        StorageReference ref = storage.getReference("products/" + uid + "_" + selectedCrop + ".jpg");

        ref.putFile(catalogImageUri)
                .addOnSuccessListener(taskSnapshot -> ref.getDownloadUrl().addOnSuccessListener(uri -> {
                    Map<String, Object> product = new HashMap<>();
                    product.put("cropName", selectedCrop);
                    product.put("category", "Catalog");
                    product.put("price", Integer.parseInt(price));
                    product.put("quantity", Integer.parseInt(quantity));
                    product.put("imageUrl", uri.toString());
                    product.put("farmerId", uid);
                    product.put("timestamp", System.currentTimeMillis());

                    db.collection("products").add(product)
                            .addOnSuccessListener(documentReference ->
                                    Toast.makeText(this, "Catalog Crop Added Successfully!", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Error saving data: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }))
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Image upload failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void submitCustomCrop() {
        String name = etCropName.getText().toString().trim();
        String category = spCategory.getSelectedItem().toString();
        String price = etOtherPrice.getText().toString().trim();
        String quantity = etOtherQuantity.getText().toString().trim();

        if (name.isEmpty() || price.isEmpty() || quantity.isEmpty() || otherImageUri == null) {
            Toast.makeText(this, "Fill all fields & upload an image", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = mAuth.getCurrentUser().getUid();
        StorageReference ref = storage.getReference("products/" + uid + "_" + name + ".jpg");

        ref.putFile(otherImageUri)
                .addOnSuccessListener(taskSnapshot -> ref.getDownloadUrl().addOnSuccessListener(uri -> {
                    Map<String, Object> product = new HashMap<>();
                    product.put("cropName", name);
                    product.put("category", category);
                    product.put("price", Integer.parseInt(price));
                    product.put("quantity", Integer.parseInt(quantity));
                    product.put("imageUrl", uri.toString());
                    product.put("farmerId", uid);
                    product.put("timestamp", System.currentTimeMillis());

                    db.collection("products").add(product)
                            .addOnSuccessListener(documentReference ->
                                    Toast.makeText(this, "Custom Crop Added Successfully!", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Error saving data: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }))
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Image upload failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
