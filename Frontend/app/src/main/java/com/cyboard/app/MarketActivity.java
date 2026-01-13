package com.cyboard.app;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class MarketActivity extends AppCompatActivity {
    private static final String SERVER_URL =  "http://coms-3090-012.class.las.iastate.edu:8080";
    private static final String URL_MARKET = SERVER_URL + "/market";
    private RecyclerView marketRecyclerView;
    private MarketAdapter marketAdapter;
    private final List<MarketItem> items = new ArrayList<>();
    private ImageButton backButton;
    private ImageButton refreshButton;
    private ImageButton clearSearchButton;
    private EditText searchInput;
    private Button createListingButton;
    private Button searchGoButton;
    private RequestQueue requestQueue;
    private final List<MarketItem> allItems = new ArrayList<>();
    private final List<MarketItem> shownItems = new ArrayList<>();
    private String currentUsername;
    private Long currentUserId;
    private TextView filterAll;
    private TextView filterForSale;
    private TextView filterSold;
    private TextView filterMyListings;
    private String currentFilter = "all";

    private void setFilter(String filter) {
        currentFilter = filter;
        updateFilterUi();
        applyFilterAndSearch();
    }

    private void updateFilterUi() {
        setFilterMarket(filterAll, "all".equals(currentFilter));
        setFilterMarket(filterForSale, "forSale".equals(currentFilter));
        setFilterMarket(filterSold, "sold".equals(currentFilter));
        setFilterMarket(filterMyListings, "myListings".equals(currentFilter));
    }

    private void setFilterMarket(TextView filter, boolean selected) {
        if (filter == null) {
            return;
        }

        if (selected) {
            filter.setBackgroundResource(R.drawable.button_outline_style);
            filter.setTextColor(getResources().getColor(R.color.white));
        } else {
            filter.setBackgroundColor(getResources().getColor(R.color.card_bg));
            filter.setTextColor(getResources().getColor(R.color.text_primary));
        }
    }

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_market);
        Bundle extras = getIntent().getExtras();

        if (extras != null) {
            currentUsername = extras.getString("USERNAME");
            long uid = extras.getLong("USER_ID", -1L);
            if (uid > 0) {
                currentUserId = uid;
            }
        }

        requestQueue = Volley.newRequestQueue(this);

        marketRecyclerView = findViewById(R.id.recyclerViewMarket);
        backButton = findViewById(R.id.market_back_button);
        refreshButton = findViewById(R.id.market_refresh_button);
        clearSearchButton = findViewById(R.id.market_search_clear);
        searchInput = findViewById(R.id.market_search_input);
        searchGoButton = findViewById(R.id.market_search_submit);
        createListingButton = findViewById(R.id.btnCreateListing);
        filterAll = findViewById(R.id.filter_all);
        filterForSale = findViewById(R.id.filter_for_sale);
        filterSold = findViewById(R.id.filter_sold);
        filterMyListings = findViewById(R.id.filter_my_listings);

        marketRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        marketAdapter = new MarketAdapter(shownItems, new MarketAdapter.MarketItemListener() {
            @Override
            public void onMessageSeller(MarketItem item) {
                // TODO: hook to DM screen
                Toast.makeText(MarketActivity.this,
                        "Message seller for item " + item.getId(),
                        Toast.LENGTH_SHORT).show();
            }
            @Override
            public void onSaveItem(MarketItem item) {
                // TODO: hook to albums / saved items
                Toast.makeText(MarketActivity.this,
                        "Saved item " + item.getId(),
                        Toast.LENGTH_SHORT).show();
            }
        });
        marketRecyclerView.setAdapter(marketAdapter);

        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }

        if (refreshButton != null) {
            refreshButton.setOnClickListener(v -> loadMarketItems());
        }

        if (createListingButton != null) {
            createListingButton.setOnClickListener(v -> showCreateListingDialog());
        }

        if (searchInput != null && clearSearchButton != null) {
            clearSearchButton.setOnClickListener(v -> searchInput.setText(""));

            searchInput.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override
                public void afterTextChanged(Editable s) {
                    clearSearchButton.setVisibility(
                            s.length() > 0 ? View.VISIBLE : View.GONE);
                    applySearchFilter();
                }
            });
        }
        if (searchGoButton != null) {
            searchGoButton.setOnClickListener(v -> applySearchFilter());
        }
        loadMarketItems();

        if (filterAll != null) {
            filterAll.setOnClickListener(v -> setFilter("all"));
        }

        if (filterForSale != null) {
            filterForSale.setOnClickListener(v -> setFilter("forSale"));
        }

        if (filterSold != null) {
            filterSold.setOnClickListener(v -> setFilter("sold"));
        }

        if (filterMyListings != null) {
            filterMyListings.setOnClickListener(v -> setFilter("myListings"));
        }
        updateFilterUi();
        loadMarketItems();


    }
    private void loadMarketItems(){
        String url = SERVER_URL + "/market";
        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    allItems.clear();
                    shownItems.clear();
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject o = response.getJSONObject(i);

                            MarketItem item = new MarketItem();
                            item.setId(o.optLong("id", 0L));
                            item.setAddress(o.optString("address", ""));
                            item.setItemCondition(o.optString("itemCondition", ""));
                            item.setSold(o.optBoolean("sold", false));
                            item.setPrice(o.optDouble("price", 0.0));
                            String seller = o.optString("sellerUsername", null);
                            item.setSellerUsername(seller);

                            allItems.add(item);
                        }
                        applyFilterAndSearch();
                    } catch (Exception e) {
                        Toast.makeText(this,
                                "Error marketplace: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    String msg = "Failed to load marketplace";
                    if (error.networkResponse != null) {
                        msg += " [code=" + error.networkResponse.statusCode + "]";
                        try {
                            msg += " body=" + new String(error.networkResponse.data);
                        } catch (Exception ignored) {}
                    }
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                }
        );

        requestQueue.add(req);
    }

    private void applySearchFilter(){
       applyFilterAndSearch();
    }

    public void applyFilterAndSearch(){
        if (searchInput == null) {
            return;
        }

        String query = searchInput.getText().toString().trim().toLowerCase();
        shownItems.clear();

        for (MarketItem item : allItems) {
            if ("forSale".equals(currentFilter) && item.isSold()) {
                continue;
            }
            if ("sold".equals(currentFilter) && !item.isSold()) {
                continue;
            }
            if ("myListings".equals(currentFilter)) {
                if (currentUsername == null || currentUsername.trim().isEmpty()) {
                    continue;
                }
                String seller = item.getSellerUsername();
                if (seller == null ||
                        !seller.trim().equalsIgnoreCase(currentUsername.trim())) {
                    continue;
                }
            }

            if (!query.isEmpty()) {
                String searchBlob = (item.getAddress() + " "
                        + item.getItemCondition() + " "
                        + item.getPrice())
                        .toLowerCase();

                if (!searchBlob.contains(query)) {
                    continue;
                }
            }
            shownItems.add(item);
        }
        marketAdapter.notifyDataSetChanged();
    }

    private void showCreateListingDialog() {
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);

        final android.widget.EditText postIdInput = new android.widget.EditText(this);
        postIdInput.setHint("Post ID (required)");
        postIdInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(postIdInput);

        final android.widget.EditText addressInput = new android.widget.EditText(this);
        addressInput.setHint("Pickup address / location");
        layout.addView(addressInput);

        final android.widget.EditText conditionInput = new android.widget.EditText(this);
        conditionInput.setHint("Condition (e.g., new, used)");
        layout.addView(conditionInput);

        final android.widget.EditText priceInput = new android.widget.EditText(this);
        priceInput.setHint("Price");
        priceInput.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER |
                        android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        layout.addView(priceInput);

        new android.app.AlertDialog.Builder(this)
                .setTitle("Create Listing")
                .setView(layout)
                .setPositiveButton("Post", (dialog, which) -> {
                    String postIdStr = postIdInput.getText().toString().trim();
                    String address   = addressInput.getText().toString().trim();
                    String condition = conditionInput.getText().toString().trim();
                    String priceStr  = priceInput.getText().toString().trim();

                    if (postIdStr.isEmpty() || address.isEmpty() || priceStr.isEmpty()) {
                        Toast.makeText(this,
                                "Post ID, address, and price are required",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    long postId;
                    double price;
                    try {
                        postId = Long.parseLong(postIdStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid post ID", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        price = Double.parseDouble(priceStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid price", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    org.json.JSONObject body = new org.json.JSONObject();
                    try {
                        body.put("postId", postId);
                        body.put("address", address);
                        body.put("itemCondition",
                                condition.isEmpty() ? "unspecified" : condition);
                        body.put("sold", false);
                        body.put("price", price);
                    } catch (org.json.JSONException e) {
                        Toast.makeText(this, "Error creating request",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    com.android.volley.toolbox.JsonObjectRequest req =
                            new com.android.volley.toolbox.JsonObjectRequest(
                                    com.android.volley.Request.Method.POST,
                                    URL_MARKET,
                                    body,
                                    response -> {
                                        Toast.makeText(this,
                                                "Listing created!",
                                                Toast.LENGTH_SHORT).show();
                                        // Reload list so new listing appears
                                        loadMarketItems();
                                    },
                                    error -> {
                                        String msg = "Failed to create listing";
                                        if (error.networkResponse != null) {
                                            msg += " [code=" + error.networkResponse.statusCode + "]";
                                            try {
                                                msg += " body=" +
                                                        new String(error.networkResponse.data);
                                            } catch (Exception ignored) {}
                                        }
                                        Toast.makeText(this, msg,
                                                Toast.LENGTH_LONG).show();
                                    }
                            );

                    requestQueue.add(req);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
