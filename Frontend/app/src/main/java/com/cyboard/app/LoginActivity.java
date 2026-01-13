package com.cyboard.app;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Activity that handles user login using the backend server and
 * navigates to sign-up or the user's page as needed.
 */
public class LoginActivity extends AppCompatActivity {

    private EditText usernameEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private Button signupButton;

    private RequestQueue requestQueue;
    private static final String SERVER_URL = "http://coms-3090-012.class.las.iastate.edu:8080";
    private static final String PREFS_NAME = "auth";

    /**
     * Initializes the login UI, sets up the Volley request queue,
     * and attaches click listeners for login and sign-up actions.
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Use VolleySingleton for cookie management
        requestQueue = VolleySingleton.getInstance(getApplicationContext()).getRequestQueue();

        usernameEditText = findViewById(R.id.login_username_edt);
        passwordEditText = findViewById(R.id.login_password_edt);
        loginButton      = findViewById(R.id.login_login_btn);
        signupButton     = findViewById(R.id.login_signup_btn);

        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, SignupActivity.class));
            }
        });

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String username = usernameEditText.getText().toString().trim();
                String password = passwordEditText.getText().toString().trim();

                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Please enter username and password", Toast.LENGTH_LONG).show();
                    return;
                }
                loginUser(username, password);
            }
        });
    }
    /**
     * Sends a POST request to the login endpoint with the given credentials.
     * If the server returns success, it continues by fetching the user's ID.
     *
     * @param username the username entered by the user
     * @param password the password entered by the user
     */
    private void loginUser(String username, String password) {
        JSONObject body = new JSONObject();
        try {
            body.put("username", username);
            body.put("password", password);
        } catch (JSONException e) {
            Toast.makeText(getApplicationContext(), "Failure to Connect", Toast.LENGTH_LONG).show();
            return;
        }

        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.POST,
                SERVER_URL + "/users/login",
                body,
                new Response.Listener<JSONObject>() {
                    @Override public void onResponse(JSONObject response) {
                        String msg = "";
                        if (response != null) {
                            msg = response.optString("message", "");
                        }

                        if (!"Invalid credentials".equalsIgnoreCase(msg)) {
                            fetchUserIdAndProceed(username);
                        } else {
                            Toast.makeText(getApplicationContext(), "Username or password not found", Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override public void onErrorResponse(VolleyError error) {
                        String toast = "Login failed";
                        if (error != null && error.getCause() instanceof java.net.UnknownHostException) {
                            toast = "Cannot reach server.";
                        } else if (error != null && error.networkResponse != null) {
                            int code = error.networkResponse.statusCode;
                            if (code == 401 || code == 404) {
                                toast = "Username or password not found";
                            }
                        } else if (error != null && error.getMessage() != null) {
                            toast = "Login failed: " + error.getMessage();
                        }
                        Toast.makeText(getApplicationContext(), toast, Toast.LENGTH_LONG).show();
                    }
                }
        );

        requestQueue.add(req);
    }

    /**
     * Fetches userId by username after successful login
     */
    private void fetchUserIdAndProceed(String username) {
        String url = SERVER_URL + "/users/username/" + username;
        
        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        long userId = -1;
                        String token = null;
                        
                        // Parse userId from response
                        if (response != null) {
                            // Try common shapes: { "id": 123, ... } or { "user": { "id": 123 } }
                            if (response.has("id")) {
                                userId = response.optLong("id", -1);
                            }
                            if (response.has("userId")) {
                                userId = response.optLong("userId", userId);
                            }
                            if (response.has("user")) {
                                JSONObject userObj = response.optJSONObject("user");
                                if (userObj != null) {
                                    userId = userObj.optLong("id", userId);
                                }
                            }
                            token = response.optString("token", null);
                        }
                        
                        if (userId <= 0) {
                            Log.e("LoginActivity", "Login succeeded but no userId found in response: " + (response != null ? response.toString() : "null"));
                            Toast.makeText(LoginActivity.this, "Login succeeded but user ID not found. Please try again.", Toast.LENGTH_LONG).show();
                            return;
                        }
                        
                        // Save to SharedPreferences for persistence
                        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                        prefs.edit()
                                .putLong("userId", userId)
                                .putString("username", username)
                                .putString("token", token != null ? token : "")
                                .apply();
                        
                        Log.d("LoginActivity", "Login successful - userId: " + userId + ", username: " + username);
                        Toast.makeText(getApplicationContext(), "Login successful!", Toast.LENGTH_SHORT).show();
                        
                        // Navigate to UserPage (original behavior)
                        Intent i = new Intent(LoginActivity.this, UserPage.class);
                        i.putExtra("USERNAME", username);
                        i.putExtra("USER_ID", userId);
                        startActivity(i);
                        finish();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("LoginActivity", "Failed to fetch userId: " + error.toString());
                        // Still proceed with login, but userId will be -1
                        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                        prefs.edit()
                                .putString("username", username)
                                .apply();
                        
                        Toast.makeText(getApplicationContext(), "Login successful, but couldn't fetch user ID", Toast.LENGTH_LONG).show();
                        Intent i = new Intent(LoginActivity.this, UserPage.class);
                        i.putExtra("USERNAME", username);
                        startActivity(i);
                        finish();
                    }
                }
        );
        
        requestQueue.add(req);
    }
}