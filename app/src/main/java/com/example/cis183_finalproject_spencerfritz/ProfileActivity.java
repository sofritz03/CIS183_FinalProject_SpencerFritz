//===============================================
//Name    : Spencer Fritz
//Date Due: 13 December 2026
//Desc.   : Shut the Box
//===============================================

package com.example.cis183_finalproject_spencerfritz;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity
{
    //variables
    private EditText edtProfileFirstName;
    private EditText edtProfileLastName;
    private EditText edtProfileEmail;
    private EditText edtProfilePassword;
    private Button btnUpdateProfile;
    private Button btnDeleteProfile;
    private Button btnProfileBack;
    //database and session
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    private String originalEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        //setup database and session
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        //check login
        if (!sessionManager.isLoggedIn())
        {
            returnToLogin();
            return;
        }

        //connect text fields
        edtProfileFirstName = findViewById(R.id.edtProfileFirstName);
        edtProfileLastName = findViewById(R.id.edtProfileLastName);
        edtProfileEmail = findViewById(R.id.edtProfileEmail);
        edtProfilePassword = findViewById(R.id.edtProfilePassword);

        //connect buttons
        btnUpdateProfile = findViewById(R.id.btnUpdateProfile);
        btnDeleteProfile = findViewById(R.id.btnDeleteProfile);
        btnProfileBack = findViewById(R.id.btnProfileBack);

        originalEmail = sessionManager.getLoggedInEmail();

        //load account
        loadProfile();

        //update account
        btnUpdateProfile.setOnClickListener(v -> updateProfile());

        //delete account
        btnDeleteProfile.setOnClickListener(v -> confirmDelete());

        //back button
        btnProfileBack.setOnClickListener(v -> finish());
    }

    //load account information
    private void loadProfile()
    {
        Cursor cursor = databaseHelper.getUser(originalEmail);

        if (cursor.moveToFirst())
        {
            int firstNameIndex = cursor.getColumnIndex(DatabaseHelper.USER_FIRST_NAME);
            int lastNameIndex = cursor.getColumnIndex(DatabaseHelper.USER_LAST_NAME);
            int emailIndex = cursor.getColumnIndex(DatabaseHelper.USER_EMAIL);
            int passwordIndex = cursor.getColumnIndex(DatabaseHelper.USER_PASSWORD);

            edtProfileFirstName.setText(cursor.getString(firstNameIndex));
            edtProfileLastName.setText(cursor.getString(lastNameIndex));
            edtProfileEmail.setText(cursor.getString(emailIndex));
            edtProfilePassword.setText(cursor.getString(passwordIndex));
        }

        cursor.close();
    }

    //update account
    private void updateProfile()
    {
        String firstName = edtProfileFirstName.getText().toString().trim();
        String lastName = edtProfileLastName.getText().toString().trim();
        String newEmail = edtProfileEmail.getText().toString().trim().toLowerCase();
        String password = edtProfilePassword.getText().toString();

        //check empty fields
        if (firstName.isEmpty() || lastName.isEmpty() || newEmail.isEmpty() || password.isEmpty())
        {
            Toast.makeText(this, "Please fill in every field.", Toast.LENGTH_SHORT).show();
            return;
        }

        //check email
        if (!Patterns.EMAIL_ADDRESS.matcher(newEmail).matches())
        {
            Toast.makeText(this, "Please enter a valid email address.", Toast.LENGTH_SHORT).show();
            return;
        }

        //check password
        if (password.length() < 4)
        {
            Toast.makeText(this, "Password must be at least 4 characters.", Toast.LENGTH_SHORT).show();
            return;
        }

        //update database
        if (databaseHelper.updateUser(originalEmail, firstName, lastName, newEmail, password))
        {
            originalEmail = newEmail;

            //update login session
            sessionManager.login(newEmail);

            Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();

            loadProfile();
        }
        else
        {
            Toast.makeText(this, "Unable to update profile. That email may already exist.", Toast.LENGTH_SHORT).show();
        }
    }

    //confirm account deletion
    private void confirmDelete()
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setTitle("Delete Account");
        builder.setMessage("Are you sure you want to delete your account?");

        builder.setPositiveButton("Delete", new DialogInterface.OnClickListener()
        {
            @Override
            public void onClick(DialogInterface dialog, int which)
            {
                deleteAccount();
            }
        });

        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener()
        {
            @Override
            public void onClick(DialogInterface dialog, int which)
            {
                dialog.dismiss();
            }
        });

        builder.show();
    }

    //delete account
    private void deleteAccount()
    {
        if (databaseHelper.deleteUser(originalEmail))
        {
            sessionManager.logout();

            Toast.makeText(this, "Account deleted.", Toast.LENGTH_SHORT).show();

            returnToLogin();
        }
        else
        {
            Toast.makeText(this, "Unable to delete account.", Toast.LENGTH_SHORT).show();
        }
    }

    //return to login
    private void returnToLogin()
    {
        Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}