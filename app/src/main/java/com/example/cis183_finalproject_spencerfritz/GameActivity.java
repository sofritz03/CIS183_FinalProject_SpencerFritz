//===============================================
//Name    : Spencer Fritz
//Date Due: 13 December 2026
//Desc.   : Shut the Box
//===============================================

package com.example.cis183_finalproject_spencerfritz;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.Random;

public class GameActivity extends AppCompatActivity
{
    //game views
    private DiceView txtDiceOne;
    private DiceView txtDiceTwo;
    private TextView txtRollTotal;
    private TextView txtSelectedTotal;
    private TextView txtGameMessage;

    //game buttons
    private Button btnRollDice;
    private Button btnSubmitTiles;
    private Button btnClearSelection;
    private Button btnNewGame;
    private Button btnGameBack;

    //tile information
    private final Button[] tileButtons = new Button[12];
    private final boolean[] openTiles = new boolean[12];
    private final boolean[] selectedTiles = new boolean[12];
    private final boolean[] availableTiles = new boolean[12];

    //game information
    private final Random random = new Random();
    private int currentRoll = 0;
    private int selectedTotal = 0;
    private boolean waitingForSelection = false;
    private boolean gameOver = false;
    private boolean scoreSaved = false;

    //database and session
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        //setup database and session
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        //check login
        if (!sessionManager.isLoggedIn())
        {
            returnToLogin();
            return;
        }

        //connect game views
        txtDiceOne = findViewById(R.id.txtDiceOne);
        txtDiceTwo = findViewById(R.id.txtDiceTwo);
        txtRollTotal = findViewById(R.id.txtRollTotal);
        txtSelectedTotal = findViewById(R.id.txtSelectedTotal);
        txtGameMessage = findViewById(R.id.txtGameMessage);

        //connect game buttons
        btnRollDice = findViewById(R.id.btnRollDice);
        btnSubmitTiles = findViewById(R.id.btnSubmitTiles);
        btnClearSelection = findViewById(R.id.btnClearSelection);
        btnNewGame = findViewById(R.id.btnNewGame);
        btnGameBack = findViewById(R.id.btnGameBack);

        //connect tile buttons
        tileButtons[0] = findViewById(R.id.btnTile1);
        tileButtons[1] = findViewById(R.id.btnTile2);
        tileButtons[2] = findViewById(R.id.btnTile3);
        tileButtons[3] = findViewById(R.id.btnTile4);
        tileButtons[4] = findViewById(R.id.btnTile5);
        tileButtons[5] = findViewById(R.id.btnTile6);
        tileButtons[6] = findViewById(R.id.btnTile7);
        tileButtons[7] = findViewById(R.id.btnTile8);
        tileButtons[8] = findViewById(R.id.btnTile9);
        tileButtons[9] = findViewById(R.id.btnTile10);
        tileButtons[10] = findViewById(R.id.btnTile11);
        tileButtons[11] = findViewById(R.id.btnTile12);

        //setup tile buttons
        for (int i = 0; i < tileButtons.length; i++)
        {
            final int tileIndex = i;
            tileButtons[i].setOnClickListener(v -> selectTile(tileIndex));
        }

        //roll dice
        btnRollDice.setOnClickListener(v -> rollDice());

        //submit tiles
        btnSubmitTiles.setOnClickListener(v -> submitTiles());

        //clear selection
        btnClearSelection.setOnClickListener(v -> clearSelection());

        //new game
        btnNewGame.setOnClickListener(v ->
        {
            if (gameOver)
            {
                startNewGame();
            }
            else
            {
                confirmNewGame();
            }
        });

        //back button
        btnGameBack.setOnClickListener(v -> finish());

        //start game
        startNewGame();
    }

    //start new game
    private void startNewGame()
    {
        currentRoll = 0;
        selectedTotal = 0;
        waitingForSelection = false;
        gameOver = false;
        scoreSaved = false;

        //reset tiles
        for (int i = 0; i < openTiles.length; i++)
        {
            openTiles[i] = true;
            selectedTiles[i] = false;
            availableTiles[i] = false;
        }

        //reset dice
        txtDiceOne.setDiceValue(0);
        txtDiceTwo.setDiceValue(0);

        //reset text
        txtRollTotal.setText("Roll Total: 0");
        txtSelectedTotal.setText("Selected Total: 0");
        txtGameMessage.setText("Roll the dice.");

        //reset buttons
        btnRollDice.setEnabled(true);
        btnSubmitTiles.setEnabled(false);
        btnClearSelection.setEnabled(false);

        updateTileButtons();
    }

    //roll dice
    private void rollDice()
    {
        if (waitingForSelection || gameOver)
        {
            return;
        }

        //generate dice values
        int diceOne = random.nextInt(6) + 1;
        int diceTwo = random.nextInt(6) + 1;

        currentRoll = diceOne + diceTwo;

        //show dice
        txtDiceOne.setDiceValue(diceOne);
        txtDiceTwo.setDiceValue(diceTwo);
        txtRollTotal.setText("Roll Total: " + currentRoll);

        clearSelection();

        //find possible tiles
        findAvailableTiles(currentRoll);

        if (hasAvailableTiles())
        {
            waitingForSelection = true;

            txtGameMessage.setText("Select tiles adding to " + currentRoll + ".");

            btnRollDice.setEnabled(false);
            btnSubmitTiles.setEnabled(true);
            btnClearSelection.setEnabled(true);

            updateTileButtons();
        }
        else
        {
            endGame();
        }
    }

    //find valid tiles
    private void findAvailableTiles(int target)
    {
        //reset available tiles
        for (int i = 0; i < availableTiles.length; i++)
        {
            availableTiles[i] = false;
        }

        ArrayList<Integer> openIndexes = new ArrayList<>();

        //get open tiles
        for (int i = 0; i < openTiles.length; i++)
        {
            if (openTiles[i])
            {
                openIndexes.add(i);
            }
        }

        int combinationCount = 1 << openIndexes.size();

        //check combinations
        for (int mask = 1; mask < combinationCount; mask++)
        {
            int sum = 0;

            for (int i = 0; i < openIndexes.size(); i++)
            {
                if ((mask & (1 << i)) != 0)
                {
                    int tileIndex = openIndexes.get(i);
                    sum += tileIndex + 1;
                }
            }

            //mark tiles in valid combination
            if (sum == target)
            {
                for (int i = 0; i < openIndexes.size(); i++)
                {
                    if ((mask & (1 << i)) != 0)
                    {
                        int tileIndex = openIndexes.get(i);
                        availableTiles[tileIndex] = true;
                    }
                }
            }
        }
    }

    //check possible moves
    private boolean hasAvailableTiles()
    {
        for (boolean available : availableTiles)
        {
            if (available)
            {
                return true;
            }
        }

        return false;
    }

    //select tile
    private void selectTile(int tileIndex)
    {
        if (!waitingForSelection || !openTiles[tileIndex] || !availableTiles[tileIndex] || gameOver)
        {
            return;
        }

        int tileValue = tileIndex + 1;

        //unselect tile
        if (selectedTiles[tileIndex])
        {
            selectedTiles[tileIndex] = false;
            selectedTotal -= tileValue;
        }
        else
        {
            //check selection total
            if (selectedTotal + tileValue > currentRoll)
            {
                Toast.makeText(this, "That would go over the roll total.", Toast.LENGTH_SHORT).show();
                return;
            }

            selectedTiles[tileIndex] = true;
            selectedTotal += tileValue;
        }

        txtSelectedTotal.setText("Selected Total: " + selectedTotal);

        //update remaining choices
        updateAvailableAfterSelection();
        updateTileButtons();
    }

    //update tile choices
    private void updateAvailableAfterSelection()
    {
        int amountNeeded = currentRoll - selectedTotal;

        boolean[] newAvailable = new boolean[12];

        //keep selected tiles active
        for (int i = 0; i < selectedTiles.length; i++)
        {
            if (selectedTiles[i])
            {
                newAvailable[i] = true;
            }
        }

        //selection complete
        if (amountNeeded == 0)
        {
            for (int i = 0; i < availableTiles.length; i++)
            {
                availableTiles[i] = newAvailable[i];
            }

            return;
        }

        ArrayList<Integer> possibleIndexes = new ArrayList<>();

        //get remaining open tiles
        for (int i = 0; i < openTiles.length; i++)
        {
            if (openTiles[i] && !selectedTiles[i])
            {
                possibleIndexes.add(i);
            }
        }

        int combinationCount = 1 << possibleIndexes.size();

        //find combinations that finish total
        for (int mask = 1; mask < combinationCount; mask++)
        {
            int sum = 0;

            for (int i = 0; i < possibleIndexes.size(); i++)
            {
                if ((mask & (1 << i)) != 0)
                {
                    sum += possibleIndexes.get(i) + 1;
                }
            }

            if (sum == amountNeeded)
            {
                for (int i = 0; i < possibleIndexes.size(); i++)
                {
                    if ((mask & (1 << i)) != 0)
                    {
                        newAvailable[possibleIndexes.get(i)] = true;
                    }
                }
            }
        }

        //save available choices
        for (int i = 0; i < availableTiles.length; i++)
        {
            availableTiles[i] = newAvailable[i];
        }
    }

    //submit tiles
    private void submitTiles()
    {
        if (!waitingForSelection || gameOver)
        {
            return;
        }

        //check selected total
        if (selectedTotal != currentRoll)
        {
            Toast.makeText(this, "Your selected tiles must equal " + currentRoll + ".", Toast.LENGTH_SHORT).show();
            return;
        }

        //close selected tiles
        for (int i = 0; i < selectedTiles.length; i++)
        {
            if (selectedTiles[i])
            {
                openTiles[i] = false;
                selectedTiles[i] = false;
            }

            availableTiles[i] = false;
        }

        selectedTotal = 0;
        waitingForSelection = false;

        txtSelectedTotal.setText("Selected Total: 0");

        btnRollDice.setEnabled(true);
        btnSubmitTiles.setEnabled(false);
        btnClearSelection.setEnabled(false);

        updateTileButtons();

        //check perfect game
        if (allTilesClosed())
        {
            endGame();
        }
        else
        {
            txtGameMessage.setText("Roll the dice again.");
        }
    }

    //clear selection
    private void clearSelection()
    {
        selectedTotal = 0;

        for (int i = 0; i < selectedTiles.length; i++)
        {
            selectedTiles[i] = false;
        }

        txtSelectedTotal.setText("Selected Total: 0");

        //restore valid choices
        if (waitingForSelection && currentRoll > 0)
        {
            findAvailableTiles(currentRoll);
        }

        updateTileButtons();
    }

    //check all tiles
    private boolean allTilesClosed()
    {
        for (boolean tileOpen : openTiles)
        {
            if (tileOpen)
            {
                return false;
            }
        }

        return true;
    }

    //calculate score
    private int calculateScore()
    {
        int score = 0;

        for (int i = 0; i < openTiles.length; i++)
        {
            if (openTiles[i])
            {
                score += i + 1;
            }
        }

        return score;
    }

    //end game
    private void endGame()
    {
        gameOver = true;
        waitingForSelection = false;

        int finalScore = calculateScore();

        //disable controls
        btnRollDice.setEnabled(false);
        btnSubmitTiles.setEnabled(false);
        btnClearSelection.setEnabled(false);

        for (int i = 0; i < availableTiles.length; i++)
        {
            availableTiles[i] = false;
        }

        updateTileButtons();

        //save score
        if (!scoreSaved)
        {
            boolean saved = databaseHelper.addGame(sessionManager.getLoggedInEmail(), finalScore);

            if (saved)
            {
                scoreSaved = true;
            }
            else
            {
                Toast.makeText(this, "The score could not be saved.", Toast.LENGTH_LONG).show();
            }
        }

        //show final score
        if (finalScore == 0)
        {
            txtGameMessage.setText("You shut the box! Score: 0");
            showGameOverDialog("You Shut the Box!", "Your final score is 0.");
        }
        else
        {
            txtGameMessage.setText("No valid moves remain. Final score: " + finalScore);
            showGameOverDialog("Game Over", "No open tile combination equals your roll.\n\nFinal score: " + finalScore);
        }
    }

    //show game over popup
    private void showGameOverDialog(String title, String message)
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setTitle(title);
        builder.setMessage(message);

        builder.setPositiveButton("Play Again", (dialog, which) -> startNewGame());
        builder.setNegativeButton("Main Menu", (dialog, which) -> finish());

        builder.setCancelable(false);
        builder.show();
    }

    //confirm new game
    private void confirmNewGame()
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setTitle("Start New Game");
        builder.setMessage("Your current game will be restarted.");

        builder.setPositiveButton("Start New Game", (dialog, which) -> startNewGame());
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.show();
    }

    //update tile colors
    private void updateTileButtons()
    {
        int openColor = ContextCompat.getColor(this, R.color.tile_open);
        int selectedColor = ContextCompat.getColor(this, R.color.tile_selected);
        int unavailableColor = ContextCompat.getColor(this, R.color.tile_unavailable);
        int closedColor = ContextCompat.getColor(this, R.color.tile_closed);
        int darkTextColor = ContextCompat.getColor(this, R.color.text_dark);
        int lightTextColor = ContextCompat.getColor(this, R.color.white);

        for (int i = 0; i < tileButtons.length; i++)
        {
            Button tileButton = tileButtons[i];

            //closed tile
            if (!openTiles[i])
            {
                tileButton.setText("X");
                tileButton.setEnabled(false);
                tileButton.setBackgroundTintList(ColorStateList.valueOf(closedColor));
                tileButton.setTextColor(lightTextColor);
            }
            //selected tile
            else if (selectedTiles[i])
            {
                tileButton.setText(String.valueOf(i + 1));
                tileButton.setEnabled(true);
                tileButton.setBackgroundTintList(ColorStateList.valueOf(selectedColor));
                tileButton.setTextColor(lightTextColor);
            }
            //available tile
            else if (waitingForSelection && availableTiles[i])
            {
                tileButton.setText(String.valueOf(i + 1));
                tileButton.setEnabled(true);
                tileButton.setBackgroundTintList(ColorStateList.valueOf(openColor));
                tileButton.setTextColor(darkTextColor);
            }
            //unavailable tile
            else
            {
                tileButton.setText(String.valueOf(i + 1));
                tileButton.setEnabled(false);

                if (waitingForSelection)
                {
                    tileButton.setBackgroundTintList(ColorStateList.valueOf(unavailableColor));
                }
                else
                {
                    tileButton.setBackgroundTintList(ColorStateList.valueOf(openColor));
                }

                tileButton.setTextColor(darkTextColor);
            }
        }
    }

    //return to login
    private void returnToLogin()
    {
        Intent intent = new Intent(GameActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}