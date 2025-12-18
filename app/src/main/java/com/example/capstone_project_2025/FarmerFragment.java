package com.example.capstone_project_2025;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

public class FarmerFragment extends Fragment {

    CardView cardAddProduct, cardMyProducts, cardOrders,cardProfile, cardSettings,cardMandiPrices,cardnearby;

    @SuppressLint("MissingInflatedId")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_farmer, container, false);

        // Initialize cards
        cardAddProduct = view.findViewById(R.id.cardAddProduct);
        cardMyProducts = view.findViewById(R.id.cardMyProducts);
        cardOrders = view.findViewById(R.id.cardOrders);
        cardProfile = view.findViewById(R.id.cardProfile);
        cardSettings = view.findViewById(R.id.cardSettings);
        cardMandiPrices = view.findViewById(R.id.cardMandiPrices);
        cardnearby=view.findViewById(R.id.cardnearby);



        // Listeners
        cardAddProduct.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), AddProductActivity.class)));

        cardMyProducts.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), MyProductsActivity.class)));
        cardMandiPrices.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), MandiPriceActivity.class)));

        cardOrders.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), OrderActivity.class)));


        cardProfile.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), ProfileActivity.class)));

        cardSettings.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), SettingsActivity.class)));
        cardnearby.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), NearbyActivity.class)));


        return view;
    }

}
