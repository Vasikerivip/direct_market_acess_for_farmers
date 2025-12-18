package com.example.capstone_project_2025;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.View;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.*;

public class BCartActivity extends AppCompatActivity {

    private RecyclerView recyclerCart;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private List<Map<String, Object>> cartItems = new ArrayList<>();
    private CartAdapter adapter;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bcart);

        recyclerCart = findViewById(R.id.recyclerCart);
        recyclerCart.setLayoutManager(new LinearLayoutManager(this));

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        adapter = new CartAdapter(cartItems);
        recyclerCart.setAdapter(adapter);

        loadCartItems();
    }

    private void loadCartItems() {
        String buyerId = mAuth.getCurrentUser().getUid();

        db.collection("cart")
                .whereEqualTo("buyerId", buyerId)
                .get()
                .addOnSuccessListener(snapshots -> {
                    cartItems.clear();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        Map<String, Object> map = doc.getData();
                        map.put("id", doc.getId());  // VERY IMPORTANT !!!
                        cartItems.add(map);
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    private class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
        private final List<Map<String, Object>> items;

        CartAdapter(List<Map<String, Object>> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

            android.content.Context context = parent.getContext();

            LinearLayout layout = new LinearLayout(context);
            layout.setOrientation(LinearLayout.HORIZONTAL);
            layout.setPadding(16, 16, 16, 16);

            ImageView iv = new ImageView(context);
            iv.setLayoutParams(new LinearLayout.LayoutParams(200, 200));
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            layout.addView(iv);

            LinearLayout col = new LinearLayout(context);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setPadding(20, 0, 0, 0);

            TextView tvName = new TextView(context);
            tvName.setTextSize(18f);
            col.addView(tvName);

            TextView tvPrice = new TextView(context);
            tvPrice.setTextSize(15f);
            col.addView(tvPrice);

            // BUY Button
            Button btnBuy = new Button(context);
            btnBuy.setText("Buy Now");
            col.addView(btnBuy);

            // DELETE Button ⭐
            Button btnDelete = new Button(context);
            btnDelete.setText("Delete");
            btnDelete.setBackgroundColor(0xFFD9534F);
            btnDelete.setTextColor(0xFFFFFFFF);
            col.addView(btnDelete);

            layout.addView(col);

            return new CartViewHolder(layout, iv, tvName, tvPrice, btnBuy, btnDelete);
        }

        @Override
        public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
            Map<String, Object> item = items.get(position);

            String cropName = String.valueOf(item.get("cropName"));
            String price = String.valueOf(item.get("price"));
            String imageUrl = String.valueOf(item.get("imageUrl"));
            String farmerId = String.valueOf(item.get("farmerId"));
            String productId = String.valueOf(item.get("productId"));
            String docId = String.valueOf(item.get("id"));  // Needed for delete

            holder.tvName.setText(cropName);
            holder.tvPrice.setText("₹" + price);

            Glide.with(holder.itemView.getContext())
                    .load(imageUrl)
                    .into(holder.ivImage);

            // Buy Now → Go to payment
            holder.btnBuy.setOnClickListener(v -> {
                Intent i = new Intent(BCartActivity.this, BCartPaymentActivity.class);
                i.putExtra("cropName", cropName);
                i.putExtra("price", price);
                i.putExtra("farmerId", farmerId);
                i.putExtra("productId", productId);
                startActivity(i);
            });

            // DELETE button action ⭐⭐⭐⭐⭐
            holder.btnDelete.setOnClickListener(v -> {
                db.collection("cart").document(docId)
                        .delete()
                        .addOnSuccessListener(a -> {
                            Toast.makeText(BCartActivity.this, "Removed from cart", Toast.LENGTH_SHORT).show();

                            // Remove from list
                            items.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, items.size());
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(BCartActivity.this, "Delete failed", Toast.LENGTH_SHORT).show()
                        );
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class CartViewHolder extends RecyclerView.ViewHolder {
            ImageView ivImage;
            TextView tvName, tvPrice;
            Button btnBuy, btnDelete;

            CartViewHolder(@NonNull View itemView, ImageView iv, TextView name,
                           TextView price, Button buy, Button delete) {
                super(itemView);
                ivImage = iv;
                tvName = name;
                tvPrice = price;
                btnBuy = buy;
                btnDelete = delete;
            }
        }
    }
}
