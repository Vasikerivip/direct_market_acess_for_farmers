package com.example.capstone_project_2025;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

public class BOrdersActivity extends AppCompatActivity {

    private LinearLayout ordersContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_borders);

        ordersContainer = findViewById(R.id.ordersContainer);

        loadOrders();
    }

    private void loadOrders() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseAuth auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() == null) {
            addMessage("No user logged in.");
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        db.collection("Orders")
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot query) {
                        if (query == null || query.isEmpty()) {
                            addMessage("No orders found.");
                            return;
                        }

                        // Clear previous views (in case)
                        ordersContainer.removeAllViews();

                        for (DocumentSnapshot doc : query) {
                            if (doc == null) continue;

                            String orderId = safeGetString(doc, "orderId");
                            String paymentId = safeGetString(doc, "paymentId");
                            String amount = doc.get("amount") != null ? String.valueOf(doc.get("amount")) : "0";
                            String dateTime = safeGetString(doc, "dateTime");

                            addOrderCard(orderId, paymentId, amount, dateTime);
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        addMessage("Failed to load orders: " + e.getMessage());
                    }
                });
    }

    private String safeGetString(DocumentSnapshot doc, String key) {
        try {
            Object o = doc.get(key);
            return o != null ? String.valueOf(o) : "";
        } catch (Exception e) {
            return "";
        }
    }

    private void addOrderCard(String orderId, String paymentId, String amount, String dateTime) {

        TextView tv = new TextView(this);
        int padding = dpToPx(12);
        tv.setPadding(padding, padding, padding, padding);
        tv.setTextSize(16f);
        tv.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);

        StringBuilder sb = new StringBuilder();
        sb.append("Order ID: ").append(orderId.isEmpty() ? "—" : orderId);
        sb.append("\nPayment ID: ").append(paymentId.isEmpty() ? "—" : paymentId);
        sb.append("\nAmount: ₹").append(amount.isEmpty() ? "0" : amount);
        sb.append("\nDate: ").append(dateTime.isEmpty() ? "—" : dateTime);

        tv.setText(sb.toString());

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        int margin = dpToPx(12);
        params.setMargins(0, 0, 0, margin);
        tv.setLayoutParams(params);

        ordersContainer.addView(tv);
    }

    private void addMessage(String message) {
        TextView tv = new TextView(this);
        int padding = dpToPx(12);
        tv.setPadding(padding, padding, padding, padding);
        tv.setText(message);
        tv.setTextSize(18f);
        ordersContainer.addView(tv);
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}
