package com.example.capstone_project_2025;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;

import org.json.JSONObject;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class BCartPaymentActivity extends AppCompatActivity implements PaymentResultListener {

    Button btnPayNow;
    String amount, cropName, farmerId, productId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bcart_payment);

        btnPayNow = findViewById(R.id.btnPayNow);

        amount = getIntent().getStringExtra("price");
        cropName = getIntent().getStringExtra("cropName");
        farmerId = getIntent().getStringExtra("farmerId");
        productId = getIntent().getStringExtra("productId");

        Checkout.preload(getApplicationContext());

        btnPayNow.setOnClickListener(v -> createOrderOnServer(amount));
    }

    private void createOrderOnServer(String amount) {

        String url = "https://us-central1-market-access-for-farmer-4b881.cloudfunctions.net/api/createOrder";

        int amt = Integer.parseInt(amount);

        JSONObject json = new JSONObject();
        try { json.put("amount", amt); } catch (Exception e) {}

        JsonObjectRequest req = new JsonObjectRequest(Request.Method.POST, url, json,
                response -> {
                    try {
                        String orderId = response.getString("id");
                        startPayment(orderId, amt);
                    } catch (Exception e) {
                        Toast.makeText(this, "Parsing error!", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Order creation failed!", Toast.LENGTH_SHORT).show());

        Volley.newRequestQueue(this).add(req);
    }

    private void startPayment(String orderId, int amount) {

        Checkout checkout = new Checkout();
        checkout.setKeyID("rzp_test_RmcY3WGQ6Yetp7");

        try {
            JSONObject options = new JSONObject();

            options.put("name", "Crop Purchase");
            options.put("description", "Payment for crop");
            options.put("order_id", orderId);
            options.put("currency", "INR");
            options.put("amount", amount * 100);

            checkout.open(BCartPaymentActivity.this, options);

        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onPaymentSuccess(String paymentId) {
        Toast.makeText(this, "Payment Success: " + paymentId, Toast.LENGTH_LONG).show();
        saveOrder(paymentId);
    }

    @Override
    public void onPaymentError(int code, String response) {
        Toast.makeText(this, "Payment Failed!", Toast.LENGTH_LONG).show();
    }

    private void saveOrder(String paymentId) {

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseAuth auth = FirebaseAuth.getInstance();

        String buyerId = auth.getCurrentUser().getUid();
        String orderId = "ORDER_" + System.currentTimeMillis();
        long time = System.currentTimeMillis();

        // ---------- FETCH BUYER DETAILS ----------
        db.collection("buyers")
                .document(buyerId)
                .get()
                .addOnSuccessListener(buyerDoc -> {

                    String buyerName = buyerDoc.getString("name");
                    String buyerPhone = buyerDoc.getString("phone");

                    // ---------- SAVE BUYER ORDER ----------
                    Map<String, Object> order = new HashMap<>();
                    order.put("userId", buyerId);
                    order.put("buyerId", buyerId);
                    order.put("farmerId", farmerId);
                    order.put("cropName", cropName);
                    order.put("amount", amount);
                    order.put("paymentId", paymentId);
                    order.put("dateTime", time);
                    order.put("productId", productId);

                    db.collection("Orders")
                            .document(orderId)
                            .set(order);

                    // ---------- SAVE FARMER ORDER ----------
                    Map<String, Object> farmerOrder = new HashMap<>(order);
                    farmerOrder.put("buyerName", buyerName);
                    farmerOrder.put("buyerPhone", buyerPhone);

                    db.collection("farmer_orders")
                            .add(farmerOrder);

                    // ---------- DONE ----------
                    Toast.makeText(this, "Order Saved!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(BCartPaymentActivity.this, BOrdersActivity.class));
                    finish();
                });
    }
}
