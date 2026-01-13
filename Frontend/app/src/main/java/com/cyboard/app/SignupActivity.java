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
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class SignupActivity extends AppCompatActivity {

    private EditText usernameEditText;  // define username edittext variable
    private EditText passwordEditText;  // define password edittext variable
    private EditText confirmEditText;   // define confirm edittext variable
    private EditText emailEditText;     // define email edittext variable
    private Button loginButton;         // define login button variable
    private Button signupButton;        // define signup button variable
    
    private RequestQueue requestQueue;
    private static final String SERVER_URL = "http://coms-3090-012.class.las.iastate.edu:8080";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        /* initialize Volley request queue */
        requestQueue = Volley.newRequestQueue(this);

        /* initialize UI elements */
        usernameEditText = findViewById(R.id.signup_username_edt);  // link to username edtext in the Signup activity XML
        passwordEditText = findViewById(R.id.signup_password_edt);  // link to password edtext in the Signup activity XML
        confirmEditText = findViewById(R.id.signup_confirm_edt);    // link to confirm edtext in the Signup activity XML
        emailEditText = findViewById(R.id.signup_email_edt);        // link to email edtext in the Signup activity XML
        loginButton = findViewById(R.id.signup_login_btn);    // link to login button in the Signup activity XML
        signupButton = findViewById(R.id.signup_signup_btn);  // link to signup button in the Signup activity XML

        /* click listener on login button pressed */
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /* when login button is pressed, use intent to switch to Login Activity */
                Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                startActivity(intent);  // go to LoginActivity
            }
        });

        /* click listener on signup button pressed */
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /* grab strings from user inputs */
                String username = usernameEditText.getText().toString().trim();
                String password = passwordEditText.getText().toString().trim();
                String confirm = confirmEditText.getText().toString().trim();
                String email = emailEditText.getText().toString().trim();

                /* validate input */
                if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Please fill in all fields", Toast.LENGTH_LONG).show();
                    return;
                }

                if (!password.equals(confirm)) {
                    Toast.makeText(getApplicationContext(), "Passwords don't match", Toast.LENGTH_LONG).show();
                    return;
                }

                if (password.length() < 6) {
                    Toast.makeText(getApplicationContext(), "Password must be at least 6 characters", Toast.LENGTH_LONG).show();
                    return;
                }

                if (!email.endsWith("@iastate.edu")) {
                    Toast.makeText(getApplicationContext(), "Email must be an @iastate.edu address", Toast.LENGTH_LONG).show();
                    return;
                }

                /* make POST request to server */
                signupUser(username, password, email);
            }
        });
    }

    private void signupUser(String username, String password, String email) {
        /* create JSON object for signup request */
        JSONObject signupData = new JSONObject();
        try {
            signupData.put("username", username);
            signupData.put("password", password);
            signupData.put("email", email);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        /* create POST request */
        JsonObjectRequest signupRequest = new JsonObjectRequest(
                Request.Method.POST,
                SERVER_URL + "/users/signup", // updated endpoint
                signupData,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Toast.makeText(getApplicationContext(), "Signup successful!", Toast.LENGTH_LONG).show();
                        // Pass username to login activity
                        Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                        intent.putExtra("USERNAME", username);
                        startActivity(intent);
                        finish();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(getApplicationContext(), "Signup failed: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
        );

        /* add request to queue */
        requestQueue.add(signupRequest);
    }
}