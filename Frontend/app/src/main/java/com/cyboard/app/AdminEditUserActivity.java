package com.cyboard.app;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;

public class AdminEditUserActivity extends AppCompatActivity {
    private Button backButton;
    private EditText searchInput;
    private Button searchButton;
    private TextView statusText;
    private LinearLayout userDetailsContainer;
    private TextView usernameText;
    private TextView userIdText;
    private TextView userRoleText;
    private Button deleteUserButton;
    private Button editUsernameButton;
    private Button makeAdminButton;
    private Long selectedUserId = null;
    private String selectedUsername = null;
    private String selectedRole = null;
    private static final String SERVER_URL = "http://coms-3090-012.class.las.iastate.edu:8080";
    private RequestQueue requestQueue;
    private JSONObject selectedUserJson = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_user_admin);

        backButton = findViewById(R.id.admin_user_back_button);
        searchInput = findViewById(R.id.admin_user_search_input);
        searchButton = findViewById(R.id.admin_user_search_button);
        statusText = findViewById(R.id.admin_user_status_text);
        userDetailsContainer = findViewById(R.id.admin_user_details_container);
        usernameText = findViewById(R.id.admin_user_username);
        userIdText = findViewById(R.id.admin_user_id);
        userRoleText = findViewById(R.id.admin_user_role);
        deleteUserButton = findViewById(R.id.admin_delete_user_button);
        editUsernameButton = findViewById(R.id.admin_edit_username_button);
        makeAdminButton = findViewById(R.id.admin_user_make_admin_button);

        //Hiding user info when null to avoid weird placeholders
        userDetailsContainer.setVisibility(View.GONE);
        statusText.setVisibility(View.GONE);
        requestQueue = VolleySingleton.getInstance(getApplicationContext()).getRequestQueue();

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        searchButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Search();
            }
        });

        deleteUserButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DeleteUser();
            }
        });

        makeAdminButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MakeAdmin();
            }
        });

        editUsernameButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                EditUsername();
            }
        });

    }

    private void MakeAdmin() {
        if (selectedUsername == null || selectedUsername.trim().isEmpty()) {
            Toast.makeText(getApplicationContext(), "Search for a user first", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this).setTitle("Make Admin").setMessage("Make \"" + selectedUsername + "\" an admin?")
                .setPositiveButton("Make Admin", (dialog, which) ->{
                    makeUserAdmin();
                }).setNegativeButton("Cancel", null).show();
    }

    private void EditUsername() {
        if (selectedUserId == null) {
            Toast.makeText(this, "Search first", Toast.LENGTH_SHORT).show();
            return;
        }
        final EditText input = new EditText(this);
        if (selectedUsername != null && !selectedUsername.trim().isEmpty()) {
            input.setText(selectedUsername);
            input.setSelection(selectedUsername.length());
        }
        input.setHint("New username");
        new AlertDialog.Builder(this).setTitle("Edit Username").setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newUsername = input.getText().toString().trim();

                    if (newUsername.isEmpty()) {
                        Toast.makeText(getApplicationContext(), "Username cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (selectedUsername != null && selectedUsername.equals(newUsername)) {
                        Toast.makeText(getApplicationContext(), "Username unchanged", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    updateUsername(newUsername);
                }).setNegativeButton("Cancel", null).show();
    }

    private void DeleteUser() {
        if (selectedUserId == null) {
            Toast.makeText(this, "Search first", Toast.LENGTH_SHORT).show();
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        String displayName = (selectedUsername != null && !selectedUsername.trim().isEmpty())
                ? selectedUsername
                : "this user";


        builder.setTitle("Delete User").setMessage("Are you sure you want to delete "  + displayName + "? " + "This cannot be undone.")
                .setPositiveButton("Delete", (dialogInterface, i) -> {
                            String url = SERVER_URL + "/users/" + selectedUserId;
                    JsonObjectRequest req = new JsonObjectRequest(
                            Request.Method.DELETE,
                            url,
                            null,
                            response -> {
                                Toast.makeText(
                                        getApplicationContext(),
                                        "User deleted",
                                        Toast.LENGTH_SHORT
                                ).show();
                                selectedUserId = null;
                                selectedUsername = null;
                                selectedRole = null;
                                selectedUserJson = null;

                                userDetailsContainer.setVisibility(View.GONE);
                                statusText.setVisibility(View.VISIBLE);
                                statusText.setText("User deleted");

                                },
                                error -> {
                                    String msg = "Delete failed";
                                    if (error != null && error.getMessage() != null) {
                                        msg = error.getMessage();
                                    }
                                    Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_LONG).show();
                                }
                        );
                        requestQueue.add(req);
                }).setNegativeButton("Cancel", null).show();



    }

    private void Search() {
        String search = searchInput.getText().toString().trim();
        if(search.isEmpty()){
            Toast.makeText(this, "Enter a username", Toast.LENGTH_SHORT).show();
            return;
        }
        String url = SERVER_URL + "/users/username/" + search;
        statusText.setVisibility(View.VISIBLE);
        statusText.setText("Searching...");

        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    searchUsername(response, search);
                    fetchAdminStatus(selectedUsername);
                },
                    error -> {
                        selectedUsername = null;
                        selectedUserId = null;
                        selectedRole = null;
                        userDetailsContainer.setVisibility(View.GONE);
                        statusText.setVisibility(View.VISIBLE);
                        statusText.setText("User not found");
                    }
        );
        requestQueue.add(req);
    }

    private void searchUsername(JSONObject response, String searchedUser){
        selectedUserJson = response;
        selectedUsername = response.optString(
                "username",
                searchedUser !=null ? searchedUser : ""
        );

        long id = response.optLong("id", -1);
        selectedUserId = (id > 0) ? id : null;
        selectedRole = "USER";
        userDetailsContainer.setVisibility(View.VISIBLE);
        usernameText.setText("Username: " + selectedUsername);
        userIdText.setText("ID: " + (selectedUserId != null ? selectedUserId : "N/A"));
        userRoleText.setText("Role: " + selectedRole);

        searchInput.setText(selectedUsername);

        statusText.setVisibility(View.VISIBLE);
        statusText.setText("User found");
    }

    private void updateUsername(String newUsername){
        if (selectedUserId == null) {
            Toast.makeText(this, "No user selected", Toast.LENGTH_SHORT).show();
            return;
        }
        String url = SERVER_URL + "/users/" + selectedUserId;

        try{
            JSONObject body;
            if (selectedUserJson != null) {
                body = new JSONObject(selectedUserJson.toString());
            } else {
                body = new JSONObject();
                body.put("id", selectedUserId);
            }
            body.put("username", newUsername);

            JsonObjectRequest req = new JsonObjectRequest(
                    Request.Method.PUT,
                    url,
                    body,
                    response -> {
                        if (response != null) {
                            selectedUserJson = response;
                        } else {
                            selectedUserJson = body;
                        }
                        selectedUserId = selectedUserJson.optLong("id", selectedUserId);
                        selectedUsername = selectedUserJson.optString("username", newUsername);
                        //UI
                        usernameText.setText("Username: " + selectedUsername);
                        userIdText.setText("ID: " + selectedUserId);
                        searchInput.setText(selectedUsername);
                        statusText.setVisibility(View.VISIBLE);
                        statusText.setText("Username updated");
                        Toast.makeText(getApplicationContext(), "Username updated", Toast.LENGTH_SHORT).show();
                    },
                    error -> {
                        String msg = "Error updating username";
                        if (error != null && error.getMessage() != null) {
                            msg = error.getMessage();
                        }
                        Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_LONG).show();
                    });
            requestQueue.add(req);
        }
        catch (Exception e) {
            Toast.makeText(getApplicationContext(), "Error building", Toast.LENGTH_LONG).show();
        }
    }
    private void makeUserAdmin(){
        try{
            JSONObject body = new JSONObject();
            body.put("username", selectedUsername);
            String url = SERVER_URL + "/admins";

            JsonObjectRequest req = new JsonObjectRequest(
                    Request.Method.POST,
                    url,
                    body,
                    response -> {
                        selectedRole = "ADMIN";
                        if (userRoleText != null) {
                            userRoleText.setText("Role: " + selectedRole);
                        }
                        statusText.setVisibility(View.VISIBLE);
                        statusText.setText("User is now an admin");
                        Toast.makeText(getApplicationContext(), selectedUsername + " is now an admin",
                                Toast.LENGTH_SHORT).show();
                    },
                    error -> {
                        String msg = (error != null && error.getMessage() != null) ? error.getMessage() : "Make admin failed";
                        Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_LONG).show();
                    }
            );
            requestQueue.add(req);
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), "Error building admin request", Toast.LENGTH_LONG).show();
        }

    }
    private void fetchAdminStatus(final String username) {
        if (username == null || username.trim().isEmpty()) {
            return;
        }

        final String userTrim = username.trim();
        String url = SERVER_URL + "/admins";

        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                (JSONArray response) -> {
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
                        } catch (JSONException e) {
                        }
                    }

                    selectedRole = isAdminUser ? "ADMIN" : "USER";
                    if (userRoleText != null) {
                        userRoleText.setText("Role: " + selectedRole);
                    }
                },
                error -> {
                    selectedRole = "USER";
                    if (userRoleText != null) {
                        userRoleText.setText("Role: " + selectedRole);
                    }
                }
        );
        requestQueue.add(req);
    }
}
