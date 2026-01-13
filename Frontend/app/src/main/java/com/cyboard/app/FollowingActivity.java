package com.cyboard.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class FollowingActivity extends AppCompatActivity {

    private static final String SERVER_URL = "http://coms-3090-012.class.las.iastate.edu:8080";

    private RecyclerView followingRecyclerView;
    private FollowingAdapter followingAdapter;
    private final List<Follow> followingList = new ArrayList<>();
    private RequestQueue requestQueue;

    private TextView followingCountTextView;
    private Button backButton;

    private String profileUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_following);

        followingRecyclerView  = findViewById(R.id.following_recycler_view);
        followingCountTextView = findViewById(R.id.following_count_text);
        backButton             = findViewById(R.id.back_button);

        backButton.setOnClickListener(v -> finish());

        profileUsername = getIntent().getStringExtra("PROFILE_USERNAME");
        if (profileUsername == null || profileUsername.length() == 0) {
            profileUsername = "demo_user";
        }

        requestQueue = Volley.newRequestQueue(this);

        followingAdapter = new FollowingAdapter(followingList);
        followingRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        followingRecyclerView.setAdapter(followingAdapter);

        loadFollowingCount();
        loadFollowingList();
    }

    private void loadFollowingList() {
        String url = SERVER_URL + "/follower/following/" + profileUsername;

        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                arr -> {
                    followingList.clear();
                    try {
                        int i = 0;
                        while (i < arr.length()) {
                            JSONObject o = arr.getJSONObject(i);

                            Long id = null;
                            if (o.has("id")) {
                                id = o.optLong("id");
                            }

                            String follower = "";
                            if (o.has("follower")) {
                                follower = o.optString("follower", "");
                            }

                            String following = "";
                            if (o.has("following")) {
                                following = o.optString("following", "");
                            }

                            Boolean accepted = null;
                            if (o.has("accepted")) {
                                accepted = o.optBoolean("accepted");
                            }

                            Follow f = new Follow(id, follower, following, accepted);
                            followingList.add(f);
                            i = i + 1;
                        }
                        followingAdapter.notifyDataSetChanged();
                        followingCountTextView.setText("Following: " + followingList.size());
                    } catch (JSONException e) {
                        Toast.makeText(FollowingActivity.this, "Parse error", Toast.LENGTH_SHORT).show();
                    }
                },
                err -> Toast.makeText(FollowingActivity.this, "Error loading following", Toast.LENGTH_SHORT).show()
        );

        requestQueue.add(req);
    }

    private void loadFollowingCount() {
        String url = SERVER_URL + "/follower/following/" + profileUsername;

        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                arr -> followingCountTextView.setText("Following: " + arr.length()),
                err -> {
                    followingCountTextView.setText("Following: 0");
                    Toast.makeText(FollowingActivity.this, "Error loading count", Toast.LENGTH_SHORT).show();
                }
        );

        requestQueue.add(req);
    }
}