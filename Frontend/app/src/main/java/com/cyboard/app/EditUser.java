package com.cyboard.app;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

/**
 * Activity that lets the user change their username and/or password.
 */
public class EditUser extends AppCompatActivity {

    /** Input field for the new username. */
    private EditText newUsernameEditText;

    /** Input field for the new password. */
    private EditText newPasswordEditText;

    /** Input field for confirming the new password. */
    private EditText confirmEditText;

    /** Button that saves the changes. */
    private Button saveButton;

    /** Button that returns to the previous screen. */
    private Button returnButton;

    private RequestQueue requestQueue;
    private static final String SERVER_URL = "http://coms-3090-012.class.las.iastate.edu:8080";

    /** Current username of the logged-in user. */
    private String currentUsername;

    /**
     * Sets up the edit user screen, initializes views, and attaches button listeners.
     *
     * @param savedInstanceState saved state bundle, or {@code null} if none
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        currentUsername = getIntent().getStringExtra("USERNAME");

        setContentView(R.layout.edit_user_info);

        requestQueue = Volley.newRequestQueue(this);

        newUsernameEditText = findViewById(R.id.edit_new_username_edt);
        newPasswordEditText = findViewById(R.id.edit_new_password_edt);
        confirmEditText     = findViewById(R.id.edit_confirm_password_edt);
        saveButton          = findViewById(R.id.edit_save_btn);
        returnButton        = findViewById(R.id.return_btn);

        returnButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(EditUser.this, HomeFeedActivity.class);
                startActivity(intent);
                finish();

            }
        });

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String newUsername = newUsernameEditText.getText().toString().trim();
                String newPassword = newPasswordEditText.getText().toString().trim();
                String confirm     = confirmEditText.getText().toString().trim();

                if (newUsername.isEmpty() && newPassword.isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Enter a new username and/or password", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!newPassword.isEmpty() && !newPassword.equals(confirm)) {
                    Toast.makeText(getApplicationContext(), "Passwords don't match", Toast.LENGTH_SHORT).show();
                    return;
                }

                updateUser(currentUsername, newUsername, newPassword);
            }
        });
    }

    /**
     * Sends a request to update the user's username and/or password.
     *
     * @param currentUsername the current username of the user
     * @param username        the new username, or empty to leave unchanged
     * @param password        the new password, or empty to leave unchanged
     */
    private void updateUser(String currentUsername, String username, String password) {
        try {
            JSONObject body = new JSONObject();
            if (!username.isEmpty()) body.put("username", username);
            if (!password.isEmpty()) body.put("password", password);

            String url = SERVER_URL + "/users/username/" +  currentUsername;

            JsonObjectRequest req = new JsonObjectRequest(
                    Request.Method.PUT,
                    url,
                    body,
                    response -> {
                        Toast.makeText(getApplicationContext(), "Updated", Toast.LENGTH_SHORT).show();
                        finish();
                    },
                    error -> {
                        String msg = (error.getMessage() != null) ? error.getMessage() : "Update failed";
                        Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_LONG).show();
                    }
            );

            requestQueue.add(req);
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), "Error building request", Toast.LENGTH_LONG).show();
        }
    }
}
