package com.example.capstone_project_2025;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private Context context;
    private List<Product> productList;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    public ProductAdapter(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        holder.tvName.setText(product.getName());
        holder.tvPrice.setText("Price: ₹" + product.getPrice());
        holder.tvQuantity.setText("Qty: " + product.getQuantity());

        Glide.with(context).load(product.getImageUrl()).into(holder.ivProduct);

        // Edit product
        holder.btnEdit.setOnClickListener(v -> showEditDialog(product));

        // Delete product
        holder.btnDelete.setOnClickListener(v ->
                db.collection("products").document(product.getId())
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            productList.remove(position);
                            notifyItemRemoved(position);
                            Toast.makeText(context, "Product deleted", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(context, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                        )
        );
    }

    private void showEditDialog(Product product) {
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_edit_product, null);
        EditText etPrice = dialogView.findViewById(R.id.etEditPrice);
        EditText etQuantity = dialogView.findViewById(R.id.etEditQuantity);
        Button btnUpdate = dialogView.findViewById(R.id.btnUpdateProduct);

        etPrice.setText(String.valueOf(product.getPrice()));
        etQuantity.setText(String.valueOf(product.getQuantity()));

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(dialogView)
                .create();

        btnUpdate.setOnClickListener(v -> {
            double newPrice = Double.parseDouble(etPrice.getText().toString());
            int newQuantity = Integer.parseInt(etQuantity.getText().toString());

            db.collection("products").document(product.getId())
                    .update("price", newPrice, "quantity", newQuantity)
                    .addOnSuccessListener(aVoid -> {
                        product.setPrice(newPrice);
                        product.setQuantity(newQuantity);
                        notifyDataSetChanged();
                        Toast.makeText(context, "Product updated", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(context, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });

        dialog.show();
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvName, tvPrice, tvQuantity;
        ImageButton btnEdit, btnDelete;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.ivProduct);
            tvName = itemView.findViewById(R.id.tvProductName);
            tvPrice = itemView.findViewById(R.id.tvProductPrice);
            tvQuantity = itemView.findViewById(R.id.tvProductQuantity);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
