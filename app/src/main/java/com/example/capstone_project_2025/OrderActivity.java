package com.example.capstone_project_2025;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class OrderActivity extends AppCompatActivity {

    LinearLayout container;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);

        container = findViewById(R.id.orderContainer);

        loadOrders();
    }

    private void loadOrders() {

        String farmerId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore.getInstance()
                .collection("farmer_orders")
                .whereEqualTo("farmerId", farmerId)
                .get()
                .addOnSuccessListener(q -> {

                    if (q.isEmpty()) {
                        addText("No orders received yet.");
                        return;
                    }

                    for (var doc : q) {
                        String crop = doc.getString("cropName");
                        String amount = doc.getString("amount");
                        String buyerName = doc.getString("buyerName");
                        String buyerPhone = doc.getString("buyerPhone");
                        String paymentId = doc.getString("paymentId");
                        long date = doc.getLong("dateTime");

                        addText(
                                "Crop: " + crop +
                                        "\nBuyer: " + buyerName +
                                        "\nPhone: " + buyerPhone +
                                        "\nAmount: ₹" + amount +
                                        "\nPayment ID: " + paymentId +
                                        "\nDate: " + date
                        );
                    }

                });
    }

    private void addText(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(17f);
        tv.setPadding(20, 20, 20, 20);
        tv.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 30);

        tv.setLayoutParams(params);
        container.addView(tv);
    }
}
