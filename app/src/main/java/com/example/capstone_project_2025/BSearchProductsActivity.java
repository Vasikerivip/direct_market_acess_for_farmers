package com.example.capstone_project_2025;

import android.app.Dialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.github.chrisbanes.photoview.PhotoView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.*;

public class BSearchProductsActivity extends AppCompatActivity {

    private EditText etSearch;
    private Button btnSearch;
    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<Product> productList = new ArrayList<>();
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bsearch_products);

        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        recyclerView = findViewById(R.id.recyclerProducts);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(productList);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        btnSearch.setOnClickListener(v -> {
            String query = etSearch.getText().toString().trim();
            if (query.isEmpty()) {
                Toast.makeText(this, "Enter crop name", Toast.LENGTH_SHORT).show();
            } else {
                searchProducts(query);
            }
        });
    }

    private void searchProducts(String cropName) {
        db.collection("products")
                .whereEqualTo("cropName", cropName)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    productList.clear();

                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        Product product = doc.toObject(Product.class);

                        // ⭐ ADDING IMPORTANT FIELDS ⭐
                        product.setProductId(doc.getId());
                        product.setFarmerId(doc.getString("farmerId"));
                        product.setFarmerName(doc.getString("farmerName"));
                        product.setFarmerPhone(doc.getString("farmerPhone"));

                        productList.add(product);
                    }

                    if (productList.isEmpty()) {
                        Toast.makeText(this, "No crops found", Toast.LENGTH_SHORT).show();
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    // ---------------------- Product Model ----------------------
    public static class Product {
        private String cropName, category, imageUrl;
        private String farmerName, farmerPhone;
        private String farmerId, productId;
        private int price, quantity;

        public Product() {}

        // Getters
        public String getCropName() { return cropName; }
        public String getCategory() { return category; }
        public String getImageUrl() { return imageUrl; }
        public int getPrice() { return price; }
        public int getQuantity() { return quantity; }
        public String getFarmerName() { return farmerName; }
        public String getFarmerPhone() { return farmerPhone; }
        public String getFarmerId() { return farmerId; }
        public String getProductId() { return productId; }

        // Setters
        public void setFarmerId(String farmerId) { this.farmerId = farmerId; }
        public void setProductId(String productId) { this.productId = productId; }
        public void setFarmerName(String farmerName) { this.farmerName = farmerName; }
        public void setFarmerPhone(String farmerPhone) { this.farmerPhone = farmerPhone; }
    }

    // ---------------------- Adapter ----------------------
    private class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

        private final List<Product> products;

        ProductAdapter(List<Product> products) {
            this.products = products;
        }

        @NonNull
        @Override
        public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            android.content.Context context = parent.getContext();

            LinearLayout layout = new LinearLayout(context);
            layout.setOrientation(LinearLayout.HORIZONTAL);
            layout.setPadding(16, 16, 16, 16);
            layout.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);

            ImageView ivImage = new ImageView(context);
            ivImage.setLayoutParams(new LinearLayout.LayoutParams(250, 250));
            ivImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
            layout.addView(ivImage);

            LinearLayout col = new LinearLayout(context);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setPadding(20, 0, 0, 0);

            TextView tvCrop = new TextView(context);
            tvCrop.setTextSize(18f);
            tvCrop.setTextColor(Color.BLACK);
            col.addView(tvCrop);

            TextView tvDetails = new TextView(context);
            tvDetails.setTextSize(14f);
            tvDetails.setTextColor(Color.DKGRAY);
            col.addView(tvDetails);

            TextView tvFarmer = new TextView(context);
            tvFarmer.setTextSize(13f);
            tvFarmer.setTextColor(Color.GRAY);
            col.addView(tvFarmer);

            Button btnAddToCart = new Button(context);
            btnAddToCart.setText("Add to Cart");
            btnAddToCart.setBackgroundColor(0xFF6200EE);
            btnAddToCart.setTextColor(Color.WHITE);
            col.addView(btnAddToCart);

            layout.addView(col);

            return new ProductViewHolder(layout, ivImage, tvCrop, tvDetails, tvFarmer, btnAddToCart);
        }

        @Override
        public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
            Product product = products.get(position);

            holder.tvCrop.setText(product.getCropName());
            holder.tvDetails.setText("₹" + product.getPrice() + " | " + product.getQuantity() + "kg | " + product.getCategory());
            holder.tvFarmer.setText("Farmer: " + product.getFarmerName() + " | " + product.getFarmerPhone());

            Glide.with(holder.itemView.getContext())
                    .load(product.getImageUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(holder.ivImage);

            holder.ivImage.setOnClickListener(v -> showZoomDialog(product.getImageUrl()));

            holder.btnAddToCart.setOnClickListener(v -> addToCart(product));
        }

        @Override
        public int getItemCount() {
            return products.size();
        }

        class ProductViewHolder extends RecyclerView.ViewHolder {
            ImageView ivImage;
            TextView tvCrop, tvDetails, tvFarmer;
            Button btnAddToCart;

            ProductViewHolder(@NonNull View itemView, ImageView ivImage, TextView tvCrop,
                              TextView tvDetails, TextView tvFarmer, Button btnAddToCart) {
                super(itemView);
                this.ivImage = ivImage;
                this.tvCrop = tvCrop;
                this.tvDetails = tvDetails;
                this.tvFarmer = tvFarmer;
                this.btnAddToCart = btnAddToCart;
            }
        }
    }

    // ---------------------- Add to Cart ----------------------
    private void addToCart(Product product) {
        String buyerId = mAuth.getCurrentUser().getUid();

        Map<String, Object> cartItem = new HashMap<>();
        cartItem.put("buyerId", buyerId);
        cartItem.put("cropName", product.getCropName());
        cartItem.put("price", product.getPrice());
        cartItem.put("quantity", product.getQuantity());
        cartItem.put("imageUrl", product.getImageUrl());
        cartItem.put("farmerName", product.getFarmerName());
        cartItem.put("farmerPhone", product.getFarmerPhone());
        cartItem.put("farmerId", product.getFarmerId());   // ⭐ IMPORTANT
        cartItem.put("productId", product.getProductId()); // ⭐ IMPORTANT
        cartItem.put("timestamp", System.currentTimeMillis());

        db.collection("cart")
                .add(cartItem)
                .addOnSuccessListener(d ->
                        Toast.makeText(this, product.getCropName() + " added to cart", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void showZoomDialog(String imageUrl) {
        Dialog dialog = new Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);

        LinearLayout layout = new LinearLayout(this);
        layout.setBackgroundColor(0xCC000000);
        layout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT));

        PhotoView photoView = new PhotoView(this);
        photoView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT));

        Glide.with(this).load(imageUrl).into(photoView);
        layout.addView(photoView);

        dialog.setContentView(layout);
        photoView.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
