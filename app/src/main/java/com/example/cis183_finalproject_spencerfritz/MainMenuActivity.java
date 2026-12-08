//===============================================
//Name    : Spencer Fritz
//Date Due: 13 December 2026
//Desc.   : Shut the Box
//===============================================

package com.example.cis183_finalproject_spencerfritz;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainMenuActivity extends AppCompatActivity
{
    //variables
    private TextView txtWelcome;
    private Button btnPlayGame;
    private Button btnViewScores;
    private Button btnProfile;
    private Button btnLogout;

    //database and session
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_menu);

        //setup database and session
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        //check login
        if (!sessionManager.isLoggedIn())
        {
            returnToLogin();
            return;
        }

        //connect views
        txtWelcome = findViewById(R.id.txtWelcome);
        btnPlayGame = findViewById(R.id.btnPlayGame);
        btnViewScores = findViewById(R.id.btnViewScores);
        btnProfile = findViewById(R.id.btnProfile);
        btnLogout = findViewById(R.id.btnLogout);

        //show player name
        loadWelcomeMessage();

        //play game button
        btnPlayGame.setOnClickListener(v ->
        {
            Intent intent = new Intent(MainMenuActivity.this, GameActivity.class);
            startActivity(intent);
        });

        //view scores button
        btnViewScores.setOnClickListener(v ->
        {
            Intent intent = new Intent(MainMenuActivity.this, ScoresActivity.class);
            startActivity(intent);
        });

        //profile button
        btnProfile.setOnClickListener(v ->
        {
            Intent intent = new Intent(MainMenuActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        //logout button
        btnLogout.setOnClickListener(v ->
        {
            sessionManager.logout();
            returnToLogin();
        });
    }

    @Override
    protected void onResume()
    {
        super.onResume();

        //refresh player name
        if (sessionManager != null && sessionManager.isLoggedIn() && txtWelcome != null)
        {
            loadWelcomeMessage();
        }
    }

    //load player name
    private void loadWelcomeMessage()
    {
        String email = sessionManager.getLoggedInEmail();
        Cursor cursor = databaseHelper.getUser(email);

        if (cursor.moveToFirst())
        {
            int firstNameIndex = cursor.getColumnIndex(DatabaseHelper.USER_FIRST_NAME);
            String firstName = cursor.getString(firstNameIndex);

            txtWelcome.setText("Welcome, " + firstName + "!");
        }
        else
        {
            txtWelcome.setText("Welcome!");
        }

        cursor.close();
    }

    //return to login
    private void returnToLogin()
    {
        Intent intent = new Intent(MainMenuActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}