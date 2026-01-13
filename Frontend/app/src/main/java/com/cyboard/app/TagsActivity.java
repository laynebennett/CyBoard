package com.cyboard.app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Activity for managing tags functionality.
 * Handles creating tags, filtering posts by tags,
 * and managing tag preferences for users.
 * 
 * @author Aaryamann Dev Sharma
 * @version 1.0
 * @since Demo 3
 */
public class TagsActivity extends AppCompatActivity {
    
    private static final String SERVER_URL = "http://coms-3090-012.class.las.iastate.edu:8080";
    private static final String URL_TAGS = SERVER_URL + "/api/tags";
    
    private RecyclerView tagsRecyclerView;
    private TagsAdapter tagsAdapter;
    private List<Tag> tagsList;
    
    private EditText tagNameEditText;
    private Button createTagButton;
    private Button filterButton;
    private Button backButton;
    private TextView selectedTagsTextView;
    
    private Long currentUserId;
    private List<Tag> selectedTags;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tags);
        
        // Initialize views
        tagsRecyclerView = findViewById(R.id.tags_recycler_view);
        tagNameEditText = findViewById(R.id.tag_name_edit_text);
        createTagButton = findViewById(R.id.create_tag_button);
        filterButton = findViewById(R.id.filter_button);
        backButton = findViewById(R.id.back_button);
        selectedTagsTextView = findViewById(R.id.selected_tags_text);
        
        // Get user ID from intent
        currentUserId = getIntent().getLongExtra("USER_ID", -1L);
        
        // Initialize data
        tagsList = new ArrayList<>();
        selectedTags = new ArrayList<>();
        
        // Setup RecyclerView
        setupRecyclerView();
        
        // Setup button listeners
        setupButtonListeners();
        
        // Update button text based on mode
        boolean selectMode = getIntent().getBooleanExtra("SELECT_MODE", false);
        if (selectMode) {
            filterButton.setText("Select Tags for Post");
        }
        
        // Load initial data
        loadAllTags();
    }
    
    private void setupRecyclerView() {
        tagsAdapter = new TagsAdapter(tagsList, new TagsAdapter.OnTagClickListener() {
            @Override
            public void onTagClick(Tag tag) {
                toggleTagSelection(tag);
            }
        });
        tagsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        tagsRecyclerView.setHasFixedSize(true);
        tagsRecyclerView.setAdapter(tagsAdapter);
    }
    
    private void setupButtonListeners() {
        createTagButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createTag();
            }
        });
        
        filterButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                filterPostsByTags();
            }
        });
        
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
    
    /**
     * GET: Load all tags from the server
     */
    private void loadAllTags() {
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                URL_TAGS,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("TagsActivity", "Tags loaded: " + response.length());
                        tagsList.clear();
                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject tagJson = response.getJSONObject(i);
                                Tag tag = new Tag(
                                        tagJson.getLong("id"),
                                        tagJson.optString("name", ""),
                                        tagJson.optString("description", ""),
                                        tagJson.optInt("usageCount", 0)
                                );
                                tagsList.add(tag);
                            }
                            tagsAdapter.notifyDataSetChanged();
                        } catch (JSONException e) {
                            Log.e("TagsActivity", "Error parsing tags: " + e.getMessage());
                            Toast.makeText(TagsActivity.this, "Error parsing tags", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("TagsActivity", "Failed to load tags: " + error.toString());
                        Toast.makeText(TagsActivity.this, "Failed to load tags", Toast.LENGTH_SHORT).show();
                    }
                }
        );
        
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }
    
    /**
     * POST: Create a new tag
     */
    private void createTag() {
        String tagName = tagNameEditText.getText().toString().trim();
        if (tagName.isEmpty()) {
            Toast.makeText(this, "Please enter a tag name", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Disable button to prevent double submission
        createTagButton.setEnabled(false);
        
        JSONObject tagData = new JSONObject();
        try {
            tagData.put("name", tagName);
            tagData.put("description", "User created tag");
        } catch (JSONException e) {
            Log.e("TagsActivity", "Error creating tag data: " + e.getMessage());
            Toast.makeText(this, "Error creating tag data", Toast.LENGTH_SHORT).show();
            return;
        }
        
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                URL_TAGS,
                tagData,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("TagsActivity", "Tag created: " + response.toString());
                        Toast.makeText(TagsActivity.this, "Tag created successfully!", Toast.LENGTH_SHORT).show();
                        tagNameEditText.setText("");
                        createTagButton.setEnabled(true);
                        loadAllTags(); // Reload to show new tag
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        createTagButton.setEnabled(true);
                        String errorMsg = "Error creating tag";
                        if (error.networkResponse != null) {
                            int statusCode = error.networkResponse.statusCode;
                            if (statusCode == 409) {
                                errorMsg = "Tag already exists";
                            } else if (statusCode == 400) {
                                errorMsg = "Invalid tag name";
                            }
                        }
                        Log.e("TagsActivity", "Error creating tag: " + error.toString());
                        Toast.makeText(TagsActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");
                return headers;
            }
        };
        
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }
    
    /**
     * PUT: Update tag preference (if needed in future)
     */
    private void updateTagPreference(Long tagId, boolean isPreferred) {
        // TODO: Implement if backend supports tag preferences
    }
    
    /**
     * DELETE: Delete a tag
     */
    private void deleteTag(Long tagId) {
        StringRequest request = new StringRequest(
                Request.Method.DELETE,
                URL_TAGS + "/" + tagId,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("TagsActivity", "Tag deleted: " + response);
                        Toast.makeText(TagsActivity.this, "Tag deleted", Toast.LENGTH_SHORT).show();
                        loadAllTags();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("TagsActivity", "Failed to delete tag: " + error.toString());
                        String errorMsg = "Failed to delete tag";
                        if (error.networkResponse != null && error.networkResponse.statusCode == 404) {
                            errorMsg = "Tag not found";
                        }
                        Toast.makeText(TagsActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                    }
                }
        );
        
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }
    
    private void toggleTagSelection(Tag tag) {
        if (selectedTags.contains(tag)) {
            selectedTags.remove(tag);
            tag.setSelected(false);
        } else {
            selectedTags.add(tag);
            tag.setSelected(true);
        }
        tagsAdapter.notifyDataSetChanged();
        updateSelectedTagsDisplay();
    }
    
    private void updateSelectedTagsDisplay() {
        if (selectedTags.isEmpty()) {
            selectedTagsTextView.setText("No tags selected");
        } else {
            StringBuilder sb = new StringBuilder("Selected: ");
            for (Tag tag : selectedTags) {
                sb.append(tag.getName()).append(", ");
            }
            sb.setLength(sb.length() - 2); // Remove last comma
            selectedTagsTextView.setText(sb.toString());
        }
    }
    
    /**
     * GET: Filter posts by selected tags
     */
    private void filterPostsByTags() {
        if (selectedTags.isEmpty()) {
            Toast.makeText(this, "Please select at least one tag", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Check if we're in selection mode (for adding tags to a post)
        boolean selectMode = getIntent().getBooleanExtra("SELECT_MODE", false);
        if (selectMode) {
            // Return selected tags to HomeFeedActivity
            long[] tagIds = new long[selectedTags.size()];
            for (int i = 0; i < selectedTags.size(); i++) {
                tagIds[i] = selectedTags.get(i).getId();
            }
            Intent resultIntent = new Intent();
            resultIntent.putExtra("SELECTED_TAG_IDS", tagIds);
            setResult(RESULT_OK, resultIntent);
            finish();
            return;
        }
        
        // Check if we're in filter mode (for filtering posts by tags)
        boolean filterMode = getIntent().getBooleanExtra("FILTER_MODE", false);
        if (filterMode) {
            // Navigate back to HomeFeedActivity with selected tags for filtering
            Intent intent = new Intent(TagsActivity.this, HomeFeedActivity.class);
            intent.putExtra("FILTER_TAGS", true);
            // Pass selected tag IDs
            long[] tagIds = new long[selectedTags.size()];
            for (int i = 0; i < selectedTags.size(); i++) {
                tagIds[i] = selectedTags.get(i).getId();
            }
            intent.putExtra("TAG_IDS", tagIds);
            startActivity(intent);
            finish();
            return;
        }
        
        // Default behavior: Navigate back to HomeFeedActivity with selected tags for filtering
        Intent intent = new Intent(TagsActivity.this, HomeFeedActivity.class);
        intent.putExtra("FILTER_TAGS", true);
        // Pass selected tag IDs
        long[] tagIds = new long[selectedTags.size()];
        for (int i = 0; i < selectedTags.size(); i++) {
            tagIds[i] = selectedTags.get(i).getId();
        }
        intent.putExtra("TAG_IDS", tagIds);
        startActivity(intent);
    }
}
