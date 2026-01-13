package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class ChangePassword extends AppCompatActivity {
    private EditText passwordEditText;  // define password edittext variable
    private EditText newPasswordEditText;  // define password edittext variable
    private Button confirmButton;         // define login button variable

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        /* initialize UI elements */
        passwordEditText = findViewById(R.id.signup_password_edt);  // link to password edtext in the Signup activity XML
        newPasswordEditText = findViewById(R.id.signup_confirm_edt);    // link to confirm edtext in the Signup activity XML
        confirmButton = findViewById(R.id.signup_login_btn);    // link to login button in the Signup activity XML



        /* click listener on signup button pressed */
        confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* grab strings from user inputs */

                String newpassword = passwordEditText.getText().toString();
                String confirmpassword = confirmButton.getText().toString();

                if (newpassword.equals(confirmpassword)){
                    Toast.makeText(getApplicationContext(), "Signing up", Toast.LENGTH_LONG).show();
                }
                else {
                    Toast.makeText(getApplicationContext(), "New Password don't match", Toast.LENGTH_LONG).show();
                }
            }
        });
    }



}
