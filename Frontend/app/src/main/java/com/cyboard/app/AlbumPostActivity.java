package com.cyboard.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.app.AlertDialog;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.VolleyError;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class AlbumPostActivity extends HomeFeedActivity {

    private static final String SERVER_URL =
            "http://coms-3090-012.class.las.iastate.edu:8080";

    private long albumId = -1L;
    private String albumName;
    private String currentUsername;

    private RecyclerView postsRecyclerView;
    private PostAdapter postAdapter;
    private final List<Post> posts = new ArrayList<>();
    private TextView headerTitle;
    private Button backButton;

    private RequestQueue requestQueue;

    @Override
    public void savePost(Long postId) {
        if (postId == null || albumId <= 0L) {
            Toast.makeText(this, "Invalid album/post", Toast.LENGTH_SHORT).show();
            return;

        }
        new AlertDialog.Builder(this)
                .setTitle("Remove from album?")
                .setMessage("Do you want to remove this post from this album?")
                .setPositiveButton("Remove", (dialog, which) -> removePostFromAlbum(postId))
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_album_posts);

        albumId = getIntent().getLongExtra("ALBUM_ID", -1L);
        albumName = getIntent().getStringExtra("ALBUM_NAME");
        currentUsername = getIntent().getStringExtra("USERNAME");

        if (albumId <= 0L) {
            Toast.makeText(this, "Invalid album", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        requestQueue = Volley.newRequestQueue(this);

        postsRecyclerView = findViewById(R.id.album_posts_recycler_view);
        headerTitle = findViewById(R.id.header_title);
        backButton = findViewById(R.id.back_button);

        if (headerTitle != null) {
            if (albumName != null && !albumName.isEmpty()) {
                headerTitle.setText("Album: " + albumName);
            } else {
                headerTitle.setText("Album #" + albumId);
            }
        }

        postsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        postAdapter = new PostAdapter(posts, this);
        postsRecyclerView.setAdapter(postAdapter);

        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }

        loadAlbumPosts();
    }

    private void loadAlbumPosts() {
        String url = SERVER_URL + "/shared-albums/" + albumId + "/posts";

        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    posts.clear();
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject wrapper = response.getJSONObject(i);
                            Post p = getPost(wrapper);
                            if (p != null) {
                                posts.add(p);
                            }
                        }
                        postAdapter.notifyDataSetChanged();

                        if (posts.isEmpty()) {
                            Toast.makeText(this, "No posts in this album", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this,
                                "Error parsing album posts: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    String msg = "Failed to load album posts";
                    if (error.networkResponse != null) {
                        msg += " [code=" + error.networkResponse.statusCode + "]";
                        try {
                            msg += " body=" + new String(error.networkResponse.data);
                        } catch (Exception ignored) {
                        }
                    }
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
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

        Long userId = null;
        if (o.has("user") && !o.isNull("user")) {
            JSONObject userObj = o.optJSONObject("user");
            if (userObj != null && userObj.has("id")) {
                userId = userObj.optLong("id");
            }
        }
        return new Post(id, title, content, imageUrl, classification, author, likes, userId);
    }
    @Override
    public void toggleLike(Long postId, HomeFeedActivity.LikeCallback callback) {
        HomeFeedActivity.LikeCallback wrapped = new HomeFeedActivity.LikeCallback() {
            @Override
            public void onSuccess() {
                if (callback != null) {
                    callback.onSuccess();
                }
               loadAlbumPosts();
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

    private void removePostFromAlbum(Long postId){
        String url = SERVER_URL + "/shared-albums/" + albumId + "/posts/" + postId;
        StringRequest req = new StringRequest(
                Request.Method.DELETE,
                url,
                response -> {
                    Toast.makeText(this, "Post removed from album", Toast.LENGTH_SHORT).show();
                    loadAlbumPosts();
                },
                error -> {
                    Toast.makeText(this, "Failed to remove post", Toast.LENGTH_SHORT).show();
                }
        );
        requestQueue.add(req);
    }

}