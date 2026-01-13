package com.cyboard.app;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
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
 * Activity for managing post likes functionality.
 * Handles displaying like count, showing users who liked posts,
 * and allowing users to like/unlike posts.
 * 
 * @author Aaryamann Dev Sharma
 * @version 1.0
 * @since Demo 3
 */
public class LikesActivity extends AppCompatActivity {
    
    private static final String SERVER_URL = "http://coms-3090-012.class.las.iastate.edu:8080";
    private static final String URL_LIKE = SERVER_URL + "/like";
    
    private RecyclerView likesRecyclerView;
    private LikesAdapter likesAdapter;
    private List<Like> likesList;
    
    private TextView likeCountTextView;
    private Button likeButton;
    private Long currentPostId;
    private String currentUsername;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_likes);
        
        // Initialize views
        likesRecyclerView = findViewById(R.id.likes_recycler_view);
        likeCountTextView = findViewById(R.id.like_count_text);
        likeButton = findViewById(R.id.like_button);
        
        // Get post ID and username from intent
        currentPostId = getIntent().getLongExtra("POST_ID", -1L);
        currentUsername = getIntent().getStringExtra("USERNAME");
        if (currentUsername == null || currentUsername.isEmpty()) {
            currentUsername = "Demo User";
        }
        
        // Initialize data
        likesList = new ArrayList<>();
        
        // Setup RecyclerView
        setupRecyclerView();
        
        // Setup button listeners
        setupButtonListeners();
        
        // Load initial data
        loadLikesList();
    }
    
    private void setupRecyclerView() {
        likesAdapter = new LikesAdapter(likesList);
        likesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        likesRecyclerView.setHasFixedSize(true);
        likesRecyclerView.setAdapter(likesAdapter);
    }
    
    private void setupButtonListeners() {
        likeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleLike();
            }
        });
    }
    
    /**
     * GET: Display all users who liked the post
     */
    private void loadLikesList() {
        String url = URL_LIKE + "/post/" + currentPostId;
        
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("LikesActivity", "Likes loaded: " + response.length());
                        likesList.clear();
                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject likeJson = response.getJSONObject(i);
                                Like like = new Like(
                                        likeJson.getLong("id"),
                                        likeJson.optLong("userId", -1L),
                                        likeJson.optString("username", "Unknown"),
                                        likeJson.getLong("postId")
                                );
                                likesList.add(like);
                            }
                            likesAdapter.notifyDataSetChanged();
                            likeCountTextView.setText("Likes: " + likesList.size());
                        } catch (JSONException e) {
                            Log.e("LikesActivity", "Error parsing likes: " + e.getMessage());
                            Toast.makeText(LikesActivity.this, "Error parsing likes", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("LikesActivity", "Failed to load likes: " + error.toString());
                        likeCountTextView.setText("Likes: 0");
                        Toast.makeText(LikesActivity.this, "Error loading likes", Toast.LENGTH_SHORT).show();
                    }
                }
        );
        
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }
    
    /**
     * POST: User likes/unlikes post (toggles like)
     */
    private void toggleLike() {
        JSONObject likeData = new JSONObject();
        try {
            likeData.put("postId", currentPostId);
            likeData.put("username", currentUsername);
        } catch (JSONException e) {
            Log.e("LikesActivity", "Error creating like data: " + e.getMessage());
            Toast.makeText(this, "Error creating like data", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Backend POST /like returns String (JSON string with message)
        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_LIKE,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("LikesActivity", "Like toggled: " + response);
                        try {
                            JSONObject jsonResponse = new JSONObject(response);
                            String message = jsonResponse.optString("message", "");
                            if (message.contains("success")) {
                                Toast.makeText(LikesActivity.this, "Post liked!", Toast.LENGTH_SHORT).show();
                            } else if (message.contains("deleting like")) {
                                Toast.makeText(LikesActivity.this, "Post unliked!", Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            Log.e("LikesActivity", "Error parsing response: " + e.getMessage());
                        }
                        loadLikesList(); // Refresh the list
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("LikesActivity", "Failed to toggle like: " + error.toString());
                        Toast.makeText(LikesActivity.this, "Failed to like post", Toast.LENGTH_SHORT).show();
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }

            @Override
            public byte[] getBody() throws AuthFailureError {
                return likeData.toString().getBytes();
            }
        };
        
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }
    
    /**
     * DELETE: Remove like (handled automatically by POST toggle)
     */
    private void deleteLike(Long likeId) {
        StringRequest request = new StringRequest(
                Request.Method.DELETE,
                URL_LIKE + "/" + likeId,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("LikesActivity", "Like deleted: " + response);
                        Toast.makeText(LikesActivity.this, "Like removed", Toast.LENGTH_SHORT).show();
                        loadLikesList();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("LikesActivity", "Failed to delete like: " + error.toString());
                        Toast.makeText(LikesActivity.this, "Failed to remove like", Toast.LENGTH_SHORT).show();
                    }
                }
        );
        
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }
}
