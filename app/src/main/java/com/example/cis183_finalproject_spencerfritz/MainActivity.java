//===============================================
//Name    : Spencer Fritz
//Date Due: 13 December 2026
//Desc.   : Shut the Box
//===============================================

package com.example.cis183_finalproject_spencerfritz;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity
{
    //variables
    private EditText edtEmail;
    private EditText edtPassword;
    private Button btnLogin;
    private Button btnRegister;

    //database and session
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //setup database and session
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        //connect views
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        //login button
        btnLogin.setOnClickListener(v -> loginUser());

        //register button
        btnRegister.setOnClickListener(v ->
        {
            Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onStart()
    {
        super.onStart();

        //skip login if already logged in
        if (sessionManager.isLoggedIn())
        {
            Intent intent = new Intent(MainActivity.this, MainMenuActivity.class);
            startActivity(intent);
            finish();
        }
    }

    //login user
    private void loginUser()
    {
        //get login information
        String email = edtEmail.getText().toString().trim().toLowerCase();
        String password = edtPassword.getText().toString();

        //check fields
        if (email.isEmpty() || password.isEmpty())
        {
            Toast.makeText(this, "Please enter your email and password.", Toast.LENGTH_SHORT).show();
            return;
        }

        //check database
        if (databaseHelper.checkLogin(email, password))
        {
            //save login
            sessionManager.login(email);

            Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();

            //open main menu
            Intent intent = new Intent(MainActivity.this, MainMenuActivity.class);
            startActivity(intent);
            finish();
        }
        else
        {
            //incorrect login
            Toast.makeText(this, "Incorrect email or password.", Toast.LENGTH_SHORT).show();
        }
    }
}