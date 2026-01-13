package com.cyboard.app;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class FollowersActivity extends AppCompatActivity {

    private static final String SERVER_URL = "http://coms-3090-012.class.las.iastate.edu:8080";

    private RecyclerView followersRecyclerView;
    private FollowersAdapter followersAdapter;
    private final List<Follow> followersList = new ArrayList<>();
    private RequestQueue requestQueue;

    private TextView followerCountTextView;
    private Button followButton;
    private Button backButton;

    private String profileUsername;
    private String currentUsername;

    private Long   selfFollowRowId = null;
    private Boolean selfFollowAccepted = null; // true=accepted, false=pending, null=none

    private boolean isOwner = false; // currentUsername == profileUsername

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_followers);

        followersRecyclerView = findViewById(R.id.followers_recycler_view);
        followerCountTextView = findViewById(R.id.follower_count_text);
        followButton          = findViewById(R.id.follow_button);
        backButton            = findViewById(R.id.back_button);

        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }

        profileUsername = getIntent().getStringExtra("PROFILE_USERNAME");
        currentUsername = getIntent().getStringExtra("USERNAME");
        if (currentUsername == null || currentUsername.length() == 0) {
            currentUsername = "demo_user";
        }
        if (profileUsername == null || profileUsername.length() == 0) {
            profileUsername = currentUsername;
        }

        isOwner = currentUsername.equals(profileUsername);

        requestQueue = Volley.newRequestQueue(this);

        followersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        followersAdapter = new FollowersAdapter(followersList, isOwner, this);
        followersRecyclerView.setAdapter(followersAdapter);

        if (followButton != null) {
            followButton.setOnClickListener(v -> onFollowButtonClicked());
        }

        updateFollowButtonUi();
        loadFollowersList();
    }

    public void  loadFollowerCount(){

    }

    private void updateFollowButtonUi() {
        if (followButton == null) {
            return;
        }

        if (isOwner) {
            followButton.setText("You cant follow yourself");
            followButton.setEnabled(false);
            return;
        }

        if (selfFollowRowId == null) {
            followButton.setText("✓ Follow");
            followButton.setEnabled(true);
            return;
        }

        if (selfFollowAccepted != null && selfFollowAccepted) {
            followButton.setText("✅ Following");
            followButton.setEnabled(true);
            return;
        }

        followButton.setText("⏳ Pending");
        followButton.setEnabled(true);
    }

    private void onFollowButtonClicked() {
        if (isOwner) {
            return;
        }

        if (selfFollowRowId == null) {
            createFollowRequest();
            return;
        }

        deleteFollow(selfFollowRowId);
    }

    private void createFollowRequest() {
        followButton.setEnabled(false);

        JSONObject body = new JSONObject();
        try {
            body.put("follower", currentUsername);
            body.put("following", profileUsername);
        } catch (JSONException e) {
            followButton.setEnabled(true);
            Toast.makeText(this, "Build error", Toast.LENGTH_SHORT).show();
            return;
        }

        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.POST,
                SERVER_URL + "/follower",
                body,
                response -> {
                    loadFollowersList();
                },
                error -> {
                    followButton.setEnabled(true);
                    Toast.makeText(this, "Follow request failed", Toast.LENGTH_SHORT).show();
                }
        );

        requestQueue.add(req);
    }

    private void loadFollowersList() {
        String url = SERVER_URL + "/follower/follower/" + profileUsername;

        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                arr -> {
                    followersList.clear();

                    selfFollowRowId = null;
                    selfFollowAccepted = null;

                    try {
                        int i = 0;
                        while (i < arr.length()) {
                            JSONObject o = arr.getJSONObject(i);

                            Long id = null;
                            if (o.has("id")) {
                                id = o.optLong("id");
                            }

                            String follower = o.optString("follower", "");
                            String following = o.optString("following", "");
                            Boolean accepted = null;
                            if (o.has("accepted")) {
                                accepted = o.optBoolean("accepted");
                            }

                            Follow f = new Follow(id, follower, following, accepted);
                            followersList.add(f);

                            if (follower.equals(currentUsername) && following.equals(profileUsername)) {
                                selfFollowRowId = id;
                                selfFollowAccepted = accepted;
                            }
                            i = i + 1;
                        }

                        followersAdapter.notifyDataSetChanged();
                        followerCountTextView.setText("Followers: " + followersList.size());
                        updateFollowButtonUi();
                    } catch (JSONException e) {
                        Toast.makeText(FollowersActivity.this, "Parse error", Toast.LENGTH_SHORT).show();
                    }
                },
                err -> {
                    Toast.makeText(FollowersActivity.this, "Load followers failed", Toast.LENGTH_SHORT).show();
                }
        );

        requestQueue.add(req);
    }

    public void acceptFollow(Long followId) {
        if (!isOwner) {
            Toast.makeText(this, "You dont own this profile", Toast.LENGTH_SHORT).show();
            return;
        }
        if (followId == null) {
            return;
        }

        JSONObject body = new JSONObject();
        try {
            body.put("accepted", true);
        } catch (JSONException e) {
            Toast.makeText(this, "Build error", Toast.LENGTH_SHORT).show();
            return;
        }

        JsonObjectRequest put = new JsonObjectRequest(
                Request.Method.PUT,
                SERVER_URL + "/follower/accepted/" + followId,
                body,
                res -> {
                    loadFollowersList();
                },
                err -> {
                    Toast.makeText(this, "Accept failed", Toast.LENGTH_SHORT).show();
                }
        );
        requestQueue.add(put);
    }

    public void denyFollow(Long followId) {
        if (!isOwner) {
            Toast.makeText(this, "You Dont OWN this profile", Toast.LENGTH_SHORT).show();
            return;
        }
        if (followId == null) {
            return;
        }

        JSONObject body = new JSONObject();
        try {
            body.put("accepted", false);
        } catch (JSONException e) {
            Toast.makeText(this, "Build error", Toast.LENGTH_SHORT).show();
            return;
        }

        JsonObjectRequest put = new JsonObjectRequest(
                Request.Method.PUT,
                SERVER_URL + "/follower/accepted/" + followId,
                body,
                res -> {
                    loadFollowersList();
                },
                err -> {
                    Toast.makeText(this, "Deny failed", Toast.LENGTH_SHORT).show();
                }
        );
        requestQueue.add(put);
    }

    public void removeFollower(Long followId) {
        if (!isOwner) {
            Toast.makeText(this, "You cant remove followers", Toast.LENGTH_SHORT).show();
            return;
        }
        deleteFollow(followId);
    }

    private void deleteFollow(Long followId) {
        if (followId == null) {
            return;
        }

        String url = SERVER_URL + "/follower/" + followId;

        StringRequest del = new StringRequest(
                Request.Method.DELETE,
                url,
                res -> {
                    loadFollowersList();
                },
                err -> {
                    Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
                    updateFollowButtonUi();
                }
        );

        requestQueue.add(del);
    }
}