package com.cyboard.app;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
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

public class HomeFeedActivity extends AppCompatActivity {

    // UI Components
    private RecyclerView postsRecyclerView;
    private PostAdapter postAdapter;
    private List<Post> postsList;
    private final List<Post> allPosts = new ArrayList<>();
    private android.widget.ImageButton refreshButton;
    private boolean isRefreshing = false;
    private android.widget.ImageButton viewModeToggleButton;
    private com.cyboard.app.SwipeablePostView swipeablePostView;
    private boolean isSwipeMode = false;
    private int currentSwipeIndex = 0;
    private Button logoutButton;
    private Button editButton;
    private Button accountButton;
    private Button groupChatButton;
    private Button filterTagsButton;
    private Button createTagButton;
    private Button filterSortButton;
    private Button statisticsButton;
    private Button adminButton;

    private Button marketButton;
    
    // Filter and Sort state
    private String currentSortOrder = "newest"; // newest, oldest, mostLiked, mostComments
    private String currentFilter = "all"; // all, myPosts, likedPosts, withImages, textOnly
    private java.util.Set<Long> likedPostIds = new java.util.HashSet<>(); // Cache of liked post IDs

    // API URL
    private static final String SERVER_URL = "http://coms-3090-012.class.las.iastate.edu:8080";
    private static final String URL_POST = SERVER_URL + "/post";
    private static final String URL_SAVED = SERVER_URL + "/saved";
    private static final String URL_TAGS = SERVER_URL + "/api/tags";
    private static final String URL_IMAGE = SERVER_URL + "/image";
    private static final String URL_SHARED_ALBUMS = SERVER_URL + "/shared-albums";
    private static final String URL_LIKE = SERVER_URL + "/like";
    private static final String URL_REPORT = SERVER_URL + "/report";
    private static final String URL_MARKET = SERVER_URL + "/market";

    // Callback interfaces for like operations
    public interface LikeCallback {
        void onSuccess();
        void onError();
    }
    
    public interface LikeStatusCallback {
        void onResult(boolean isLiked);
    }
    
    // User data
    private String currentUsername;
    private Long currentUserId;
    private boolean isAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_feed);

        // Get userId from Intent or SharedPreferences (not default to 11)
        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
        long uidFromSP = prefs.getLong("userId", -1);
        long uidFromIntent = -1;
        isAdmin = prefs.getBoolean("isAdmin", false);
        
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            currentUsername = extras.getString("USERNAME");
            uidFromIntent = extras.getLong("USER_ID", -1);
        }
        
        // Prefer Intent userId, fallback to SharedPreferences
        long uid = uidFromIntent > 0 ? uidFromIntent : uidFromSP;
        
        // If username not in Intent, get from SharedPreferences
        if (currentUsername == null || currentUsername.isEmpty()) {
            currentUsername = prefs.getString("username", null);
        }
        
        // Validate userId - require login if missing
        // But allow activity to continue if username exists (userId might be in SharedPreferences but not yet read)
        if (uid <= 0) {
            // Check if username exists - if so, try reading SharedPreferences again (might be a timing issue)
            if (currentUsername != null && !currentUsername.isEmpty()) {
                // Try reading SharedPreferences one more time - might be a race condition
                uidFromSP = prefs.getLong("userId", -1);
                if (uidFromSP > 0) {
                    uid = uidFromSP;
                    Log.d("HomeFeed", "Found userId on retry: " + uid);
                } else {
                    // Still no userId - but username exists, so allow activity to continue
                    // UserId will be fetched when needed or can be set later
                    Log.w("HomeFeed", "userId missing but username exists: " + currentUsername + ", allowing activity to continue");
                    currentUserId = -1L; // Will be set when available
                    // Don't redirect - allow activity to load
                }
            } else {
                // No username either - definitely need to login
                Log.e("HomeFeed", "No userId or username found, redirecting to login");
                Toast.makeText(this, "Please log in again", Toast.LENGTH_LONG).show();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return;
            }
        }
        
        if (uid > 0) {
            currentUserId = uid;
        }
        
        // Handle null username case (shouldn't happen after login)
        if (currentUsername == null || currentUsername.isEmpty()) {
            currentUsername = "Demo User";
        }
        
        Log.d("HomeFeed", "Initialized with userId: " + currentUserId + ", username: " + currentUsername);

        // If userId is still missing but username exists, try fetching from SharedPreferences after a delay
        // This handles the case where SharedPreferences.apply() hasn't completed yet
        if (currentUserId == null || currentUserId <= 0) {
            if (currentUsername != null && !currentUsername.isEmpty()) {
                // Post a delayed check to see if userId is now available
                postsRecyclerView.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
                        long userId = prefs.getLong("userId", -1);
                        if (userId > 0 && (currentUserId == null || currentUserId <= 0)) {
                            currentUserId = userId;
                            Log.d("HomeFeed", "Retrieved userId from SharedPreferences: " + currentUserId);
                        }
                    }
                }, 100); // Check after 100ms
            }
        }

        // Initialize UI elements
        postsRecyclerView = findViewById(R.id.posts_recycler_view);
        refreshButton = findViewById(R.id.refresh_button);
        viewModeToggleButton = findViewById(R.id.view_mode_toggle_button);
        swipeablePostView = findViewById(R.id.swipeable_post_view);
        
        // Initialize slide menu overlay - hidden by default
        View menuOverlay = findViewById(R.id.menu_overlay_frame);
        if (menuOverlay != null) {
            menuOverlay.setVisibility(View.GONE);
        }
        
        // Set up Cyboard title click listener to show/hide menu
        TextView cyboardTitle = findViewById(R.id.cyboard_title);
        if (cyboardTitle != null) {
            cyboardTitle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toggleSlideMenu();
                }
            });
        }
        
        // Set up overlay background click listener to hide menu (but not when clicking menu container)
        if (menuOverlay != null) {
            View menuContainer = menuOverlay.findViewById(R.id.slide_menu_container);
            menuOverlay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Only hide if clicking the overlay background, not the menu container
                    if (v == menuOverlay) {
                        hideSlideMenu();
                    }
                }
            });
            // Prevent menu container clicks from propagating to overlay
            if (menuContainer != null) {
                menuContainer.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        // Do nothing - prevent click from reaching overlay
                    }
                });
            }
        }
        
        // Menu overlay buttons
        logoutButton = findViewById(R.id.menu_option_logout);
        editButton = findViewById(R.id.menu_option_edit);
        accountButton = findViewById(R.id.menu_option_account);
        groupChatButton = findViewById(R.id.menu_option_group_chat);
        filterTagsButton = findViewById(R.id.menu_option_filter_tags);
        createTagButton = findViewById(R.id.menu_option_create_tag);
        filterSortButton = findViewById(R.id.menu_option_filter_sort);
        statisticsButton = findViewById(R.id.menu_option_statistics);
        adminButton = findViewById(R.id.admin_button);
        marketButton = findViewById(R.id.menu_option_market);
        
        // Setup theme and font size controls
        setupThemeControls();
        
        // Initialize posts list and adapter
        postsList = new ArrayList<>();
        postAdapter = new PostAdapter(postsList, this);
        postsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        postsRecyclerView.setHasFixedSize(true);
        postsRecyclerView.setAdapter(postAdapter);

        // Set up click listeners
        if (refreshButton != null) {
            refreshButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!isRefreshing) {
                        startRefreshAnimation();
                        fetchPosts();
                    }
                }
            });
        }
        
        // Set up view mode toggle button (switch between list and swipe views)
        if (viewModeToggleButton != null && swipeablePostView != null) {
            // Initialize SwipeablePostView swipe listener
            swipeablePostView.setSwipeListener(new com.cyboard.app.SwipeablePostView.SwipeListener() {
                @Override
                public void onSwipeRight() {
                    // Swipe right = like - show related post
                    // Get current post from index
                    Post currentPost = null;
                    if (currentSwipeIndex >= 0 && currentSwipeIndex < allPosts.size()) {
                        currentPost = allPosts.get(currentSwipeIndex);
                    }
                    showRelatedSwipePost(currentPost);
                }
                
                @Override
                public void onSwipeLeft() {
                    // Swipe left = pass - show random post
                    showRandomSwipePost();
                }
            });
            
            // Set up PostActionListener for button clicks
            swipeablePostView.setPostActionListener(new com.cyboard.app.SwipeablePostView.PostActionListener() {
                @Override
                public void onPassClicked(Post post) {
                    // Pass button - just show random unrelated post (don't toggle like)
                    showRandomSwipePost();
                }
                
                @Override
                public void onLikeClicked(Post post) {
                    // Check if already liked, then update count optimistically
                    final int currentLikes = post.getLikes();
                    checkIfLiked(post.getId(), new LikeStatusCallback() {
                        @Override
                        public void onResult(boolean isLiked) {
                            // Update like count optimistically (toggle: if liked, -1; if not liked, +1)
                            int newLikes = isLiked ? currentLikes - 1 : currentLikes + 1;
                            
                            // Update the Post object's like count immediately
                            post.setLikes(newLikes);
                            
                            // Update the view
                            if (swipeablePostView != null) {
                                swipeablePostView.updateLikeCount(newLikes);
                            }
                            
                            // Also update in allPosts list so it persists
                            for (Post p : allPosts) {
                                if (p.getId().equals(post.getId())) {
                                    p.setLikes(newLikes);
                                    break;
                                }
                            }
                            
                            // Toggle like and show related post
                            // Find the actual post in allPosts to ensure we have latest data
                            final Long likedPostId = post.getId();
                            Post actualLikedPost = null;
                            for (Post p : allPosts) {
                                if (p.getId().equals(likedPostId)) {
                                    actualLikedPost = p;
                                    break;
                                }
                            }
                            if (actualLikedPost == null) {
                                actualLikedPost = post;
                            }
                            
                            final Post likedPostForRelated = actualLikedPost; // Store reference to the post that was liked
                            toggleLike(post.getId(), new LikeCallback() {
                                @Override
                                public void onSuccess() {
                                    // After liking, show related post from same user or similar tags
                                    // Pass the actual post that was liked from allPosts
                                    showRelatedSwipePost(likedPostForRelated);
                                }
                                @Override
                                public void onError() {
                                    // Revert like count if toggle failed - go back to original count
                                    post.setLikes(currentLikes);
                                    
                                    // Update in allPosts list
                                    for (Post p : allPosts) {
                                        if (p.getId().equals(post.getId())) {
                                            p.setLikes(currentLikes);
                                            break;
                                        }
                                    }
                                    
                                    if (swipeablePostView != null) {
                                        swipeablePostView.updateLikeCount(currentLikes);
                                    }
                                    
                                    Toast.makeText(HomeFeedActivity.this, "Failed to update like", Toast.LENGTH_SHORT).show();
                                    // Don't show next post if like failed
                                }
                            });
                        }
                    });
                }
                
                @Override
                public void onCommentsClicked(Post post) {
                    // Navigate to comments
                    navigateToComments(post.getId());
                }
                
                @Override
                public void onLikesClicked(Post post) {
                    // Navigate to likes viewer
                    navigateToLikes(post.getId());
                }
                
                @Override
                public void onShuffleClicked() {
                    // Shuffle to a completely random post
                    showRandomSwipePost();
                }
            });
            
            viewModeToggleButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toggleViewMode();
                }
            });
        } else {
            // If swipe view not found, log warning
            if (swipeablePostView == null) {
                Log.w("HomeFeed", "SwipeablePostView not found in layout");
            }
        }
        
        // Attach post creation toggle button
        PostToggleHelper.attach(this);
        
        // Attach homework chat toggle button
        HomeworkChatToggleHelper.attach(this);

        // Set up menu overlay button listeners
        if (logoutButton != null) {
            logoutButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeFeedActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                }
            });
        }

        if (editButton != null) {
            editButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeFeedActivity.this, EditUser.class);
                    intent.putExtra("USERNAME", currentUsername);
                    startActivity(intent);
                }
            });
        }

        if (accountButton != null) {
            accountButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeFeedActivity.this, UserPage.class);
                    intent.putExtra("USERNAME", currentUsername);
                    startActivity(intent);
                }
            });
        }
        
        if (groupChatButton != null) {
            groupChatButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeFeedActivity.this, GroupChatListActivity.class);
                    intent.putExtra("USERNAME", currentUsername);
                    intent.putExtra("USER_ID", currentUserId);
                    startActivity(intent);
                }
            });
        }
        
        if (filterTagsButton != null) {
            filterTagsButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeFeedActivity.this, TagsActivity.class);
                    intent.putExtra("USER_ID", currentUserId);
                    intent.putExtra("FILTER_MODE", true); // Indicate this is for filtering posts
                    startActivity(intent);
                }
            });
        }
        
        if (createTagButton != null) {
            createTagButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeFeedActivity.this, TagsActivity.class);
                    intent.putExtra("USER_ID", currentUserId);
                    // Not in select mode or filter mode - just open tags activity to create tags
                    startActivity(intent);
                }
            });
        }
        
        if (filterSortButton != null) {
            filterSortButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    hideSlideMenu();
                    showFilterSortDialog();
                }
            });
        }
        
        if (statisticsButton != null) {
            statisticsButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    hideSlideMenu();
                    showStatisticsDashboard();
                }
            });
        }

        if (adminButton != null) {
            adminButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    checkAdminAndOpenPanel();
                }
            });
        }

        if(marketButton != null){
            marketButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent i = new Intent(HomeFeedActivity.this, MarketActivity.class);
                    startActivity(i);
                }
            });

        }
        SearchToggleHelper.attach(this);
        
        // Apply initial theme
        applyTheme();

        // Check if we should filter posts by tags
        if (extras != null && extras.getBoolean("FILTER_TAGS", false)) {
            long[] tagIds = extras.getLongArray("TAG_IDS");
            if (tagIds != null && tagIds.length > 0) {
                List<Long> tagIdsList = new ArrayList<>();
                for (long tagId : tagIds) {
                    tagIdsList.add(tagId);
                }
                fetchPostsByTags(tagIdsList);
            } else {
                fetchPosts();
            }
        } else {
            // Fetch posts on activity start
        fetchPosts();
        }
    }

    /**
     * Helper method to get detailed error information from VolleyError
     */
    private String getVolleyErrorDetail(VolleyError error) {
        if (error == null) return "unknown";
        if (error.networkResponse != null) {
            String body = "";
            try {
                body = new String(error.networkResponse.data, "UTF-8");
            } catch (Exception ignored) {}
            return "HTTP " + error.networkResponse.statusCode + (body.isEmpty() ? "" : (" | " + body));
        }
        return error.getMessage() != null ? error.getMessage() : "unknown";
    }

    /**
     * Helper method to handle 401/403 errors (session expired)
     * Returns true if handled (should return early), false otherwise
     */
    private boolean handleAuthError(VolleyError error) {
        int code = error != null && error.networkResponse != null ? error.networkResponse.statusCode : -1;
        if (code == 401 || code == 403) {
            Toast.makeText(HomeFeedActivity.this, "Session expired. Please log in again.", Toast.LENGTH_LONG).show();
            // Clear saved credentials
            getSharedPreferences("auth", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(HomeFeedActivity.this, LoginActivity.class));
            finish();
            return true;
        }
        return false;
    }

    /**
     * Public method to refresh posts (called by PostCreationSheet after post creation)
     */
    public void refreshPosts() {
                        fetchPosts();
                    }

    /**
     * Get the logged-in username (for PostAdapter)
     */
    public String getLoggedInUsername() {
        return currentUsername;
    }

    /**
     * Fetches all posts using GET request
     */
    private void fetchPosts() {
        // Create GET request for JSON array
        JsonArrayRequest fetchPostsRequest = new JsonArrayRequest(
                Request.Method.GET,
                URL_POST,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        stopRefreshAnimation();
                        Log.d("HomeFeed", "Posts fetched: " + response.length());
                        postsList.clear();
                        allPosts.clear();
                        try {
                            // Reverse order to show latest posts first
                            for (int i = response.length() - 1; i >= 0; i--) {
                                JSONObject postJson = response.getJSONObject(i);
                                
                                // Backend provides author and likes directly
                                String author = postJson.optString("author", "Unknown");
                                int likes = postJson.optInt("likes", 0);
                                
                                // Extract userId from user object if present
                                Long userId = null;
                                if (postJson.has("user")) {
                                    JSONObject userObj = postJson.optJSONObject("user");
                                    if (userObj != null && userObj.has("id")) {
                                        userId = userObj.optLong("id", -1);
                                        if (userId <= 0) userId = null;
                                    }
                                }
                                
                                Post post = new Post(
                                        postJson.getLong("id"),
                                        postJson.optString("title", ""),
                                        postJson.optString("content", ""),
                                        postJson.optString("imageURL", ""),
                                        postJson.optString("classification", "regular"),
                                        author,
                                        likes,
                                        userId
                                );
                                
                                // Load tags for the post
                                List<String> postTags = new ArrayList<>();
                                if (postJson.has("tags")) {
                                    try {
                                        JSONArray tagsArray = postJson.optJSONArray("tags");
                                        if (tagsArray != null) {
                                            for (int j = 0; j < tagsArray.length(); j++) {
                                                JSONObject tagObj = tagsArray.getJSONObject(j);
                                                String tagName = tagObj.optString("name", "");
                                                if (!tagName.isEmpty()) {
                                                    postTags.add(tagName);
                                                }
                                            }
                                        }
                                    } catch (JSONException e) {
                                        Log.e("HomeFeed", "Error parsing tags: " + e.getMessage());
                                    }
                                }
                                post.setTags(postTags);

                                allPosts.add(post);
                            }
                            // Apply current filter and sort after fetching
                            applyFilterAndSort();
                            
                            // If in swipe mode, update swipe view with random post
                            if (isSwipeMode && swipeablePostView != null && !allPosts.isEmpty()) {
                                // Use random post when posts are fetched
                                java.util.Random random = new java.util.Random();
                                int randomIndex = random.nextInt(allPosts.size());
                                currentSwipeIndex = randomIndex;
                                swipeablePostView.showPost(allPosts.get(randomIndex));
                            }
                        } catch (JSONException e) {
                            Log.e("HomeFeed", "Error parsing posts: " + e.getMessage());
                            Toast.makeText(HomeFeedActivity.this, "Error parsing posts", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Stop refresh animation on error
                        stopRefreshAnimation();
                        // Handle 401/403 - session expired
                        if (handleAuthError(error)) return;
                        
                        Log.e("HomeFeed", "Failed to fetch posts: " + error.toString());
                        String errorMsg = error.getMessage() != null ? error.getMessage() : "Unknown error";
                        Toast.makeText(HomeFeedActivity.this, "Failed to fetch posts: " + errorMsg, Toast.LENGTH_LONG).show();
                    }
                }
        );

        // Add request to Volley queue using VolleySingleton
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(fetchPostsRequest);
    }

    /**
     * Checks if the current user has already liked a post
     */
    public void checkIfLiked(Long postId, LikeStatusCallback callback) {
        if (currentUsername == null || currentUsername.isEmpty()) {
            callback.onResult(false);
            return;
        }
        
        String url = URL_LIKE + "/post/" + postId + "/" + currentUsername;
        JsonArrayRequest checkRequest = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        // If array is not empty, user has liked the post
                        callback.onResult(response.length() > 0);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // On error, assume not liked
                        callback.onResult(false);
                    }
                }
        );
        
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(checkRequest);
    }

    /**
     * Toggles like on a post using POST request - backend toggles like/unlike
     */
    public void toggleLike(Long postId, LikeCallback callback) {
        try {
            JSONObject requestBody = new JSONObject();
            requestBody.put("postId", postId);
            requestBody.put("username", currentUsername);

        JsonObjectRequest likeRequest = new JsonObjectRequest(
                    Request.Method.POST,
                    URL_LIKE,
                    requestBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                            Log.d("HomeFeed", "Like toggled: " + response.toString());
                            callback.onSuccess();
                        fetchPosts(); // Refresh to show updated like count
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle 401/403 - session expired
                            if (handleAuthError(error)) {
                                callback.onError();
                                return;
                            }
                        
                            Log.e("HomeFeed", "Failed to toggle like: " + error.toString());
                            callback.onError();
                    }
                }
        );

        // Add request to Volley queue using VolleySingleton
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(likeRequest);
        } catch (JSONException e) {
            Log.e("HomeFeed", "Error creating like request: " + e.toString());
            callback.onError();
        }
    }

    /**
     * Deletes a post using DELETE request
     * Validates that the post belongs to the logged-in user before deleting
     */
    public void deletePost(Long postId, String postAuthor) {
        // Validate ownership (admins can delete any post)
        if (!isAdmin && (postAuthor == null || !postAuthor.equals(currentUsername))) {
            Toast.makeText(this, "You can only delete your own posts", Toast.LENGTH_SHORT).show();
            Log.e("HomeFeed", "Delete attempt failed: Post author (" + postAuthor + ") does not match logged-in user (" + currentUsername + ")");
            return;
        }

        StringRequest deleteRequest = new StringRequest(
                Request.Method.DELETE,
                URL_POST + "/" + postId,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("HomeFeed", "Post deleted: " + response);
                        Toast.makeText(HomeFeedActivity.this, "Post deleted!", Toast.LENGTH_SHORT).show();
                        fetchPosts(); // Refresh the feed
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle 401/403 - session expired
                        if (handleAuthError(error)) return;
                        
                        String errorDetail = getVolleyErrorDetail(error);
                        Log.e("HomeFeed", "Failed to delete post: " + errorDetail);
                        
                        // Check if it's a 500 error (server-side issue)
                        int statusCode = error != null && error.networkResponse != null ? error.networkResponse.statusCode : -1;
                        if (statusCode == 500) {
                            Toast.makeText(HomeFeedActivity.this, "Unable to delete post. It may have comments or likes that need to be removed first.", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(HomeFeedActivity.this, "Failed to delete post: " + errorDetail, Toast.LENGTH_LONG).show();
                        }
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Accept", "application/json");
                return headers;
            }
        };

        // Set retry policy and disable caching
        deleteRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000, // 10 seconds timeout
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        deleteRequest.setShouldCache(false);

        // Add request to Volley queue using VolleySingleton
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(deleteRequest);
    }

    /**
     * Edits a post using PUT request
     * Validates that the post belongs to the logged-in user before editing
     */
    public void editPost(Long postId, String newContent, Post originalPost) {
        // Validate ownership (admins can edit any post)
        if (!isAdmin && (originalPost == null || originalPost.getAuthor() == null || !originalPost.getAuthor().equals(currentUsername))) {
            Toast.makeText(this, "You can only edit your own posts", Toast.LENGTH_SHORT).show();
            Log.e("HomeFeed", "Edit attempt failed: Post author does not match logged-in user");
            return;
        }

        // Create JSON object for edit - include all fields backend expects
        JSONObject editData = new JSONObject();
        try {
            // Required fields
            editData.put("title", originalPost.getTitle() != null ? originalPost.getTitle() : "Post by " + currentUsername);
            editData.put("content", newContent);
            editData.put("author", currentUsername); // Backend expects author field
            editData.put("imageURL", originalPost.getImageURL() != null && !originalPost.getImageURL().isEmpty() 
                    ? originalPost.getImageURL() 
                    : "NO_IMAGE");
            editData.put("classification", originalPost.getClassification() != null ? originalPost.getClassification() : "regular");
            
            // User object with id and username
            JSONObject userObj = new JSONObject();
            userObj.put("id", currentUserId);
            userObj.put("username", currentUsername);
            editData.put("user", userObj);
            
            // Tags array - send empty to preserve existing tags
            // Backend only updates tags if array is not empty, so empty array preserves existing tags
            JSONArray tagsArray = new JSONArray();
            editData.put("tags", tagsArray);
        } catch (JSONException e) {
            Log.e("HomeFeed", "Error creating edit data: " + e.getMessage());
            Toast.makeText(this, "Error creating edit data", Toast.LENGTH_SHORT).show();
            return;
        }

        JsonObjectRequest editRequest = new JsonObjectRequest(
                Request.Method.PUT,
                URL_POST + "/" + postId,
                editData,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("HomeFeed", "Post updated: " + response.toString());
                        Toast.makeText(HomeFeedActivity.this, "Post updated!", Toast.LENGTH_SHORT).show();
                        fetchPosts(); // Refresh the feed
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle 401/403 - session expired
                        if (handleAuthError(error)) return;
                        
                        String errorDetail = getVolleyErrorDetail(error);
                        Log.e("HomeFeed", "Failed to update post: " + errorDetail);
                        Toast.makeText(HomeFeedActivity.this, "Failed to update post: " + errorDetail, Toast.LENGTH_LONG).show();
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

        // Set retry policy and disable caching
        editRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000, // 10 seconds timeout
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        editRequest.setShouldCache(false);

        // Add request to Volley queue using VolleySingleton
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(editRequest);
    }

    /**
     * Navigate to UserPage when author name is clicked
     */
    public void navigateToUserPage(String username, Long userId) {
        if (username == null || username.isEmpty()) {
            Toast.makeText(this, "User information not available", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, UserPage.class);
        intent.putExtra("USERNAME", username);
        if (userId != null && userId > 0) {
            intent.putExtra("id", String.valueOf(userId));
        }
        startActivity(intent);
    }

    /**
     * Navigate to CommentsActivity when comment button is clicked
     */
    public void navigateToComments(Long postId) {
        Intent intent = new Intent(this, CommentsActivity.class);
        intent.putExtra("POST_ID", postId);
        intent.putExtra("USERNAME", currentUsername);
        startActivity(intent);
    }

    /**
     * Navigate to LikesActivity to view who liked the post
     */
    public void navigateToLikes(Long postId) {
        Intent intent = new Intent(this, LikesActivity.class);
        intent.putExtra("POST_ID", postId);
        intent.putExtra("USERNAME", currentUsername);
        startActivity(intent);
    }

    /**
     * Save a post to saved posts (for shared album functionality)
     * Shows album selection dialog to choose which album to share the post to
     */
    public void savePost(Long postId) {
        if (currentUserId == null || currentUserId <= 0) {
            Toast.makeText(this, "Please log in to save posts", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUsername == null || currentUsername.isEmpty()) {
            Toast.makeText(this, "User information not available", Toast.LENGTH_SHORT).show();
            return;
        }

        // Fetch user's albums and show selection dialog
        fetchUserAlbumsForSelection(postId);
    }

    /**
     * Fetch user's albums to show in selection dialog
     */
    private void fetchUserAlbumsForSelection(Long postId) {
        String url = URL_SHARED_ALBUMS + "/user/" + currentUsername;

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        List<Album> albums = new ArrayList<>();
                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject albumJson = response.getJSONObject(i);
                                Long id = albumJson.has("id") ? albumJson.optLong("id") : null;
                                String name = albumJson.optString("name", "");
                                String owner = "";
                                
                                if (albumJson.has("ownerUsername")) {
                                    owner = albumJson.optString("ownerUsername", "");
                                } else if (albumJson.has("owner") && !albumJson.isNull("owner")) {
                                    JSONObject ownerObj = albumJson.optJSONObject("owner");
                                    if (ownerObj != null) {
                                        owner = ownerObj.optString("username", "");
                                    }
                                }
                                
                                if (id != null) {
                                    albums.add(new Album(id, name, owner));
                                }
                            }
                            showAlbumSelectionDialog(albums, postId);
                        } catch (JSONException e) {
                            Log.e("HomeFeed", "Error parsing albums: " + e.getMessage());
                            Toast.makeText(HomeFeedActivity.this, "Error loading albums", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        if (handleAuthError(error)) return;
                        Log.e("HomeFeed", "Failed to fetch albums: " + error.toString());
                        Toast.makeText(HomeFeedActivity.this, "Failed to load albums", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * Show dialog to select which album to share the post to
     */
    private void showAlbumSelectionDialog(List<Album> albums, Long postId) {
        if (albums == null || albums.isEmpty()) {
            Toast.makeText(this, "You don't have any albums. Create one first!", Toast.LENGTH_LONG).show();
            return;
        }

        // Create array of album names for the dialog
        String[] albumNames = new String[albums.size()];
        for (int i = 0; i < albums.size(); i++) {
            albumNames[i] = albums.get(i).getName();
        }

        new android.app.AlertDialog.Builder(this)
                .setTitle("Select Album to Share Post")
                .setItems(albumNames, (dialog, which) -> {
                    Album selectedAlbum = albums.get(which);
                    sharePostToAlbum(selectedAlbum.getId(), postId);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Share post to selected album
     * Endpoint: POST /shared-albums/{albumId}/posts/{postId}
     */
    private void sharePostToAlbum(Long albumId, Long postId) {
        String url = URL_SHARED_ALBUMS + "/" + albumId + "/posts/" + postId;

        StringRequest shareRequest = new StringRequest(
                Request.Method.POST,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("HomeFeed", "Post shared to album: " + response);
                        Toast.makeText(HomeFeedActivity.this, "Post shared to album!", Toast.LENGTH_SHORT).show();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        if (handleAuthError(error)) return;
                        String errorDetail = getVolleyErrorDetail(error);
                        Log.e("HomeFeed", "Failed to share post to album: " + errorDetail);
                        Toast.makeText(HomeFeedActivity.this, "Failed to share post: " + errorDetail, Toast.LENGTH_LONG).show();
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Accept", "application/json");
                return headers;
            }
        };

        shareRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        shareRequest.setShouldCache(false);

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(shareRequest);
    }


    /**
     * Add tags to a post after creation
     * Endpoint: POST /api/tags/post/{postId}/tags
     */
    private void addTagsToPost(Long postId, List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            Log.d("HomeFeed", "No tags to add to post");
            return;
        }
        
        JSONArray tagIdsArray = new JSONArray();
        for (Long tagId : tagIds) {
            tagIdsArray.put(tagId);
        }

        // Backend expects JSON array in body
        StringRequest addTagsRequest = new StringRequest(
                Request.Method.POST,
                URL_TAGS + "/post/" + postId + "/tags",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("HomeFeed", "Tags added to post: " + response);
                        Toast.makeText(HomeFeedActivity.this, "Tags added to post!", Toast.LENGTH_SHORT).show();
                        // Refresh posts to show tags
                        fetchPosts();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("HomeFeed", "Failed to add tags to post: " + getVolleyErrorDetail(error));
                        // Don't show error toast - tags might already be added or endpoint might not exist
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
                try {
                    return tagIdsArray.toString().getBytes("UTF-8");
                } catch (java.io.UnsupportedEncodingException e) {
                    return tagIdsArray.toString().getBytes();
                }
            }
            
            @Override
            public String getBodyContentType() {
                return "application/json; charset=utf-8";
            }
        };

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(addTagsRequest);
    }

    /**
     * Fetch posts filtered by tags
     * Note: This uses the general GET /post endpoint and filters client-side
     * If backend has a specific tag filtering endpoint, use that instead
     */
    private void fetchPostsByTags(List<Long> tagIds) {
        // For now, fetch all posts and filter client-side
        // TODO: If backend has GET /post?tags=1,2,3 endpoint, use that
        JsonArrayRequest fetchPostsRequest = new JsonArrayRequest(
                Request.Method.GET,
                URL_POST,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("HomeFeed", "Posts fetched for filtering: " + response.length());
                        postsList.clear();
                        try {
                            // Reverse order to show latest posts first
                            for (int i = response.length() - 1; i >= 0; i--) {
                                JSONObject postJson = response.getJSONObject(i);
                                
                                // Check if post has any of the selected tags
                                boolean hasTag = false;
                                if (postJson.has("tags")) {
                                    JSONArray postTags = postJson.optJSONArray("tags");
                                    if (postTags != null) {
                                        for (int j = 0; j < postTags.length(); j++) {
                                            JSONObject tag = postTags.getJSONObject(j);
                                            Long tagId = tag.optLong("id", -1);
                                            if (tagIds.contains(tagId)) {
                                                hasTag = true;
                                                break;
                                            }
                                        }
                                    }
                                }
                                
                                // Only add posts that have at least one of the selected tags
                                if (hasTag) {
                                    String author = postJson.optString("author", "Unknown");
                                    int likes = postJson.optInt("likes", 0);
                                    
                                    Long userId = null;
                                    if (postJson.has("user")) {
                                        JSONObject userObj = postJson.optJSONObject("user");
                                        if (userObj != null && userObj.has("id")) {
                                            userId = userObj.optLong("id", -1);
                                            if (userId <= 0) userId = null;
                                        }
                                    }
                                    
                                    Post post = new Post(
                                            postJson.getLong("id"),
                                            postJson.optString("title", ""),
                                            postJson.optString("content", ""),
                                            postJson.optString("imageURL", ""),
                                            postJson.optString("classification", "regular"),
                                            author,
                                            likes,
                                            userId
                                    );
                                    
                                    // Load tags for the post
                                    List<String> postTags = new ArrayList<>();
                                    if (postJson.has("tags")) {
                                        try {
                                            JSONArray tagsArray = postJson.optJSONArray("tags");
                                            if (tagsArray != null) {
                                                for (int j = 0; j < tagsArray.length(); j++) {
                                                    JSONObject tagObj = tagsArray.getJSONObject(j);
                                                    String tagName = tagObj.optString("name", "");
                                                    if (!tagName.isEmpty()) {
                                                        postTags.add(tagName);
                                                    }
                                                }
                                            }
                                        } catch (JSONException e) {
                                            Log.e("HomeFeed", "Error parsing tags: " + e.getMessage());
                                        }
                                    }
                                    post.setTags(postTags);
                                    
                                    postsList.add(post);
                                }
                            }
                            postAdapter.notifyDataSetChanged();
                            Toast.makeText(HomeFeedActivity.this, "Showing " + postsList.size() + " post(s) with selected tags", Toast.LENGTH_SHORT).show();
                        } catch (JSONException e) {
                            Log.e("HomeFeed", "Error parsing filtered posts: " + e.getMessage());
                            Toast.makeText(HomeFeedActivity.this, "Error parsing posts", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        if (handleAuthError(error)) return;
                        Log.e("HomeFeed", "Failed to fetch filtered posts: " + error.toString());
                        Toast.makeText(HomeFeedActivity.this, "Failed to fetch posts", Toast.LENGTH_LONG).show();
                    }
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(fetchPostsRequest);
    }
    
    /**
     * Toggle slide menu visibility
     */
    private void toggleSlideMenu() {
        View menuOverlay = findViewById(R.id.menu_overlay_frame);
        if (menuOverlay != null) {
            if (menuOverlay.getVisibility() == View.VISIBLE) {
                hideSlideMenu();
            } else {
                showSlideMenu();
            }
        }
    }
    
    /**
     * Show slide menu
     */
    private void showSlideMenu() {
        View menuOverlay = findViewById(R.id.menu_overlay_frame);
        if (menuOverlay != null) {
            menuOverlay.setVisibility(View.VISIBLE);
            menuOverlay.setAlpha(0f);
            menuOverlay.animate()
                    .alpha(1f)
                    .setDuration(200)
                    .start();
        }
    }
    
    /**
     * Hide slide menu
     */
    private void hideSlideMenu() {
        View menuOverlay = findViewById(R.id.menu_overlay_frame);
        if (menuOverlay != null) {
            menuOverlay.animate()
                    .alpha(0f)
                    .setDuration(200)
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            menuOverlay.setVisibility(View.GONE);
                        }
                    })
                    .start();
        }
    }
    
    /**
     * Toggle between list view and swipe (Tinder-style) view
     */
    private void toggleViewMode() {
        if (postsRecyclerView == null || swipeablePostView == null) {
            Toast.makeText(this, "View toggle not available", Toast.LENGTH_SHORT).show();
            return;
        }
        
        isSwipeMode = !isSwipeMode;
        
        if (isSwipeMode) {
            // Switch to swipe view
            postsRecyclerView.setVisibility(View.GONE);
            swipeablePostView.setVisibility(View.VISIBLE);
            
            // Load posts into swipe view - start with random post
            if (!allPosts.isEmpty()) {
                java.util.Random random = new java.util.Random();
                int randomIndex = random.nextInt(allPosts.size());
                currentSwipeIndex = randomIndex;
                Post randomPost = allPosts.get(randomIndex);
                swipeablePostView.showPost(randomPost);
            } else {
                // Fetch posts if not loaded
                fetchPosts();
            }
            
            Toast.makeText(this, "Swipe Mode", Toast.LENGTH_SHORT).show();
        } else {
            // Switch to list view
            swipeablePostView.setVisibility(View.GONE);
            postsRecyclerView.setVisibility(View.VISIBLE);
            
            Toast.makeText(this, "List Mode", Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Show random unrelated post in swipe view (for Pass)
     */
    private void showRandomSwipePost() {
        if (swipeablePostView == null || allPosts.isEmpty()) {
            fetchPosts();
            return;
        }
        
        // Get a random post from different user or different tags
        java.util.Random random = new java.util.Random();
        Post currentPost = null;
        if (currentSwipeIndex >= 0 && currentSwipeIndex < allPosts.size()) {
            currentPost = allPosts.get(currentSwipeIndex);
        }
        
        List<Post> unrelatedPosts = new ArrayList<>();
        for (Post post : allPosts) {
            if (currentPost == null || !post.getId().equals(currentPost.getId())) {
                // Different user or different tags
                if (currentPost == null || 
                    !post.getAuthor().equals(currentPost.getAuthor()) ||
                    !hasMatchingTags(post, currentPost)) {
                    unrelatedPosts.add(post);
                }
            }
        }
        
        if (!unrelatedPosts.isEmpty()) {
            int randomIndex = random.nextInt(unrelatedPosts.size());
            Post randomPost = unrelatedPosts.get(randomIndex);
            // Find the index in allPosts
            for (int i = 0; i < allPosts.size(); i++) {
                if (allPosts.get(i).getId().equals(randomPost.getId())) {
                    currentSwipeIndex = i;
                    break;
                }
            }
            swipeablePostView.showPost(randomPost);
        } else {
            // Fallback to any random post (different from current)
            int randomIndex;
            do {
                randomIndex = random.nextInt(allPosts.size());
            } while (currentPost != null && allPosts.get(randomIndex).getId().equals(currentPost.getId()) && allPosts.size() > 1);
            
            currentSwipeIndex = randomIndex;
            swipeablePostView.showPost(allPosts.get(randomIndex));
        }
    }
    
    /**
     * Show related post in swipe view (for Like - same tags or same author)
     */
    private void showRelatedSwipePost(Post currentPost) {
        if (swipeablePostView == null || allPosts.isEmpty()) {
            fetchPosts();
            return;
        }
        
        // If no post provided, try to get from current index
        if (currentPost == null) {
            if (currentSwipeIndex >= 0 && currentSwipeIndex < allPosts.size()) {
                currentPost = allPosts.get(currentSwipeIndex);
            } else {
                showRandomSwipePost();
                return;
            }
        }
        
        if (currentPost == null) {
            showRandomSwipePost();
            return;
        }
        
        // Find the actual post object in allPosts to ensure we have the latest data
        Post actualCurrentPost = null;
        for (Post p : allPosts) {
            if (p.getId().equals(currentPost.getId())) {
                actualCurrentPost = p;
                break;
            }
        }
        
        if (actualCurrentPost == null) {
            actualCurrentPost = currentPost;
        }
        
        // Make final for lambda usage
        final Post finalCurrentPost = actualCurrentPost;
        
        // Find related posts (same tags or same author)
        List<Post> relatedPosts = new ArrayList<>();
        List<String> currentTags = finalCurrentPost.getTags();
        String currentAuthor = finalCurrentPost.getAuthor();
        final Long currentPostId = finalCurrentPost.getId(); // Make ID final for comparison
        
        Log.d("HomeFeed", "Finding related posts for post ID: " + finalCurrentPost.getId());
        Log.d("HomeFeed", "Current author: " + currentAuthor);
        Log.d("HomeFeed", "Current tags: " + (currentTags != null ? currentTags.toString() : "null"));
        Log.d("HomeFeed", "Total posts in allPosts: " + allPosts.size());
        
        for (Post post : allPosts) {
            if (!post.getId().equals(currentPostId)) {
                boolean isRelated = false;
                String matchReason = "";
                
                // Check for matching tags first (priority) - case insensitive
                if (currentTags != null && !currentTags.isEmpty() && post.getTags() != null && !post.getTags().isEmpty()) {
                    for (String tag : currentTags) {
                        if (tag != null && !tag.trim().isEmpty()) {
                            String tagLower = tag.toLowerCase().trim();
                            for (String postTag : post.getTags()) {
                                if (postTag != null && postTag.toLowerCase().trim().equals(tagLower)) {
                                    isRelated = true;
                                    matchReason = "tag: " + tag;
                                    Log.d("HomeFeed", "Found related post by tag: " + tag + " - Post ID: " + post.getId() + ", Author: " + post.getAuthor());
                                    break;
                                }
                            }
                            if (isRelated) break;
                        }
                    }
                }
                
                // Check for same author (also add if tags matched, but prioritize tag matches)
                if (currentAuthor != null && post.getAuthor() != null) {
                    if (currentAuthor.trim().equalsIgnoreCase(post.getAuthor().trim())) {
                        if (!isRelated) {
                            isRelated = true;
                            matchReason = "author: " + currentAuthor;
                        }
                        Log.d("HomeFeed", "Found related post by author: " + currentAuthor + " - Post ID: " + post.getId());
                    }
                }
                
                if (isRelated) {
                    relatedPosts.add(post);
                    Log.d("HomeFeed", "Added related post ID: " + post.getId() + " (matched by " + matchReason + ")");
                }
            }
        }
        
        Log.d("HomeFeed", "Found " + relatedPosts.size() + " related posts");
        
        if (!relatedPosts.isEmpty()) {
            java.util.Random random = new java.util.Random();
            
            // Remove current post from related posts if it's there
            relatedPosts.removeIf(p -> p.getId().equals(finalCurrentPost.getId()));
            
            if (relatedPosts.isEmpty()) {
                // If removing current post left us with nothing, show random
                Log.d("HomeFeed", "No other related posts found after removing current, showing random");
                showRandomSwipePost();
                return;
            }
            
            int randomIndex = random.nextInt(relatedPosts.size());
            Post relatedPost = relatedPosts.get(randomIndex);
            
            // Find index in allPosts
            currentSwipeIndex = -1;
            for (int i = 0; i < allPosts.size(); i++) {
                if (allPosts.get(i).getId().equals(relatedPost.getId())) {
                    currentSwipeIndex = i;
                    break;
                }
            }
            
            if (currentSwipeIndex >= 0) {
                Log.d("HomeFeed", "Showing related post ID: " + relatedPost.getId() + " at index: " + currentSwipeIndex);
                Log.d("HomeFeed", "Related post author: " + relatedPost.getAuthor());
                Log.d("HomeFeed", "Related post tags: " + (relatedPost.getTags() != null ? relatedPost.getTags().toString() : "null"));
                swipeablePostView.showPost(relatedPost);
            } else {
                // Fallback if not found - this shouldn't happen but handle it
                Log.w("HomeFeed", "Related post not found in allPosts, showing random");
                showRandomSwipePost();
            }
        } else {
            // No related posts, show random but different from current
            Log.d("HomeFeed", "No related posts found, showing random");
            showRandomSwipePost();
        }
    }
    
    /**
     * Overload for backward compatibility
     */
    private void showRelatedSwipePost() {
        Post currentPost = null;
        if (currentSwipeIndex >= 0 && currentSwipeIndex < allPosts.size()) {
            currentPost = allPosts.get(currentSwipeIndex);
        }
        showRelatedSwipePost(currentPost);
    }
    
    /**
     * Check if two posts have matching tags
     */
    private boolean hasMatchingTags(Post post1, Post post2) {
        if (post1.getTags() == null || post2.getTags() == null) {
            return false;
        }
        for (String tag : post1.getTags()) {
            if (post2.getTags().contains(tag)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Start the refresh button rotation animation
     * Animation stops after one rotation or when posts are fetched
     */
    private void startRefreshAnimation() {
        if (refreshButton == null || isRefreshing) {
            return;
        }
        isRefreshing = true;
        // Reset rotation to 0 first
        refreshButton.setRotation(0f);
        // Animate one full rotation (360 degrees)
        refreshButton.animate()
                .rotationBy(360f)
                .setDuration(500)
                .setListener(new android.animation.AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(android.animation.Animator animation) {
                        // Stop after one rotation - stopRefreshAnimation() will be called when posts are fetched
                        // If still refreshing after animation ends, it means fetch is taking longer
                        // But we only want one rotation, so we stop here
                        if (refreshButton != null) {
                            refreshButton.setRotation(0f);
                        }
                    }
                })
                .start();
    }
    
    /**
     * Stop the refresh button rotation animation
     */
    private void stopRefreshAnimation() {
        isRefreshing = false;
        if (refreshButton != null) {
            refreshButton.animate().cancel();
            refreshButton.setRotation(0f);
        }
    }
    
    /**
     * Setup theme toggle control in menu
     */
    private void setupThemeControls() {
        // Theme toggle
        View themeToggle = findViewById(R.id.theme_status_text);
        if (themeToggle != null && themeToggle.getParent() != null) {
            ((View) themeToggle.getParent()).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String currentTheme = ThemeManager.getTheme(HomeFeedActivity.this);
                    String newTheme = ThemeManager.THEME_DARK.equals(currentTheme) 
                        ? ThemeManager.THEME_LIGHT 
                        : ThemeManager.THEME_DARK;
                    ThemeManager.setTheme(HomeFeedActivity.this, newTheme);
                    applyTheme();
                    updateThemeStatusText();
                }
            });
        }
        
        updateThemeStatusText();
    }
    
    /**
     * Update theme status text in menu
     */
    private void updateThemeStatusText() {
        TextView themeStatus = findViewById(R.id.theme_status_text);
        if (themeStatus != null) {
            String theme = ThemeManager.getTheme(this);
            themeStatus.setText(ThemeManager.THEME_DARK.equals(theme) ? "Dark" : "Light");
        }
    }
    
    /**
     * Apply theme to all views
     */
    private void applyTheme() {
        String theme = ThemeManager.getTheme(this);
        
        // Apply to main feed background
        View feedLayout = findViewById(R.id.posts_recycler_view);
        if (feedLayout != null && feedLayout.getParent() != null) {
            View parent = (View) feedLayout.getParent();
            if (ThemeManager.THEME_LIGHT.equals(theme)) {
                // Use ISU wall image for light mode
                android.graphics.drawable.Drawable bgDrawable = ThemeManager.getBackgroundDrawable(this);
                if (bgDrawable != null) {
                    // Set proper scaling for background image
                    if (bgDrawable instanceof android.graphics.drawable.BitmapDrawable) {
                        ((android.graphics.drawable.BitmapDrawable) bgDrawable).setTileModeXY(
                            android.graphics.Shader.TileMode.CLAMP, 
                            android.graphics.Shader.TileMode.CLAMP);
                    }
                    parent.setBackground(bgDrawable);
                } else {
                    parent.setBackgroundColor(ThemeManager.getBackgroundColor(this));
                }
            } else {
                // Use dark color for dark mode
                parent.setBackgroundColor(ThemeManager.getBackgroundColor(this));
            }
        }
        
        // Apply to root view
        View rootView = findViewById(android.R.id.content);
        if (rootView != null) {
            if (ThemeManager.THEME_LIGHT.equals(theme)) {
                android.graphics.drawable.Drawable bgDrawable = ThemeManager.getBackgroundDrawable(this);
                if (bgDrawable != null) {
                    rootView.setBackground(bgDrawable);
                } else {
                    rootView.setBackgroundColor(ThemeManager.getBackgroundColor(this));
                }
            } else {
                rootView.setBackgroundColor(ThemeManager.getBackgroundColor(this));
            }
        }
        
        // Apply to menu
        View menuContainer = findViewById(R.id.slide_menu_container);
        if (menuContainer != null) {
            menuContainer.setBackgroundColor(ThemeManager.getCardBackgroundColor(this));
        }
        
        // Refresh adapter to apply theme to posts
        if (postAdapter != null) {
            postAdapter.notifyDataSetChanged();
        }
    }
    
    /**
     * Shows filter and sort dialog
     */
    private void showFilterSortDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("📊 Filter &amp; Sort Posts");
        
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_filter_sort, null);
        builder.setView(dialogView);
        
        android.widget.RadioGroup sortGroup = dialogView.findViewById(R.id.sort_radio_group);
        android.widget.RadioGroup filterGroup = dialogView.findViewById(R.id.filter_radio_group);
        
        // Set current selections
        switch (currentSortOrder) {
            case "newest":
                sortGroup.check(R.id.sort_newest);
                break;
            case "oldest":
                sortGroup.check(R.id.sort_oldest);
                break;
            case "mostLiked":
                sortGroup.check(R.id.sort_most_liked);
                break;
            case "mostComments":
                sortGroup.check(R.id.sort_most_comments);
                break;
        }
        
        switch (currentFilter) {
            case "all":
                filterGroup.check(R.id.filter_all);
                break;
            case "myPosts":
                filterGroup.check(R.id.filter_my_posts);
                break;
            case "likedPosts":
                filterGroup.check(R.id.filter_liked_posts);
                break;
            case "withImages":
                filterGroup.check(R.id.filter_with_images);
                break;
            case "textOnly":
                filterGroup.check(R.id.filter_text_only);
                break;
        }
        
        builder.setPositiveButton("Apply", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // Get selected sort
                int sortId = sortGroup.getCheckedRadioButtonId();
                if (sortId == R.id.sort_newest) {
                    currentSortOrder = "newest";
                } else if (sortId == R.id.sort_oldest) {
                    currentSortOrder = "oldest";
                } else if (sortId == R.id.sort_most_liked) {
                    currentSortOrder = "mostLiked";
                } else if (sortId == R.id.sort_most_comments) {
                    currentSortOrder = "mostComments";
                } else {
                    // Default to newest if nothing selected
                    currentSortOrder = "newest";
                }
                
                // Get selected filter
                int filterId = filterGroup.getCheckedRadioButtonId();
                if (filterId == R.id.filter_all) {
                    currentFilter = "all";
                } else if (filterId == R.id.filter_my_posts) {
                    currentFilter = "myPosts";
                } else if (filterId == R.id.filter_liked_posts) {
                    currentFilter = "likedPosts";
                } else if (filterId == R.id.filter_with_images) {
                    currentFilter = "withImages";
                } else if (filterId == R.id.filter_text_only) {
                    currentFilter = "textOnly";
                } else {
                    // Default to all if nothing selected
                    currentFilter = "all";
                }
                
                applyFilterAndSort();
            }
        });
        
        builder.setNegativeButton("Cancel", null);
        
        android.app.AlertDialog dialog = builder.create();
        dialog.show();
        
        // Style the buttons
        dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.is_red));
        dialog.getButton(android.app.AlertDialog.BUTTON_NEGATIVE).setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.text_secondary));
    }
    
    /**
     * Applies current filter and sort to posts
     */
    private void applyFilterAndSort() {
        List<Post> filtered = new ArrayList<>(allPosts);
        
        // Apply filter
        if ("myPosts".equals(currentFilter)) {
            filtered.removeIf(post -> post.getAuthor() == null || !post.getAuthor().equals(currentUsername));
        } else if ("likedPosts".equals(currentFilter)) {
            // Filter posts that user has liked (use cached liked post IDs)
            List<Post> likedPosts = new ArrayList<>();
            for (Post post : filtered) {
                if (likedPostIds.contains(post.getId())) {
                    likedPosts.add(post);
                }
            }
            filtered = likedPosts;
            // If cache is empty, populate it first
            if (likedPostIds.isEmpty() && !allPosts.isEmpty()) {
                Toast.makeText(this, "Loading liked posts...", Toast.LENGTH_SHORT).show();
                cacheLikedStatusAndFilter();
                return;
            }
        } else if ("withImages".equals(currentFilter)) {
            filtered.removeIf(post -> post.getImageURL() == null || post.getImageURL().isEmpty());
        } else if ("textOnly".equals(currentFilter)) {
            filtered.removeIf(post -> post.getImageURL() != null && !post.getImageURL().isEmpty());
        }
        
        // Apply sort
        if ("newest".equals(currentSortOrder)) {
            // Sort by ID descending to ensure newest posts first
            java.util.Collections.sort(filtered, new java.util.Comparator<Post>() {
                @Override
                public int compare(Post p1, Post p2) {
                    // Higher ID = newer post, so descending order
                    return Long.compare(p2.getId(), p1.getId());
                }
            });
        } else if ("oldest".equals(currentSortOrder)) {
            java.util.Collections.reverse(filtered);
        } else if ("mostLiked".equals(currentSortOrder)) {
            java.util.Collections.sort(filtered, new java.util.Comparator<Post>() {
                @Override
                public int compare(Post p1, Post p2) {
                    return Integer.compare(p2.getLikes(), p1.getLikes());
                }
            });
        } else if ("mostComments".equals(currentSortOrder)) {
            // Sort by comments count (fetch counts)
            sortByCommentsCount(filtered);
            return; // Early return, will update UI in callback
        }
        
        // Update UI
        postsList.clear();
        postsList.addAll(filtered);
        postAdapter.notifyDataSetChanged();
        
        // Update swipe view if in swipe mode - use random post
        if (isSwipeMode && swipeablePostView != null && !filtered.isEmpty()) {
            java.util.Random random = new java.util.Random();
            int randomIndex = random.nextInt(filtered.size());
            // Find the index in allPosts
            Post randomPost = filtered.get(randomIndex);
            currentSwipeIndex = -1;
            for (int i = 0; i < allPosts.size(); i++) {
                if (allPosts.get(i).getId().equals(randomPost.getId())) {
                    currentSwipeIndex = i;
                    break;
                }
            }
            if (currentSwipeIndex < 0) {
                currentSwipeIndex = 0;
            }
            swipeablePostView.showPost(randomPost);
        }
    }
    
    /**
     * Sorts posts by comment count
     */
    private void sortByCommentsCount(List<Post> posts) {
        // Fetch comment counts for all posts
        final int[] completed = {0};
        final java.util.Map<Long, Integer> commentCounts = new java.util.HashMap<>();
        
        for (Post post : posts) {
            String url = SERVER_URL + "/comments/post/" + post.getId();
            JsonArrayRequest request = new JsonArrayRequest(
                    Request.Method.GET,
                    url,
                    null,
                    new Response.Listener<JSONArray>() {
                        @Override
                        public void onResponse(JSONArray response) {
                            synchronized (commentCounts) {
                                commentCounts.put(post.getId(), response.length());
                                completed[0]++;
                                
                                if (completed[0] == posts.size()) {
                                    // All counts fetched, sort and update UI
                                    java.util.Collections.sort(posts, new java.util.Comparator<Post>() {
                                        @Override
                                        public int compare(Post p1, Post p2) {
                                            int count1 = commentCounts.getOrDefault(p1.getId(), 0);
                                            int count2 = commentCounts.getOrDefault(p2.getId(), 0);
                                            return Integer.compare(count2, count1);
                                        }
                                    });
                                    
                                    postsList.clear();
                                    postsList.addAll(posts);
                                    postAdapter.notifyDataSetChanged();
                                    
                                    if (isSwipeMode && swipeablePostView != null && !posts.isEmpty()) {
                                        // Use random post
                                        java.util.Random random = new java.util.Random();
                                        int randomIndex = random.nextInt(posts.size());
                                        Post randomPost = posts.get(randomIndex);
                                        // Find index in allPosts
                                        currentSwipeIndex = -1;
                                        for (int i = 0; i < allPosts.size(); i++) {
                                            if (allPosts.get(i).getId().equals(randomPost.getId())) {
                                                currentSwipeIndex = i;
                                                break;
                                            }
                                        }
                                        if (currentSwipeIndex < 0) {
                                            currentSwipeIndex = 0;
                                        }
                                        swipeablePostView.showPost(randomPost);
                                    }
                                }
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            synchronized (commentCounts) {
                                commentCounts.put(post.getId(), 0);
                                completed[0]++;
                                
                                if (completed[0] == posts.size()) {
                                    // Sort with available counts
                                    java.util.Collections.sort(posts, new java.util.Comparator<Post>() {
                                        @Override
                                        public int compare(Post p1, Post p2) {
                                            int count1 = commentCounts.getOrDefault(p1.getId(), 0);
                                            int count2 = commentCounts.getOrDefault(p2.getId(), 0);
                                            return Integer.compare(count2, count1);
                                        }
                                    });
                                    
                                    postsList.clear();
                                    postsList.addAll(posts);
                                    postAdapter.notifyDataSetChanged();
                                    
                                    if (isSwipeMode && swipeablePostView != null && !posts.isEmpty()) {
                                        // Use random post
                                        java.util.Random random = new java.util.Random();
                                        int randomIndex = random.nextInt(posts.size());
                                        Post randomPost = posts.get(randomIndex);
                                        // Find index in allPosts
                                        currentSwipeIndex = -1;
                                        for (int i = 0; i < allPosts.size(); i++) {
                                            if (allPosts.get(i).getId().equals(randomPost.getId())) {
                                                currentSwipeIndex = i;
                                                break;
                                            }
                                        }
                                        if (currentSwipeIndex < 0) {
                                            currentSwipeIndex = 0;
                                        }
                                        swipeablePostView.showPost(randomPost);
                                    }
                                }
                            }
                        }
                    }
            );
            VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
        }
    }
    
    /**
     * Shows statistics dashboard
     */
    private void showStatisticsDashboard() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("📈 Post Statistics");
        
        // Check if posts are loaded
        if (allPosts == null || allPosts.isEmpty()) {
            builder.setMessage("No posts available to display statistics.");
            builder.setPositiveButton("Close", null);
            builder.show();
            return;
        }

        // Calculate statistics
        int totalPosts = allPosts.size();
        int myPosts = 0;
        int postsWithImages = 0;
        int totalLikes = 0;
        int totalTags = 0;
        java.util.Set<String> uniqueAuthors = new java.util.HashSet<>();
        java.util.Map<String, Integer> tagCounts = new java.util.HashMap<>();
        
        for (Post post : allPosts) {
            if (post.getAuthor() != null && post.getAuthor().equals(currentUsername)) {
                myPosts++;
            }
            if (post.getImageURL() != null && !post.getImageURL().isEmpty()) {
                postsWithImages++;
            }
            totalLikes += post.getLikes();
            if (post.getAuthor() != null) {
                uniqueAuthors.add(post.getAuthor());
            }
            if (post.getTags() != null) {
                totalTags += post.getTags().size();
                for (String tag : post.getTags()) {
                    tagCounts.put(tag, tagCounts.getOrDefault(tag, 0) + 1);
                }
            }
        }
        
        // Find most used tag
        String mostUsedTag = "None";
        int maxTagCount = 0;
        for (java.util.Map.Entry<String, Integer> entry : tagCounts.entrySet()) {
            if (entry.getValue() > maxTagCount) {
                maxTagCount = entry.getValue();
                mostUsedTag = entry.getKey();
            }
        }
        
        // Find post with most likes
        Post mostLikedPost = null;
        int maxLikes = -1;
        for (Post post : allPosts) {
            if (post.getLikes() > maxLikes) {
                maxLikes = post.getLikes();
                mostLikedPost = post;
            }
        }
        
        // Build statistics message
        StringBuilder stats = new StringBuilder();
        stats.append("📊 Feed Overview\n\n");
        stats.append("Total Posts: ").append(totalPosts).append("\n");
        stats.append("Your Posts: ").append(myPosts).append("\n");
        stats.append("Posts with Images: ").append(postsWithImages).append("\n");
        stats.append("Text-Only Posts: ").append(totalPosts - postsWithImages).append("\n\n");
        
        stats.append("❤️ Engagement\n\n");
        stats.append("Total Likes: ").append(totalLikes).append("\n");
        if (totalPosts > 0) {
            stats.append("Avg Likes per Post: ").append(String.format("%.1f", (double) totalLikes / totalPosts)).append("\n");
        }
        if (mostLikedPost != null) {
            stats.append("Most Liked: ").append(mostLikedPost.getLikes()).append(" likes\n");
            String title = mostLikedPost.getTitle();
            if (title != null && !title.isEmpty()) {
                stats.append("  \"").append(title.length() > 30 ? title.substring(0, 30) + "..." : title).append("\"\n");
            }
        }
        stats.append("\n");
        
        stats.append("👥 Community\n\n");
        stats.append("Unique Authors: ").append(uniqueAuthors.size()).append("\n");
        if (totalPosts > 0 && uniqueAuthors.size() > 0) {
            stats.append("Avg Posts per Author: ").append(String.format("%.1f", (double) totalPosts / uniqueAuthors.size())).append("\n");
        }
        stats.append("\n");
        
        stats.append("🏷️ Tags\n\n");
        stats.append("Total Tags Used: ").append(totalTags).append("\n");
        stats.append("Unique Tags: ").append(tagCounts.size()).append("\n");
        if (!mostUsedTag.equals("None")) {
            stats.append("Most Used Tag: #").append(mostUsedTag).append(" (").append(maxTagCount).append(" times)\n");
        }
        
        builder.setMessage(stats.toString());
        builder.setPositiveButton("Close", null);
        builder.show();
    }
    
    /**
     * Submits a report for a post
     */
    public void submitReport(Post post, String reason) {
        if (post == null || reason == null || reason.isEmpty()) {
            Toast.makeText(this, "Invalid report data", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUsername == null || currentUsername.isEmpty()) {
            Toast.makeText(this, "Please log in to report posts", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            JSONObject reportData = new JSONObject();
            reportData.put("thePostId", post.getId());
            reportData.put("reportingUser", currentUsername);
            reportData.put("reportedUser", post.getAuthor() != null ? post.getAuthor() : "");
            reportData.put("reason", reason);

            JsonObjectRequest reportRequest = new JsonObjectRequest(
                    Request.Method.POST,
                    URL_REPORT,
                    reportData,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            Log.d("HomeFeed", "Report submitted: " + response.toString());
                            Toast.makeText(HomeFeedActivity.this, "Report submitted successfully", Toast.LENGTH_SHORT).show();
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            if (handleAuthError(error)) return;
                            String errorDetail = getVolleyErrorDetail(error);
                            Log.e("HomeFeed", "Failed to submit report: " + errorDetail);
                            Toast.makeText(HomeFeedActivity.this, "Failed to submit report: " + errorDetail, Toast.LENGTH_LONG).show();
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

            reportRequest.setRetryPolicy(new DefaultRetryPolicy(
                    10000,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
            ));
            reportRequest.setShouldCache(false);

            VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(reportRequest);
        } catch (JSONException e) {
            Log.e("HomeFeed", "Error creating report request: " + e.getMessage());
            Toast.makeText(this, "Error creating report", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Caches liked status for all posts and then applies filter
     */
    private void cacheLikedStatusAndFilter() {
        if (currentUsername == null || currentUsername.isEmpty() || allPosts.isEmpty()) {
            applyFilterAndSort();
            return;
        }
        
        final int[] completed = {0};
        final int total = allPosts.size();
        likedPostIds.clear();
        
        for (Post post : allPosts) {
            checkIfLiked(post.getId(), new LikeStatusCallback() {
                @Override
                public void onResult(boolean isLiked) {
                    synchronized (likedPostIds) {
                        if (isLiked) {
                            likedPostIds.add(post.getId());
                        }
                        completed[0]++;
                        
                        if (completed[0] == total) {
                            // All checks completed, now apply filter
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    applyFilterAndSort();
                                }
                            });
                        }
                    }
                }
            });
        }
    }
    
    /**
     * Checks if user is admin and opens admin panel
     */
    private void checkAdminAndOpenPanel() {
        if (currentUsername == null || currentUsername.trim().isEmpty()) {
            Toast.makeText(this, "Please log in again", Toast.LENGTH_SHORT).show();
            return;
        }

        final String userTrim = currentUsername.trim();
        String url = SERVER_URL + "/admins";

        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        boolean isAdminUser = false;

                        for (int i = 0; i < response.length(); i++) {
                            try {
                                JSONObject adminObj = response.getJSONObject(i);
                                String adminName = adminObj.optString("username", "");
                                if (adminName != null &&
                                        adminName.trim().equalsIgnoreCase(userTrim)) {
                                    isAdminUser = true;
                                    break;
                                }
                            } catch (JSONException ignored) {}
                        }

                        if (!isAdminUser) {
                            Toast.makeText(
                                    HomeFeedActivity.this,
                                    "Admin access only",
                                    Toast.LENGTH_SHORT
                            ).show();
                        } else {
                            isAdmin = true;
                            getSharedPreferences("auth", MODE_PRIVATE)
                                    .edit()
                                    .putBoolean("isAdmin", true)
                                    .apply();

                            Intent i = new Intent(HomeFeedActivity.this, AdminActivity.class);
                            startActivity(i);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(
                                HomeFeedActivity.this,
                                "Failed to verify admin status",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(req);
    }

    public void CreateListing(Post post){
        if (post == null || post.getId() == null) {
            Toast.makeText(this, "Post ID missing, cannot create listing", Toast.LENGTH_SHORT).show();
            return;
        }

        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);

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
                    String address   = addressInput.getText().toString().trim();
                    String condition = conditionInput.getText().toString().trim();
                    String priceStr  = priceInput.getText().toString().trim();

                    if (address.isEmpty() || priceStr.isEmpty()) {
                        Toast.makeText(this, "Address and price are required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double price;
                    try {
                        price = Double.parseDouble(priceStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid price", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    org.json.JSONObject body = new org.json.JSONObject();
                    try {
                        body.put("postId", post.getId());
                        body.put("address", address);
                        body.put("itemCondition", condition.isEmpty() ? "unspecified" : condition);
                        body.put("sold", false);
                        body.put("price", price);
                    } catch (org.json.JSONException e) {
                        Toast.makeText(this, "Error creating request", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    com.android.volley.toolbox.JsonObjectRequest request =
                            new com.android.volley.toolbox.JsonObjectRequest(
                                    com.android.volley.Request.Method.POST,
                                    URL_MARKET,
                                    body,
                                    response -> {
                                        android.util.Log.d("Marketplace", "Listing created: " + response);
                                        Toast.makeText(this, "Listing created!", Toast.LENGTH_SHORT).show();
                                        fetchPosts();
                                    },
                                    error -> {
                                        if (handleAuthError(error)) return;
                                        String detail = getVolleyErrorDetail(error);
                                        android.util.Log.e("Marketplace", "Failed to create listing: " + detail);
                                        Toast.makeText(this, "Failed to create listing: " + detail,
                                                Toast.LENGTH_LONG).show();
                                    }
                            ) {
                                @Override
                                public java.util.Map<String, String> getHeaders()
                                        throws com.android.volley.AuthFailureError {
                                    java.util.HashMap<String, String> headers = new java.util.HashMap<>();
                                    headers.put("Content-Type", "application/json");
                                    headers.put("Accept", "application/json");
                                    return headers;
                                }
                            };

                    VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
                })
                .setNegativeButton("Cancel", null)
                .show();

    }
}



