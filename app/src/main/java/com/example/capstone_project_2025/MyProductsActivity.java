package com.example.capstone_project_2025;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class MyProductsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvNoProducts;
    private ProductAdapter adapter;
    private List<Product> productList;

    private FirebaseFirestore db;
    private String farmerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_products);

        recyclerView = findViewById(R.id.recyclerProducts);
        tvNoProducts = findViewById(R.id.tvNoResults);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        productList = new ArrayList<>();
        adapter = new ProductAdapter(productList);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        farmerId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        listenToProducts();
    }

    /** 🔁 Listen to Firestore for real-time changes */
    private void listenToProducts() {
        db.collection("products")
                .whereEqualTo("farmerId", farmerId)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) return;

                    productList.clear();
                    for (DocumentChange dc : snapshots.getDocumentChanges()) {
                        Product product = dc.getDocument().toObject(Product.class);
                        product.id = dc.getDocument().getId(); // store Firestore docId
                        productList.add(product);
                    }
                    adapter.notifyDataSetChanged();
                    tvNoProducts.setVisibility(productList.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }

    /** 🧩 Product model class */
    public static class Product {
        public String id;
        private String cropName, category, imageUrl;
        private int price, quantity;

        public Product() {} // Firestore requires empty constructor

        public String getCropName() { return cropName; }
        public String getCategory() { return category; }
        public String getImageUrl() { return imageUrl; }
        public int getPrice() { return price; }
        public int getQuantity() { return quantity; }
    }

    /** 🧱 RecyclerView Adapter */
    private class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
        private final List<Product> products;

        ProductAdapter(List<Product> products) {
            this.products = products;
        }

        @NonNull
        @Override
        public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LinearLayout row = new LinearLayout(parent.getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(16, 16, 16, 16);
            row.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);

            ImageView ivImage = new ImageView(parent.getContext());
            ivImage.setLayoutParams(new LinearLayout.LayoutParams(200, 200));
            ivImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
            row.addView(ivImage);

            LinearLayout col = new LinearLayout(parent.getContext());
            col.setOrientation(LinearLayout.VERTICAL);
            col.setPadding(24, 0, 0, 0);

            TextView tvName = new TextView(parent.getContext());
            tvName.setTextSize(18f);
            tvName.setTextColor(0xFF000000);
            col.addView(tvName);

            TextView tvDetails = new TextView(parent.getContext());
            tvDetails.setTextSize(14f);
            tvDetails.setTextColor(0xFF666666);
            col.addView(tvDetails);

            row.addView(col);

            return new ProductViewHolder(row, ivImage, tvName, tvDetails);
        }

        @Override
        public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
            Product product = products.get(position);

            holder.tvName.setText(product.getCropName());
            holder.tvDetails.setText("₹" + product.getPrice() +
                    " | Qty: " + product.getQuantity() +
                    " | " + product.getCategory());

            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                Glide.with(holder.itemView.getContext())
                        .load(product.getImageUrl())
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .into(holder.ivImage);
            } else {
                holder.ivImage.setImageResource(android.R.drawable.ic_menu_report_image);
            }

            // Add click listener for Edit/Delete
            holder.itemView.setOnClickListener(v -> showOptions(product));
        }

        @Override
        public int getItemCount() {
            return products.size();
        }

        class ProductViewHolder extends RecyclerView.ViewHolder {
            ImageView ivImage;
            TextView tvName, tvDetails;

            ProductViewHolder(@NonNull View itemView, ImageView ivImage, TextView tvName, TextView tvDetails) {
                super(itemView);
                this.ivImage = ivImage;
                this.tvName = tvName;
                this.tvDetails = tvDetails;
            }
        }
    }

    /** ✏️ Edit or Delete options popup */
    private void showOptions(Product product) {
        String[] options = {"Edit", "Delete"};
        new AlertDialog.Builder(this)
                .setTitle(product.getCropName())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showEditDialog(product);
                    } else if (which == 1) {
                        deleteProduct(product);
                    }
                })
                .show();
    }

    /** 🛠 Edit product details */
    private void showEditDialog(Product product) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText etPrice = new EditText(this);
        etPrice.setHint("Price");
        etPrice.setText(String.valueOf(product.getPrice()));
        layout.addView(etPrice);

        EditText etQty = new EditText(this);
        etQty.setHint("Quantity");
        etQty.setText(String.valueOf(product.getQuantity()));
        layout.addView(etQty);

        new AlertDialog.Builder(this)
                .setTitle("Edit Product")
                .setView(layout)
                .setPositiveButton("Update", (d, w) -> {
                    String priceStr = etPrice.getText().toString().trim();
                    String qtyStr = etQty.getText().toString().trim();

                    if (priceStr.isEmpty() || qtyStr.isEmpty()) {
                        Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int newPrice = Integer.parseInt(priceStr);
                    int newQty = Integer.parseInt(qtyStr);

                    DocumentReference ref = db.collection("products").document(product.id);
                    ref.update("price", newPrice, "quantity", newQty)
                            .addOnSuccessListener(v -> Toast.makeText(this, "Updated Successfully", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /** 🗑 Delete product */
    private void deleteProduct(Product product) {
        db.collection("products").document(product.id)
                .delete()
                .addOnSuccessListener(v -> Toast.makeText(this, "Deleted Successfully", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
