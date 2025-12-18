package com.example.capstone_project_2025;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

public class BuyerFragment extends Fragment {

    CardView cardSearchProducts, cardCart, cardOrders, cardProfile, cardSettings,cardMandiPrices,cardnearbyb;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_buyer, container, false);

        cardSearchProducts = root.findViewById(R.id.cardSearchProducts);
        cardCart = root.findViewById(R.id.cardCart);
        cardOrders = root.findViewById(R.id.cardOrders);
        cardProfile = root.findViewById(R.id.cardProfile);
        cardSettings = root.findViewById(R.id.cardSettings);
        cardMandiPrices = root.findViewById(R.id.cardMandiPrices);
        cardnearbyb=root.findViewById(R.id.cardnearbyb);

        // 👉 Set click actions
        cardSearchProducts.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), BSearchProductsActivity.class)));

        cardCart.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), BCartActivity.class)));

        cardMandiPrices.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), MandiPriceActivity.class)));

        cardOrders.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), BOrdersActivity.class)));

        cardProfile.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), BProfileActivity.class)));

        cardSettings.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), BSettingsActivity.class)));
        cardnearbyb.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), NearbyActivity.class)));


        return root;
    }
}
