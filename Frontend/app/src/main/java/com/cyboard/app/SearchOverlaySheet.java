package com.cyboard.app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SearchOverlaySheet extends BottomSheetDialogFragment implements
        SearchHistoryAdapter.Callbacks,
        SearchResultAdapter.Callbacks {

    public static final String TAG = "SearchOverlaySheet";

    private static final String SERVER_URL = "http://coms-3090-012.class.las.iastate.edu:8080";
    private static final String URL_SEARCH = SERVER_URL + "/search";
    private static final String URL_SEARCH_HISTORY = SERVER_URL + "/searchhistory";
    private static final String PREF_SEARCH = "search_history_prefs";
    private static final String KEY_SEARCH_HISTORY = "recent_searches";
    private static final int MAX_HISTORY = 10;

    private NestedScrollView rootScrollView;
    private EditText searchInput;
    private ImageButton clearButton;
    private ImageButton closeButton;
    private Button submitButton;
    private Button clearHistoryButton;
    private RecyclerView historyRecycler;
    private RecyclerView resultsRecycler;
    private TextView historyEmptyState;
    private TextView resultsEmptyState;
    private ProgressBar progressBar;

    private SearchHistoryAdapter historyAdapter;
    private SearchResultAdapter resultsAdapter;

    private final List<String> recentSearches = new ArrayList<>();
    private final List<SearchResultItem> resultItems = new ArrayList<>();

    private SharedPreferences searchPrefs;
    private Long currentUserId;
    private String currentUsername;

    public static SearchOverlaySheet newInstance() {
        return new SearchOverlaySheet();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        searchPrefs = context.getSharedPreferences(PREF_SEARCH, Context.MODE_PRIVATE);
        SharedPreferences authPrefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE);
        long storedUserId = authPrefs.getLong("userId", -1);
        currentUserId = storedUserId > 0 ? storedUserId : null;
        currentUsername = authPrefs.getString("username", null);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.layout_search_overlay, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews(view);
        setupHistoryRecycler();
        setupResultsRecycler();
        setupListeners();
        loadHistoryFromPrefs();
        fetchHistoryFromServer();
    }

    private void bindViews(@NonNull View root) {
        rootScrollView = (NestedScrollView) root;
        searchInput = root.findViewById(R.id.search_overlay_input);
        clearButton = root.findViewById(R.id.search_overlay_clear);
        closeButton = root.findViewById(R.id.search_overlay_close);
        submitButton = root.findViewById(R.id.search_overlay_submit);
        clearHistoryButton = root.findViewById(R.id.search_overlay_clear_history);
        historyRecycler = root.findViewById(R.id.search_overlay_history);
        resultsRecycler = root.findViewById(R.id.search_overlay_results);
        historyEmptyState = root.findViewById(R.id.search_overlay_history_empty);
        resultsEmptyState = root.findViewById(R.id.search_overlay_results_empty);
        progressBar = root.findViewById(R.id.search_overlay_progress);
    }

    private void setupHistoryRecycler() {
        historyAdapter = new SearchHistoryAdapter(this);
        LinearLayoutManager layoutManager = new LinearLayoutManager(
                getContext(), LinearLayoutManager.HORIZONTAL, false);
        historyRecycler.setLayoutManager(layoutManager);
        historyRecycler.setAdapter(historyAdapter);
    }

    private void setupResultsRecycler() {
        resultsAdapter = new SearchResultAdapter(this);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        resultsRecycler.setLayoutManager(layoutManager);
        resultsRecycler.addItemDecoration(new DividerItemDecoration(getContext(), DividerItemDecoration.VERTICAL));
        resultsRecycler.setAdapter(resultsAdapter);
    }

    private void setupListeners() {
        submitButton.setOnClickListener(v -> triggerSearch());
        clearButton.setOnClickListener(v -> {
            searchInput.setText("");
            clearButton.setVisibility(View.GONE);
            collapseResults();
        });
        clearHistoryButton.setOnClickListener(v -> confirmAndClearHistory());
        closeButton.setOnClickListener(v -> dismissAllowingStateLoss());

        searchInput.setOnEditorActionListener((textView, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH
                    || actionId == EditorInfo.IME_ACTION_DONE
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN)) {
                triggerSearch();
                return true;
            }
            return false;
        });

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                boolean hasText = s != null && s.length() > 0;
                clearButton.setVisibility(hasText ? View.VISIBLE : View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
    }

    private void triggerSearch() {
        String query = searchInput.getText() != null ? searchInput.getText().toString().trim() : "";
        if (TextUtils.isEmpty(query)) {
            Toast.makeText(getContext(), "Type something to search", Toast.LENGTH_SHORT).show();
            return;
        }
        hideKeyboard();
        executeSearch(query);
        addQueryToHistory(query);
    }

    private void executeSearch(String query) {
        if (TextUtils.isEmpty(query)) {
            Toast.makeText(getContext(), "Please enter a search query", Toast.LENGTH_SHORT).show();
            return;
        }
        
        String trimmedQuery = query.trim();
        if (trimmedQuery.isEmpty()) {
            Toast.makeText(getContext(), "Please enter a search query", Toast.LENGTH_SHORT).show();
            return;
        }
        
        showProgress(true);
        
        // Backend expects GET with query parameter ?q=searchterm
        String encodedQuery;
        try {
            encodedQuery = java.net.URLEncoder.encode(trimmedQuery, "UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            encodedQuery = trimmedQuery.replace(" ", "%20");
        }
        String searchUrl = URL_SEARCH + "?q=" + encodedQuery;
        Log.d(TAG, "Executing search - Method: GET, URL: " + searchUrl);
        
        StringRequest searchRequest = new StringRequest(
                Request.Method.GET,
                searchUrl,
                response -> {
                    showProgress(false);
                    Log.d(TAG, "Search response received: " + (response != null ? response.substring(0, Math.min(200, response.length())) : "null"));
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        Log.d(TAG, "Search response parsed successfully");
                        parseSearchResponse(jsonResponse);
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing search response: " + e.getMessage());
                        Toast.makeText(getContext(), "Error parsing search results", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    showProgress(false);
                    String detail = getVolleyErrorDetail(error);
                    int statusCode = error != null && error.networkResponse != null ? error.networkResponse.statusCode : -1;
                    Log.e(TAG, "Search request failed - Status Code: " + statusCode);
                    Log.e(TAG, "Search error detail: " + detail);
                    if (error.networkResponse != null) {
                        Log.e(TAG, "Network response code: " + error.networkResponse.statusCode);
                        if (error.networkResponse.data != null) {
                            String errorBody = new String(error.networkResponse.data, StandardCharsets.UTF_8);
                            Log.e(TAG, "Error response body: " + errorBody);
                        }
                    }
                    Toast.makeText(getContext(), "Search failed: " + detail, Toast.LENGTH_LONG).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Accept", "application/json");
                return headers;
            }
        };
        searchRequest.setShouldCache(false);
        searchRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        VolleySingleton.getInstance(requireContext().getApplicationContext()).addToRequestQueue(searchRequest);
    }

    private void parseSearchResponse(JSONObject response) {
        resultItems.clear();
        if (response == null) {
            Log.w(TAG, "Search response is null");
            updateResultsEmptyState();
            return;
        }
        
        // Log all keys in response for debugging
        try {
            JSONArray keys = response.names();
            if (keys != null) {
                Log.d(TAG, "Response keys: " + keys.toString());
            }
        } catch (Exception e) {
            Log.w(TAG, "Could not get response keys: " + e.getMessage());
        }
        
        // Try "users" first, then "cyusers" as fallback (based on backend field name)
        JSONArray usersArray = response.optJSONArray("users");
        if (usersArray == null) {
            usersArray = response.optJSONArray("cyusers");
        }
        
        if (usersArray != null) {
            Log.d(TAG, "Found " + usersArray.length() + " users");
            for (int i = 0; i < usersArray.length(); i++) {
                try {
                    JSONObject userObj = usersArray.optJSONObject(i);
                    if (userObj == null) {
                        Log.w(TAG, "User object at index " + i + " is null");
                        continue;
                    }
                    
                    // Try to get ID if available, but search results may not have IDs
                    // (Search results themselves aren't persisted, only search history is stored)
                    long id = userObj.optLong("id", -1);
                    String username = userObj.optString("username", "");
                    if (TextUtils.isEmpty(username)) {
                        Log.w(TAG, "User at index " + i + " has no username");
                        continue;
                    }
                    
                    String fullName = userObj.optString("name", "");
                    String subtitle = TextUtils.isEmpty(fullName) ? ("@" + username) : fullName + " • @" + username;
                    resultItems.add(new SearchResultItem(id, username, subtitle, SearchResultItem.ResultType.USER));
                    Log.d(TAG, "Added user: " + username + (id > 0 ? " (ID: " + id + ")" : " (no ID)"));
                } catch (Exception e) {
                    Log.e(TAG, "Error parsing user at index " + i + ": " + e.getMessage());
                }
            }
        } else {
            Log.w(TAG, "No users array found in response");
        }

        JSONArray tagsArray = response.optJSONArray("tags");
        if (tagsArray != null) {
            Log.d(TAG, "Found " + tagsArray.length() + " tags");
            for (int i = 0; i < tagsArray.length(); i++) {
                try {
                    JSONObject tagObj = tagsArray.optJSONObject(i);
                    if (tagObj == null) continue;
                    // Try to get ID if available, but search results may not have IDs
                    long id = tagObj.optLong("id", -1);
                    String tagName = tagObj.optString("name", "");
                    if (TextUtils.isEmpty(tagName)) continue;
                    String subtitle = "Tap to explore posts with #" + tagName;
                    resultItems.add(new SearchResultItem(id, "#" + tagName, subtitle, SearchResultItem.ResultType.TAG));
                } catch (Exception e) {
                    Log.e(TAG, "Error parsing tag at index " + i + ": " + e.getMessage());
                }
            }
        }
        
        Log.d(TAG, "Total results: " + resultItems.size());
        resultsAdapter.submitList(new ArrayList<>(resultItems));
        updateResultsEmptyState();
        scrollToResults();
    }

    private void addQueryToHistory(String query) {
        if (TextUtils.isEmpty(query)) {
            return;
        }
        recentSearches.remove(query);
        recentSearches.add(0, query);
        if (recentSearches.size() > MAX_HISTORY) {
            recentSearches.subList(MAX_HISTORY, recentSearches.size()).clear();
        }
        persistHistoryToPrefs();
        refreshHistoryUi();
        syncHistoryUpstream(query);
    }

    private void syncHistoryUpstream(String query) {
        if (currentUsername == null || currentUsername.isEmpty()) {
            return;
        }
        JSONObject payload = new JSONObject();
        try {
            payload.put("query", query);
        } catch (JSONException e) {
            return;
        }

        String url;
        try {
            url = URL_SEARCH_HISTORY + "/username/" + java.net.URLEncoder.encode(currentUsername, "UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            Log.e(TAG, "Error encoding username: " + e.getMessage());
            return;
        }
        JsonObjectRequest postRequest = new JsonObjectRequest(
                Request.Method.POST,
                url,
                payload,
                response -> fetchHistoryFromServer(),
                error -> { }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json; charset=utf-8");
                headers.put("Accept", "application/json");
                return headers;
            }
        };
        postRequest.setRetryPolicy(new DefaultRetryPolicy(
                5000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        VolleySingleton.getInstance(requireContext().getApplicationContext()).addToRequestQueue(postRequest);
    }

    private void fetchHistoryFromServer() {
        if (currentUsername == null || currentUsername.isEmpty()) {
            refreshHistoryUi();
            return;
        }
        try {
            String url = URL_SEARCH_HISTORY + "/username/" + java.net.URLEncoder.encode(currentUsername, "UTF-8");
            JsonArrayRequest request = new JsonArrayRequest(
                    Request.Method.GET,
                    url,
                    null,
                    response -> {
                        recentSearches.clear();
                        if (response != null) {
                            for (int i = 0; i < response.length(); i++) {
                                org.json.JSONObject historyObj = response.optJSONObject(i);
                                if (historyObj != null) {
                                    String query = historyObj.optString("query", "");
                                    if (!TextUtils.isEmpty(query)) {
                                        recentSearches.add(query);
                                    }
                                } else {
                                    String term = response.optString(i, "");
                                    if (!TextUtils.isEmpty(term)) {
                                        recentSearches.add(term);
                                    }
                                }
                            }
                        }
                        persistHistoryToPrefs();
                        refreshHistoryUi();
                    },
                    error -> refreshHistoryUi()
            );
            VolleySingleton.getInstance(requireContext().getApplicationContext()).addToRequestQueue(request);
        } catch (java.io.UnsupportedEncodingException e) {
            refreshHistoryUi();
        }
    }

    private void confirmAndClearHistory() {
        if (recentSearches.isEmpty()) {
            Toast.makeText(getContext(), "No history to clear", Toast.LENGTH_SHORT).show();
            return;
        }
        recentSearches.clear();
        persistHistoryToPrefs();
        refreshHistoryUi();
        requestClearHistoryRemote();
        Toast.makeText(getContext(), "Search history cleared", Toast.LENGTH_SHORT).show();
    }

    private void requestClearHistoryRemote() {
        if (currentUsername == null || currentUsername.isEmpty()) {
            return;
        }
        try {
            String url = URL_SEARCH_HISTORY + "/username/" + java.net.URLEncoder.encode(currentUsername, "UTF-8");
            StringRequest deleteRequest = new StringRequest(
                    Request.Method.DELETE,
                    url,
                    response -> { },
                    error -> { }
            );
            VolleySingleton.getInstance(requireContext().getApplicationContext()).addToRequestQueue(deleteRequest);
        } catch (Exception e) {
            Log.e(TAG, "Error clearing history: " + e.getMessage());
        }
    }

    private void deleteHistoryEntry(String query) {
        if (TextUtils.isEmpty(query)) {
            return;
        }
        if (recentSearches.remove(query)) {
            persistHistoryToPrefs();
            refreshHistoryUi();
            requestDeleteEntryRemote(query);
        }
    }

    private void requestDeleteEntryRemote(String query) {
        if (currentUserId == null) {
            return;
        }
        String url = String.format(Locale.US, "%s/%d?query=%s",
                URL_SEARCH_HISTORY,
                currentUserId,
                Uri.encode(query));
        StringRequest deleteRequest = new StringRequest(
                Request.Method.DELETE,
                url,
                response -> { },
                error -> { }
        );
        VolleySingleton.getInstance(requireContext().getApplicationContext()).addToRequestQueue(deleteRequest);
    }

    private void loadHistoryFromPrefs() {
        recentSearches.clear();
        String stored = searchPrefs.getString(KEY_SEARCH_HISTORY, "");
        if (!TextUtils.isEmpty(stored)) {
            try {
                JSONArray array = new JSONArray(stored);
                for (int i = 0; i < array.length(); i++) {
                    String term = array.optString(i, "");
                    if (!TextUtils.isEmpty(term)) {
                        recentSearches.add(term);
                    }
                }
            } catch (JSONException ignored) { }
        }
        refreshHistoryUi();
    }

    private void persistHistoryToPrefs() {
        JSONArray array = new JSONArray();
        for (String term : recentSearches) {
            array.put(term);
        }
        searchPrefs.edit().putString(KEY_SEARCH_HISTORY, array.toString()).apply();
    }

    private void refreshHistoryUi() {
        historyAdapter.submitList(new ArrayList<>(recentSearches));
        boolean hasHistory = !recentSearches.isEmpty();
        historyRecycler.setVisibility(hasHistory ? View.VISIBLE : View.GONE);
        historyEmptyState.setVisibility(hasHistory ? View.GONE : View.VISIBLE);
        clearHistoryButton.setVisibility(hasHistory ? View.VISIBLE : View.GONE);
    }

    private void collapseResults() {
        resultItems.clear();
        resultsAdapter.submitList(new ArrayList<>(resultItems));
        updateResultsEmptyState();
    }

    private void updateResultsEmptyState() {
        boolean hasResults = !resultItems.isEmpty();
        resultsEmptyState.setVisibility(hasResults ? View.GONE : View.VISIBLE);
    }

    private void scrollToResults() {
        if (rootScrollView != null) {
            rootScrollView.post(() -> rootScrollView.fullScroll(View.FOCUS_DOWN));
        }
    }

    private void showProgress(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void hideKeyboard() {
        FragmentActivity activity = getActivity();
        if (activity == null) {
            return;
        }
        View view = activity.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }

    private String getVolleyErrorDetail(VolleyError error) {
        if (error == null) return "unknown";
        if (error.networkResponse != null && error.networkResponse.data != null) {
            try {
                return new String(error.networkResponse.data, StandardCharsets.UTF_8);
            } catch (Exception ignored) { }
            return "HTTP " + error.networkResponse.statusCode;
        }
        return error.getMessage() != null ? error.getMessage() : "unknown";
    }

    @Override
    public void onHistorySelected(String query) {
        if (TextUtils.isEmpty(query)) {
            return;
        }
        searchInput.setText(query);
        searchInput.setSelection(query.length());
        addQueryToHistory(query);
        executeSearch(query);
    }

    @Override
    public void onDeleteHistory(String query) {
        deleteHistoryEntry(query);
    }

    @Override
    public void onResultSelected(SearchResultItem item) {
        if (item == null) {
            return;
        }
        switch (item.getType()) {
            case USER:
                navigateToUser(item);
                break;
            case TAG:
                navigateToTag(item);
                break;
            default:
                Toast.makeText(getContext(), "Coming soon", Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateToUser(SearchResultItem item) {
        Context context = getContext();
        if (context == null) {
            return;
        }
        String username = item.getTitle();
        if (username == null || username.isEmpty()) {
            Toast.makeText(context, "Invalid user", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(context, UserPage.class);
        intent.putExtra("USERNAME", username);
        // Search results don't have IDs - navigation uses username only
        startActivity(intent);
        dismissAllowingStateLoss();
    }

    private void navigateToTag(SearchResultItem item) {
        Context context = getContext();
        if (context == null) {
            return;
        }
        String tagName = item.getTitle();
        if (tagName != null && tagName.startsWith("#")) {
            tagName = tagName.substring(1);
        }
        if (tagName == null || tagName.isEmpty()) {
            Toast.makeText(context, "Invalid tag", Toast.LENGTH_SHORT).show();
            return;
        }
        // Navigate to HomeFeed with tag filter
        // If tag has ID, use it; otherwise navigate to TagsActivity to find it
        Intent intent;
        if (item.getId() > 0) {
            intent = new Intent(context, HomeFeedActivity.class);
            intent.putExtra("FILTER_TAGS", true);
            long[] tagIds = new long[]{item.getId()};
            intent.putExtra("TAG_IDS", tagIds);
        } else {
            // If no ID, navigate to TagsActivity where user can select the tag
            intent = new Intent(context, TagsActivity.class);
        }
        startActivity(intent);
        dismissAllowingStateLoss();
    }
}

