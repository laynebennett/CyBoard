package com.cyboard.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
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

/**
 * Activity that displays and manages the user's saved albums.
 *
 */
public class SavedAlbumsActivity extends AppCompatActivity implements AlbumAdapter.OnAlbumActionListener {

    /**
     * Base URL of the backend server.
     */
    private static final String SERVER_URL =
            "http://coms-3090-012.class.las.iastate.edu:8080";

    /**
     * RecyclerView that shows the list of albums.
     */
    private RecyclerView albumsRecycler;
    /**
     * Adapter used to bind albums to the RecyclerView.
     */
    private AlbumAdapter albumAdapter;
    /**
     * List of albums currently displayed.
     */
    private final List<Album> albumList = new ArrayList<>();
    /**
     * Button for creating a new album.
     */
    private Button createAlbumBtn;
    /**
     * Button to go back to the previous screen.
     */
    private Button backButton;
    /**
     * Input field for the new album name.
     */
    private EditText newAlbumNameInput;
    /**
     * Header title text view.
     */
    private TextView headerTitle;
    /**
     * Volley request queue for network calls.
     */
    private RequestQueue requestQueue;
    /**
     * Username of the current user.
     */
    private String currentUsername;

    /**
     * Sets up the UI, loads the albums, and attaches buttons.
     *  @param savedInstanceState saved state bundle, or {@code null} if none
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_albums);

        currentUsername = getIntent().getStringExtra("USERNAME");
        if (currentUsername == null || currentUsername.isEmpty()) {
            currentUsername = "Guest";
        }

        requestQueue = Volley.newRequestQueue(this);

        albumsRecycler = findViewById(R.id.albums_recycler_view);
        createAlbumBtn = findViewById(R.id.create_album_btn);
        backButton = findViewById(R.id.back_button);
        newAlbumNameInput = findViewById(R.id.new_album_name_input);
        headerTitle = findViewById(R.id.header_title);

        if (headerTitle != null) {
            headerTitle.setText("Saved Albums");
        }

        albumsRecycler.setLayoutManager(new LinearLayoutManager(this));
        albumAdapter = new AlbumAdapter(albumList, this);
        albumsRecycler.setAdapter(albumAdapter);

        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }

        if (createAlbumBtn != null) {
            createAlbumBtn.setOnClickListener(v -> {
                String name = "";
                if (newAlbumNameInput != null) {
                    name = newAlbumNameInput.getText().toString().trim();
                }
                if (name.isEmpty()) {
                    Toast.makeText(this, "Enter album name", Toast.LENGTH_SHORT).show();
                    return;
                }
                createAlbum(name);
            });
        }

        loadUserAlbums();
    }

    /**
     * Loads the current user's saved albums from the server
     * and updates the list.
     */
    private void loadUserAlbums() {
        String url = SERVER_URL + "/shared-albums/user/" + currentUsername;

        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    albumList.clear();
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject o = response.getJSONObject(i);

                            Long id = o.has("id") ? o.optLong("id") : null;
                            String name = o.optString("name", "");
                            String owner = "";

                            if (o.has("ownerUsername")) {
                                owner = o.optString("ownerUsername", "");
                            } else if (o.has("owner") && !o.isNull("owner")) {
                                JSONObject ownerObj = o.optJSONObject("owner");
                                if (ownerObj != null) {
                                    owner = ownerObj.optString("username", "");
                                }
                            }
                            Album album = new Album(id, name, owner);
                            albumList.add(album);
                            loadAlbumPostCount(album);

                        }
                        albumAdapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        Toast.makeText(this, "Error parsing albums", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Failed to load albums", Toast.LENGTH_SHORT).show()
        );

        requestQueue.add(req);
    }

    /**
     * Creates a new album on the server for the current user.
     * @param name the name of the new album
     */
    private void createAlbum(String name) {
        try {
            JSONObject body = new JSONObject();
            body.put("name", name);
            body.put("ownerUsername", currentUsername);

            String url = SERVER_URL + "/shared-albums/username/" + currentUsername;

            JsonObjectRequest req = new JsonObjectRequest(
                    Request.Method.POST,
                    url,
                    body,
                    response -> {
                        Toast.makeText(this, "Album created", Toast.LENGTH_SHORT).show();
                        if (newAlbumNameInput != null) {
                            newAlbumNameInput.setText("");
                        }
                        loadUserAlbums();
                    },
                    error -> Toast.makeText(this, "Failed to create album", Toast.LENGTH_SHORT).show()
            );

            requestQueue.add(req);
        } catch (JSONException e) {
            Toast.makeText(this, "Error building request", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Deletes the given album on the server and removes it from the list.
     * @param album the album to delete
     */
    private void deleteAlbum(Album album) {
        if (album == null || album.getId() == null) {
            Toast.makeText(this, "Invalid album", Toast.LENGTH_SHORT).show();
            return;
        }
        final int index = albumList.indexOf(album);
        String url = SERVER_URL + "/shared-albums/" + album.getId();
        StringRequest req = new StringRequest(
                Request.Method.DELETE,
                url,
                response -> {
                    Toast.makeText(this, "Album deleted", Toast.LENGTH_SHORT).show();
                    if (index >= 0 && index < albumList.size()) {
                        albumList.remove(index);
                        albumAdapter.notifyItemRemoved(index);
                    } else {
                        loadUserAlbums();
                    }
                },
                error -> {
                    Toast.makeText(this, "Failed to delete album", Toast.LENGTH_SHORT).show();
                }
        );

        requestQueue.add(req);
    }

    /**
     * Renames the given album on the server and updates the UI.
     * @param album   the album to rename
     * @param newName the new name for the album
     */
    private void updateAlbumName(Album album, String newName) {
        if (album == null || album.getId() == null) {
            Toast.makeText(this, "Invalid album", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            JSONObject body = new JSONObject();
            body.put("name", newName);

            String url = SERVER_URL + "/shared-albums/" + album.getId();
            int index = albumList.indexOf(album);

            JsonObjectRequest req = new JsonObjectRequest(
                    Request.Method.PUT,
                    url,
                    body,
                    response -> {
                        album.setName(newName);
                        if (index >= 0) {
                            albumAdapter.notifyItemChanged(index);
                        } else {
                            albumAdapter.notifyDataSetChanged();
                        }
                        Toast.makeText(this, "Album renamed", Toast.LENGTH_SHORT).show();
                    },
                    error -> Toast.makeText(this, "Failed to rename album", Toast.LENGTH_SHORT).show()
            );

            requestQueue.add(req);
        } catch (JSONException e) {
            Toast.makeText(this, "Error building request", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Called when an album is clicked in the list, allows user to enter album.
     * @param album the clicked on
     */
    @Override
    public void onAlbumClicked(Album album) {

        Intent intent = new Intent(this, AlbumPostActivity.class);
        intent.putExtra("ALBUM_ID", album.getId());
        intent.putExtra("USERNAME", currentUsername);
        startActivity(intent);
    }

    /**
     * Called when the delete action is chosen for an album, brings pop-up for deleting album.
     * @param album you are deleting
     */
    @Override
    public void onAlbumDelete(Album album) {
        new AlertDialog.Builder(this)
                .setTitle("Delete album?")
                .setMessage("This will remove the album, you can not undo this")
                .setPositiveButton("Delete", (dialog, which) -> deleteAlbum(album))
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Called when the rename action is chosen for an album, shows a pop-up to enter a new name and updates the album.
     * @param album being renamed
     */
    @Override
    public void onAlbumRenameClicked(Album album) {
        final EditText input = new EditText(this);
        input.setText(album.getName());
        input.setSelection(input.getText().length());
        input.setSingleLine(true);

        new AlertDialog.Builder(this)
                .setTitle("Rename album")
                .setMessage("Enter a new name for this album.")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    updateAlbumName(album, newName);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    private void loadAlbumPostCount(Album album){
        if(album == null || album.getId() == null){
            return;
        }
        String url = SERVER_URL + "/shared-albums/" + album.getId() + "/posts";
        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    album.setPostCount(response.length());
                    albumAdapter.notifyDataSetChanged();
                },
                error -> {
                    return;
                }
        );
        requestQueue.add(req);
    }
}