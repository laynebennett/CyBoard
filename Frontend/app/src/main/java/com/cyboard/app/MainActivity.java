package com.cyboard.app;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    private TextView messageText;   // define message textview variable
    private TextView usernameText;  // define username textview variable
    private Button loginButton;     // define login button variable
    private Button signupButton;    // define signup button variable
    private Button homeFeedButton;  // define home feed button variable

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);             // link to Main activity XML

        /* initialize UI elements */
        messageText = findViewById(R.id.main_msg_txt);      // link to message textview in the Main activity XML
        usernameText = findViewById(R.id.main_username_txt);// link to username textview in the Main activity XML
        loginButton = findViewById(R.id.main_login_btn);    // link to login button in the Main activity XML
        signupButton = findViewById(R.id.main_signup_btn);  // link to signup button in the Main activity XML
        homeFeedButton = findViewById(R.id.main_home_feed_btn); // link to home feed button

        /* extract data passed into this activity from another activity */
        Bundle extras = getIntent().getExtras();
        if(extras == null) {
            messageText.setText("Cyboard - Welcome");
            usernameText.setVisibility(View.INVISIBLE);             // set username text invisible initially
            homeFeedButton.setVisibility(View.INVISIBLE);          // hide home feed button initially
        } else {
            messageText.setText("Welcome to Cyboard");
            usernameText.setText("User: " + extras.getString("USERNAME")); // this will come from LoginActivity
            loginButton.setVisibility(View.INVISIBLE);              // set login button invisible
            signupButton.setVisibility(View.INVISIBLE);             // set signup button invisible
            homeFeedButton.setVisibility(View.VISIBLE);             // show home feed button
        }

        /* click listener on login button pressed */
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /* when login button is pressed, use intent to switch to Login Activity */
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });

        /* click listener on signup button pressed */
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /* when signup button is pressed, use intent to switch to Signup Activity */
                Intent intent = new Intent(MainActivity.this, SignupActivity.class);
                startActivity(intent);
            }
        });

        /* click listener on home feed button pressed */
        homeFeedButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /* when home feed button is pressed, use intent to switch to Home Feed Activity */
                Intent intent = new Intent(MainActivity.this, HomeFeedActivity.class);
                intent.putExtra("USERNAME", extras.getString("USERNAME"));
                intent.putExtra("USER_ID", 11L); // Use a default user ID for now
                startActivity(intent);
            }
        });
    }
}