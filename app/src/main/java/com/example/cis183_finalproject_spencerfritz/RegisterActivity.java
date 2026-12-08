//===============================================
//Name    : Spencer Fritz
//Date Due: 13 December 2026
//Desc.   : Shut the Box
//===============================================

package com.example.cis183_finalproject_spencerfritz;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity
{
    //variables
    private EditText edtFirstName;
    private EditText edtLastName;
    private EditText edtRegisterEmail;
    private EditText edtRegisterPassword;
    private EditText edtConfirmPassword;
    private Button btnCreateAccount;
    private Button btnBackToLogin;
    //database and session
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        //setup database and session
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        //connect text fields
        edtFirstName = findViewById(R.id.edtFirstName);
        edtLastName = findViewById(R.id.edtLastName);
        edtRegisterEmail = findViewById(R.id.edtRegisterEmail);
        edtRegisterPassword = findViewById(R.id.edtRegisterPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);

        //connect buttons
        btnCreateAccount = findViewById(R.id.btnCreateAccount);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);

        //create account button
        btnCreateAccount.setOnClickListener(v -> createAccount());

        //back button
        btnBackToLogin.setOnClickListener(v -> finish());
    }

    //create new account
    private void createAccount()
    {
        //get user information
        String firstName = edtFirstName.getText().toString().trim();
        String lastName = edtLastName.getText().toString().trim();
        String email = edtRegisterEmail.getText().toString().trim().toLowerCase();
        String password = edtRegisterPassword.getText().toString();
        String confirmPassword = edtConfirmPassword.getText().toString();

        //check empty fields
        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty())
        {
            Toast.makeText(this, "Please fill in every field.", Toast.LENGTH_SHORT).show();
            return;
        }

        //check email
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches())
        {
            Toast.makeText(this, "Please enter a valid email address.", Toast.LENGTH_SHORT).show();
            return;
        }

        //check password length
        if (password.length() < 4)
        {
            Toast.makeText(this, "Password must be at least 4 characters.", Toast.LENGTH_SHORT).show();
            return;
        }

        //check matching passwords
        if (!password.equals(confirmPassword))
        {
            Toast.makeText(this, "Passwords do not match.", Toast.LENGTH_SHORT).show();
            return;
        }

        //add user to database
        if (databaseHelper.addUser(firstName, lastName, email, password))
        {
            //login new user
            sessionManager.login(email);

            Toast.makeText(this, "Account created!", Toast.LENGTH_SHORT).show();

            //open main menu
            Intent intent = new Intent(RegisterActivity.this, MainMenuActivity.class);
            startActivity(intent);
            finish();
        }
        else
        {
            Toast.makeText(this, "An account with that email already exists.", Toast.LENGTH_SHORT).show();
        }
    }
}