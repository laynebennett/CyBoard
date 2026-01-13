package com.cyboard.app;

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
 * Activity for managing comments on posts.
 * Handles displaying comments, creating new comments,
 * editing and deleting comments.
 * 
 * @author Aaryamann Dev Sharma
 * @version 1.0
 * @since Demo 3
 */
public class CommentsActivity extends AppCompatActivity {
    
    private static final String SERVER_URL = "http://coms-3090-012.class.las.iastate.edu:8080";
    private static final String URL_COMMENTS = SERVER_URL + "/comments";
    
    private RecyclerView commentsRecyclerView;
    private CommentsAdapter commentsAdapter;
    private List<Comment> commentsList;
    
    private EditText commentEditText;
    private Button postCommentButton;
    private Button backButton;
    private TextView postTitleTextView;
    
    private Long currentPostId;
    private String currentUsername;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comments);
        
        // Initialize views
        commentsRecyclerView = findViewById(R.id.comments_recycler_view);
        commentEditText = findViewById(R.id.comment_edit_text);
        postCommentButton = findViewById(R.id.post_comment_button);
        backButton = findViewById(R.id.back_button);
        postTitleTextView = findViewById(R.id.post_title_text);
        
        // Get post ID and username from intent
        currentPostId = getIntent().getLongExtra("POST_ID", -1L);
        currentUsername = getIntent().getStringExtra("USERNAME");
        if (currentUsername == null || currentUsername.isEmpty()) {
            currentUsername = "Demo User";
        }
        
        // Initialize data
        commentsList = new ArrayList<>();
        
        // Back button
        backButton.setOnClickListener(v -> finish());
        
        // Setup RecyclerView
        setupRecyclerView();
        
        // Setup button listeners
        setupButtonListeners();
        
        // Load initial data
        loadComments();
    }
    
    private void setupRecyclerView() {
        commentsAdapter = new CommentsAdapter(commentsList, this);
        commentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        commentsRecyclerView.setHasFixedSize(true);
        commentsRecyclerView.setAdapter(commentsAdapter);
    }
    
    private void setupButtonListeners() {
        postCommentButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createComment();
            }
        });
    }
    
    /**
     * GET: Load all comments for the current post
     */
    private void loadComments() {
        String url = URL_COMMENTS + "/post/" + currentPostId;
        
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("CommentsActivity", "Comments loaded: " + response.length());
                        commentsList.clear();
                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject commentJson = response.getJSONObject(i);
                                Comment comment = new Comment(
                                        commentJson.getLong("id"),
                                        commentJson.optString("content", ""),
                                        commentJson.optString("author", "Unknown"),
                                        commentJson.getLong("postId")
                                );
                                // Set timestamp if available
                                String timestamp = null;
                                if (commentJson.has("created_time")) {
                                    timestamp = commentJson.optString("created_time", "");
                                }
                                comment.setTimestamp(timestamp);
                                commentsList.add(comment);
                            }
                            commentsAdapter.notifyDataSetChanged();
                        } catch (JSONException e) {
                            Log.e("CommentsActivity", "Error parsing comments: " + e.getMessage());
                            Toast.makeText(CommentsActivity.this, "Error parsing comments", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("CommentsActivity", "Failed to load comments: " + error.toString());
                        Toast.makeText(CommentsActivity.this, "Failed to load comments", Toast.LENGTH_SHORT).show();
                    }
                }
        );
        
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }
    
    /**
     * POST: Create a new comment
     */
    private void createComment() {
        String content = commentEditText.getText().toString().trim();
        if (content.isEmpty()) {
            Toast.makeText(this, "Please enter a comment", Toast.LENGTH_SHORT).show();
            return;
        }
        
        JSONObject commentData = new JSONObject();
        try {
            commentData.put("content", content);
            commentData.put("author", currentUsername);
            commentData.put("postId", currentPostId);
        } catch (JSONException e) {
            Log.e("CommentsActivity", "Error creating comment data: " + e.getMessage());
            Toast.makeText(this, "Error creating comment data", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Backend returns String, not JSONObject
        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_COMMENTS,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("CommentsActivity", "Comment created: " + response);
                        Toast.makeText(CommentsActivity.this, "Comment posted!", Toast.LENGTH_SHORT).show();
                        commentEditText.setText("");
                        loadComments(); // Refresh the list
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("CommentsActivity", "Failed to create comment: " + error.toString());
                        Toast.makeText(CommentsActivity.this, "Failed to post comment", Toast.LENGTH_SHORT).show();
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
                return commentData.toString().getBytes();
            }
        };
        
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }
    
    /**
     * PUT: Update a comment
     */
    public void updateComment(Long commentId, String newContent) {
        JSONObject commentData = new JSONObject();
        try {
            commentData.put("content", newContent);
            commentData.put("author", currentUsername);
            commentData.put("postId", currentPostId);
        } catch (JSONException e) {
            Log.e("CommentsActivity", "Error creating update data: " + e.getMessage());
            Toast.makeText(this, "Error creating update data", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Backend PUT returns JSONObject (CyComment)
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.PUT,
                URL_COMMENTS + "/" + commentId,
                commentData,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("CommentsActivity", "Comment updated: " + response.toString());
                        Toast.makeText(CommentsActivity.this, "Comment updated!", Toast.LENGTH_SHORT).show();
                        loadComments();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("CommentsActivity", "Failed to update comment: " + error.toString());
                        Toast.makeText(CommentsActivity.this, "Failed to update comment", Toast.LENGTH_SHORT).show();
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };
        
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }
    
    /**
     * DELETE: Delete a comment
     */
    public void deleteComment(Long commentId) {
        StringRequest request = new StringRequest(
                Request.Method.DELETE,
                URL_COMMENTS + "/" + commentId,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("CommentsActivity", "Comment deleted: " + response);
                        Toast.makeText(CommentsActivity.this, "Comment deleted!", Toast.LENGTH_SHORT).show();
                        loadComments();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("CommentsActivity", "Failed to delete comment: " + error.toString());
                        Toast.makeText(CommentsActivity.this, "Failed to delete comment", Toast.LENGTH_SHORT).show();
                    }
                }
        );
        
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }
}

