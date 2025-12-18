package com.example.capstone_project_2025;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

public class MandiPriceActivity extends AppCompatActivity {

    Spinner spState, spDistrict, spMarket, spCrop;
    Button btnFetch;
    ProgressBar progress;
    LinearLayout layoutResults;

    String API_KEY = "579b464db66ec23bdd0000019bbbc8da185240374c24a2173ba58623";
    String RESOURCE = "9ef84268-d588-465a-a308-a864a43d0070";

    Map<String, Set<String>> stateDistrictMap = new HashMap<>();
    Map<String, Set<String>> districtMarketMap = new HashMap<>();
    Set<String> allCrops = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mandi_price);

        spState = findViewById(R.id.spState);
        spDistrict = findViewById(R.id.spDistrict);
        spMarket = findViewById(R.id.spMarket);
        spCrop = findViewById(R.id.spCrop);
        btnFetch = findViewById(R.id.btnFetch);
        progress = findViewById(R.id.progress);
        layoutResults = findViewById(R.id.layoutResults);

        fetchMetaData();  // ✅ Loads all states/districts/markets/crops dynamically

        btnFetch.setOnClickListener(v -> fetchPrices());
    }

    /** ✅ Fetch ALL META-DATA: State, District, Market, Commodity */
    private void fetchMetaData() {
        progress.setVisibility(View.VISIBLE);

        String url = "https://api.data.gov.in/resource/" + RESOURCE +
                "?api-key=" + API_KEY + "&format=json&limit=2000";

        new AsyncTask<String, Void, String>() {

            @Override
            protected String doInBackground(String... strings) {
                try {
                    URL u = new URL(strings[0]);
                    HttpURLConnection c = (HttpURLConnection) u.openConnection();

                    BufferedInputStream in = new BufferedInputStream(c.getInputStream());
                    BufferedReader br = new BufferedReader(new InputStreamReader(in));

                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null)
                        sb.append(line);

                    br.close();
                    return sb.toString();

                } catch (Exception e) { return null; }
            }

            @Override
            protected void onPostExecute(String json) {
                progress.setVisibility(View.GONE);

                if (json == null) {
                    Toast.makeText(MandiPriceActivity.this,
                            "Failed to load metadata!", Toast.LENGTH_SHORT).show();
                    return;
                }

                try {
                    JSONArray records = new JSONObject(json).getJSONArray("records");

                    for (int i = 0; i < records.length(); i++) {
                        JSONObject rec = records.getJSONObject(i);

                        String state = rec.optString("state");
                        String district = rec.optString("district");
                        String market = rec.optString("market");
                        String crop = rec.optString("commodity");

                        allCrops.add(crop);

                        // Build State → District map
                        stateDistrictMap.putIfAbsent(state, new HashSet<>());
                        stateDistrictMap.get(state).add(district);

                        // Build District → Market map
                        districtMarketMap.putIfAbsent(district, new HashSet<>());
                        districtMarketMap.get(district).add(market);
                    }

                    loadStateSpinner();
                    loadCropSpinner();

                } catch (Exception e) {
                    Toast.makeText(MandiPriceActivity.this,
                            "Parsing failed!", Toast.LENGTH_SHORT).show();
                }
            }

        }.execute(url);
    }

    /** ✅ Load States */
    private void loadStateSpinner() {
        List<String> states = new ArrayList<>(stateDistrictMap.keySet());
        Collections.sort(states);

        spState.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, states));

        spState.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int i, long l) {
                loadDistrictSpinner(spState.getSelectedItem().toString());
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });
    }

    /** ✅ Load Districts */
    private void loadDistrictSpinner(String state) {
        List<String> districts = new ArrayList<>(stateDistrictMap.get(state));
        Collections.sort(districts);

        spDistrict.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, districts));

        spDistrict.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int i, long l) {
                loadMarketSpinner(spDistrict.getSelectedItem().toString());
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });
    }

    /** ✅ Load Markets */
    private void loadMarketSpinner(String district) {
        List<String> markets = new ArrayList<>(districtMarketMap.get(district));
        Collections.sort(markets);

        spMarket.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, markets));
    }

    /** ✅ Load Crops */
    private void loadCropSpinner() {
        List<String> crops = new ArrayList<>(allCrops);
        Collections.sort(crops);

        spCrop.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, crops));
    }

    /** ✅ Fetch Price Based on Selected Filters */
    private void fetchPrices() {

        String state = spState.getSelectedItem().toString();
        String district = spDistrict.getSelectedItem().toString();
        String market = spMarket.getSelectedItem().toString();
        String crop = spCrop.getSelectedItem().toString();

        String url =
                "https://api.data.gov.in/resource/" + RESOURCE +
                        "?api-key=" + API_KEY +
                        "&format=json&limit=50" +
                        "&filters[state]=" + state +
                        "&filters[district]=" + district +
                        "&filters[market]=" + market +
                        "&filters[commodity]=" + crop;

        new FetchPricesTask().execute(url);
    }

    /** ✅ PRICE FETCH TASK */
    private class FetchPricesTask extends AsyncTask<String, Void, String> {

        @Override protected void onPreExecute() {
            progress.setVisibility(View.VISIBLE);
            layoutResults.removeAllViews();
        }

        @Override
        protected String doInBackground(String... strings) {
            try {
                URL url = new URL(strings[0]);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                BufferedReader br = new BufferedReader(
                        new InputStreamReader(new BufferedInputStream(conn.getInputStream()))
                );

                StringBuilder sb = new StringBuilder();
                String line;

                while ((line = br.readLine()) != null)
                    sb.append(line);

                br.close();
                return sb.toString();

            } catch (Exception e) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(String json) {
            progress.setVisibility(View.GONE);

            if (json == null) {
                Toast.makeText(MandiPriceActivity.this,
                        "Failed to fetch prices!", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                JSONArray records = new JSONObject(json).getJSONArray("records");

                if (records.length() == 0) {
                    TextView tv = new TextView(MandiPriceActivity.this);
                    tv.setText("No data found for selection!");
                    tv.setTextSize(16f);
                    layoutResults.addView(tv);
                    return;
                }

                for (int i = 0; i < records.length(); i++) {

                    JSONObject r = records.getJSONObject(i);

                    String modal = r.optString("modal_price");
                    String min = r.optString("min_price");
                    String max = r.optString("max_price");
                    String date = r.optString("arrival_date");

                    LinearLayout card = new LinearLayout(MandiPriceActivity.this);
                    card.setOrientation(LinearLayout.VERTICAL);
                    card.setPadding(36, 26, 36, 26);
                    card.setBackgroundColor(0xFFEFEFEF);

                    TextView tv = new TextView(MandiPriceActivity.this);
                    tv.setText(
                            "Modal Price: ₹" + modal +
                                    "\nMin: ₹" + min + " | Max: ₹" + max +
                                    "\nDate: " + date
                    );
                    tv.setTextSize(16f);

                    card.addView(tv);

                    LinearLayout.LayoutParams params =
                            new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT);
                    params.setMargins(0, 0, 0, 20);
                    card.setLayoutParams(params);

                    layoutResults.addView(card);
                }

            } catch (Exception e) {
                Toast.makeText(MandiPriceActivity.this,
                        "Parsing error!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
