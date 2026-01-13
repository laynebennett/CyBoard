package com.cyboard.app;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class UserPage extends HomeFeedActivity {

    private TextView usernameTextView;
    private TextView handleTextView;
    private TextView postsCount;
    private TextView followersCount;
    private TextView followingCount;
    private Button backButton;
    private Button deleteButton;
    private Button privacyButton;
    private Button messagesButton;
    private Button albumsButton;
    private View followersBtn;
    private View followingBtn;
    private String currentUsername;
    private String profileUsername;
    private String loggedInUsername;
    private String userID;
    private RequestQueue requestQueue;
    private Boolean isPrivate = false;
    private boolean isOwnProfile = false;
    private static final String SERVER_URL = "http://coms-3090-012.class.las.iastate.edu:8080";

    private RecyclerView postsRecyclerView;
    private PostAdapter postAdapter;
    private final List<Post> userPosts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.user_account);

        profileUsername = getIntent().getStringExtra("USERNAME");
        userID = getIntent().getStringExtra("id");

        SharedPreferences authPrefs = getSharedPreferences("auth", MODE_PRIVATE);
        loggedInUsername = authPrefs.getString("username", null);

        if (profileUsername != null && loggedInUsername != null) {
            isOwnProfile = profileUsername.equals(loggedInUsername);
        }

        currentUsername = profileUsername;

        requestQueue = Volley.newRequestQueue(this);
        usernameTextView = findViewById(R.id.profile_username_txt);
        handleTextView = findViewById(R.id.profile_handle_txt);
        backButton = findViewById(R.id.profile_pp_btn);
        albumsButton = findViewById(R.id.Albums_btn);
        followersBtn = findViewById(R.id.btn_followers);
        followingBtn = findViewById(R.id.btn_following);
        privacyButton = findViewById(R.id.profile_privacy_btn);
        messagesButton = findViewById(R.id.profile_messages_btn);
        postsCount = findViewById(R.id.profile_pins_count);
        followersCount = findViewById(R.id.profile_followers_count);
        followingCount = findViewById(R.id.profile_following_count);

        postsRecyclerView = findViewById(R.id.profile_posts_recycler);
        if (postsRecyclerView != null) {
            postsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            postAdapter = new PostAdapter(userPosts, this);
            postsRecyclerView.setAdapter(postAdapter);
        }

        if (profileUsername != null && !profileUsername.isEmpty()) {
            usernameTextView.setText(profileUsername);
            if (handleTextView != null) {
                handleTextView.setText("@" + profileUsername + "\n");
            }
            fetchUserProfile(profileUsername);
            loadFollowerCount();
            loadFollowingCount();
        } else {
            usernameTextView.setText("Profile");
            if (handleTextView != null) {
                handleTextView.setText("");
            }
            Toast.makeText(getApplicationContext(), "No username provided", Toast.LENGTH_SHORT).show();
        }

        messagesButton.setOnClickListener(v -> {
            Intent i = new Intent(UserPage.this, DmActivity.class);
            i.putExtra("USERNAME", currentUsername);
            startActivity(i);
        });

        if (albumsButton != null) {
            if (isOwnProfile) {
                albumsButton.setOnClickListener(v -> {
                    Intent i = new Intent(UserPage.this, SavedAlbumsActivity.class);
                    i.putExtra("USERNAME", currentUsername);
                    startActivity(i);
                });
            } else {
                albumsButton.setVisibility(View.GONE);
            }
        }

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(UserPage.this, HomeFeedActivity.class);
                if (loggedInUsername != null) {
                    intent.putExtra("USERNAME", loggedInUsername);
                }
                startActivity(intent);
                finish();
            }
        });

        followersBtn.setOnClickListener(v -> {
            Intent intent = new Intent(UserPage.this, FollowersActivity.class);
            intent.putExtra("PROFILE_USERNAME", currentUsername);
            intent.putExtra("USERNAME", loggedInUsername != null ? loggedInUsername : currentUsername);
            startActivity(intent);
        });

        followingBtn.setOnClickListener(v -> {
            Intent intent = new Intent(UserPage.this, FollowingActivity.class);
            intent.putExtra("PROFILE_USERNAME", currentUsername);
            startActivity(intent);
        });

        if (privacyButton != null) {
            if (isOwnProfile) {
                privacyButton.setOnClickListener(v -> {
                    if (isPrivate == null) return;
                    setPrivacy(!isPrivate);
                });
                loadPrivacy();
            } else {
                privacyButton.setVisibility(View.GONE);
            }
        }

        SearchToggleHelper.attach(this);
    }

    private void setPrivacy(boolean makePrivate) {
        if (privacyButton != null) privacyButton.setEnabled(false);
        try {
            JSONObject body = new JSONObject();
            body.put("isPrivate", makePrivate);
            String url = SERVER_URL + "/users/username/" + currentUsername;
            JsonObjectRequest req = new JsonObjectRequest(
                    Request.Method.PUT, url, body,
                    response -> {
                        isPrivate = response.optBoolean("isPrivate", makePrivate);
                        updatePrivacyButtonUi();
                        Toast.makeText(getApplicationContext(),
                                isPrivate ? "Account set to Private" : "Account set to Public",
                                Toast.LENGTH_SHORT).show();
                    },
                    error -> {
                        if (privacyButton != null) privacyButton.setEnabled(true);
                        Toast.makeText(getApplicationContext(),
                                "Privacy update failed ",
                                Toast.LENGTH_LONG).show();
                    }
            );
            requestQueue.add(req);
        } catch (Exception e) {
            if (privacyButton != null) privacyButton.setEnabled(true);
            Toast.makeText(getApplicationContext(),
                    "Error building request: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void loadPrivacy() {
        String url = SERVER_URL + "/users/username/" + currentUsername;
        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    isPrivate = response.optBoolean("isPrivate", false);
                    updatePrivacyButtonUi();
                },
                error -> {
                    isPrivate = null;
                    updatePrivacyButtonUi();
                    Toast.makeText(getApplicationContext(),
                            "Failed to load privacy ",
                            Toast.LENGTH_SHORT).show();
                }
        );
        requestQueue.add(req);
    }

    private void updatePrivacyButtonUi() {
        if (privacyButton == null) return;
        if (isPrivate == null) {
            privacyButton.setText("Privacy");
            privacyButton.setEnabled(false);
        } else {
            if (isPrivate) {
                privacyButton.setText("Make Public");
            } else {
                privacyButton.setText("Make Private");
            }
            privacyButton.setEnabled(true);
        }
    }

    private void deleteUser(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            Toast.makeText(getApplicationContext(), "Missing user id", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = SERVER_URL + "/users/" + userId;

        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,
                response -> {
                    String msg = "Account deleted";
                    Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(UserPage.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                },
                error -> {
                    String msg = (error != null && error.getMessage() != null)
                            ? error.getMessage()
                            : "Delete failed";
                    Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_LONG).show();
                }

        );

        requestQueue.add(req);
    }

    private void fetchUserProfile(String username) {
        String url = SERVER_URL + "/post/username/" + username;
        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    userPosts.clear();
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject wrapper = response.getJSONObject(i);
                            Post p = getPost(wrapper);
                            if (p != null) {
                                userPosts.add(p);
                            }
                        }
                        if (postAdapter != null) {
                            postAdapter.notifyDataSetChanged();
                        }
                        if (postsCount != null) {
                            postsCount.setText(String.valueOf(userPosts.size()));
                        }

                        if (userPosts.isEmpty()) {
                            Toast.makeText(getApplicationContext(),
                                    "No posts for this user",
                                    Toast.LENGTH_SHORT).show();
                        }

                    } catch (JSONException e) {
                        Toast.makeText(getApplicationContext(),
                                "Error parsing user posts: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    String msg = (error != null && error.getMessage() != null)
                            ? error.getMessage()
                            : "Failed to load profile";
                    Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_LONG).show();
                }
        );

        requestQueue.add(req);
    }

    private Post getPost(JSONObject wrapper) throws JSONException {
        JSONObject o = wrapper;
        if (wrapper.has("post") && !wrapper.isNull("post")) {
            o = wrapper.getJSONObject("post");
        }
        Long id = o.has("id") ? o.optLong("id") : null;
        String title = o.optString("title", "");
        String content = o.optString("content", "");
        String imageUrl = o.optString("imageURL",
                o.optString("imageUrl", null));
        String classification = o.optString("classification", "");

        String author = "";
        if (o.has("author") && !o.isNull("author")) {
            author = o.optString("author", "");
        } else if (o.has("username") && !o.isNull("username")) {
            author = o.optString("username", "");
        } else if (o.has("user") && !o.isNull("user")) {
            JSONObject userObj = o.optJSONObject("user");
            if (userObj != null) {
                author = userObj.optString("username",
                        userObj.optString("name", ""));
            }
        }

        int likes = o.optInt("likes", 0);

        Long postUserId = null;
        if (o.has("user") && !o.isNull("user")) {
            JSONObject userObj = o.optJSONObject("user");
            if (userObj != null && userObj.has("id")) {
                postUserId = userObj.optLong("id");
            }
        }
        return new Post(id, title, content, imageUrl, classification, author, likes, postUserId);
    }

    private void loadFollowerCount() {
        if (followersCount == null ||
                currentUsername == null || currentUsername.isEmpty()) {
            return;
        }
        String url = SERVER_URL + "/follower/follower/" + currentUsername;
        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    followersCount.setText(String.valueOf(response.length()));
                },
                error -> {
                    followersCount.setText("0");
                    Toast.makeText(this,
                            "Failed to load follower count",
                            Toast.LENGTH_SHORT).show();
                }
        );

        requestQueue.add(req);
    }

    private void loadFollowingCount() {
        if (followingCount == null || currentUsername == null
                || currentUsername.isEmpty()) {
            return;
        }
        String url = SERVER_URL + "/follower/following/" + currentUsername;
        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    followingCount.setText(String.valueOf(response.length()));
                },
                error -> {
                    followingCount.setText("0");
                    Toast.makeText(this, "Failed to load following count",
                            Toast.LENGTH_SHORT).show();
                }
        );
        requestQueue.add(req);

    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentUsername != null && !currentUsername.isEmpty()) {
            fetchUserProfile(currentUsername);
            loadFollowerCount();
            loadFollowingCount();
        }

    }

    @Override
    public void toggleLike(Long postId, HomeFeedActivity.LikeCallback callback) {
        HomeFeedActivity.LikeCallback wrapped = new HomeFeedActivity.LikeCallback() {
            @Override
            public void onSuccess() {
                if (callback != null) {
                    callback.onSuccess();
                }
                if (currentUsername != null && !currentUsername.isEmpty()) {
                    fetchUserProfile(currentUsername);
                }

            }
            @Override
            public void onError() {
                if (callback != null) {
                    callback.onError();
                }
            }

        };
        super.toggleLike(postId, wrapped);
    }
}
