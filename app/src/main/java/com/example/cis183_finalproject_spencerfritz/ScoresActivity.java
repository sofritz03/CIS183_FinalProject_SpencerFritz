//===============================================
//Name    : Spencer Fritz
//Date Due: 13 December 2026
//Desc.   : Shut the Box
//===============================================

package com.example.cis183_finalproject_spencerfritz;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class ScoresActivity extends AppCompatActivity
{
    //buttons and score list
    private Button btnLowestScores;
    private Button btnHighestScores;
    private Button btnMyScores;
    private Button btnScoresBack;
    private LinearLayout scoreContainer;
    private TextView txtScoreFilter;

    //database and session
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scores);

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
        btnLowestScores = findViewById(R.id.btnLowestScores);
        btnHighestScores = findViewById(R.id.btnHighestScores);
        btnMyScores = findViewById(R.id.btnMyScores);
        btnScoresBack = findViewById(R.id.btnScoresBack);
        scoreContainer = findViewById(R.id.scoreContainer);
        txtScoreFilter = findViewById(R.id.txtScoreFilter);

        //lowest scores
        btnLowestScores.setOnClickListener(v -> loadLowestScores());

        //highest scores
        btnHighestScores.setOnClickListener(v -> loadHighestScores());

        //current player scores
        btnMyScores.setOnClickListener(v -> loadMyScores());

        //back button
        btnScoresBack.setOnClickListener(v -> finish());

        //default filter
        loadLowestScores();
    }

    @Override
    protected void onResume()
    {
        super.onResume();

        //refresh scores
        if (databaseHelper != null && scoreContainer != null)
        {
            loadLowestScores();
        }
    }

    //load lowest first
    private void loadLowestScores()
    {
        txtScoreFilter.setText("Filter: Lowest Score First");

        Cursor cursor = databaseHelper.getAllScoresLowToHigh();
        displayScores(cursor);
    }

    //load highest first
    private void loadHighestScores()
    {
        txtScoreFilter.setText("Filter: Highest Score First");

        Cursor cursor = databaseHelper.getAllScoresHighToLow();
        displayScores(cursor);
    }

    //load current player
    private void loadMyScores()
    {
        txtScoreFilter.setText("Filter: My Scores Only");

        Cursor cursor = databaseHelper.getScoresForPlayer(sessionManager.getLoggedInEmail());
        displayScores(cursor);
    }

    //display score records
    private void displayScores(Cursor cursor)
    {
        scoreContainer.removeAllViews();

        if (cursor == null)
        {
            Toast.makeText(this, "Unable to load scores.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!cursor.moveToFirst())
        {
            addEmptyMessage();
            cursor.close();
            return;
        }

        int firstNameIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.USER_FIRST_NAME);
        int lastNameIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.USER_LAST_NAME);
        int emailIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.GAME_PLAYER_EMAIL);
        int scoreIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.GAME_SCORE);
        int dateIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.GAME_DATE);

        int place = 1;

        //create score cards
        do
        {
            String firstName = cursor.getString(firstNameIndex);
            String lastName = cursor.getString(lastNameIndex);
            String email = cursor.getString(emailIndex);
            int score = cursor.getInt(scoreIndex);
            String date = cursor.getString(dateIndex);

            addScoreCard(place, firstName, lastName, email, score, date);

            place++;
        }
        while (cursor.moveToNext());

        cursor.close();
    }

    //add one score card
    private void addScoreCard(int place, String firstName, String lastName, String email, int score, String date)
    {
        LinearLayout scoreCard = new LinearLayout(this);

        scoreCard.setOrientation(LinearLayout.VERTICAL);
        scoreCard.setPadding(dpToPixels(16), dpToPixels(12), dpToPixels(16), dpToPixels(12));
        scoreCard.setBackgroundResource(R.drawable.background_card);

        LinearLayout.LayoutParams cardParameters = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParameters.setMargins(0, 0, 0, dpToPixels(12));
        scoreCard.setLayoutParams(cardParameters);

        //player name
        TextView playerText = new TextView(this);
        playerText.setText(place + ". " + firstName + " " + lastName);
        playerText.setTextSize(18);
        playerText.setTypeface(null, Typeface.BOLD);
        playerText.setTextColor(ContextCompat.getColor(this, R.color.primary_dark));
        scoreCard.addView(playerText);

        //score
        TextView scoreText = new TextView(this);
        scoreText.setText("Score: " + score);
        scoreText.setTextSize(20);
        scoreText.setTypeface(null, Typeface.BOLD);
        scoreText.setTextColor(ContextCompat.getColor(this, R.color.accent));
        scoreCard.addView(scoreText);

        //email
        TextView emailText = new TextView(this);
        emailText.setText(email);
        emailText.setTextSize(14);
        emailText.setTextColor(ContextCompat.getColor(this, R.color.text_dark));
        scoreCard.addView(emailText);

        //date
        TextView dateText = new TextView(this);
        dateText.setText("Played: " + date);
        dateText.setTextSize(14);
        dateText.setTextColor(ContextCompat.getColor(this, R.color.text_dark));
        scoreCard.addView(dateText);

        scoreContainer.addView(scoreCard);
    }

    //show empty score message
    private void addEmptyMessage()
    {
        TextView emptyText = new TextView(this);

        emptyText.setText("No scores were found.");
        emptyText.setTextSize(18);
        emptyText.setGravity(Gravity.CENTER);
        emptyText.setPadding(0, dpToPixels(32), 0, dpToPixels(32));
        emptyText.setTextColor(ContextCompat.getColor(this, R.color.text_dark));

        scoreContainer.addView(emptyText);
    }

    //convert dp to pixels
    private int dpToPixels(int dp)
    {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    //return to login
    private void returnToLogin()
    {
        Intent intent = new Intent(ScoresActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}