//===============================================
//Name    : Spencer Fritz
//Date Due: 13 December 2026
//Desc.   : Shut the Box
//===============================================

package com.example.cis183_finalproject_spencerfritz;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper
{
    //database
    private static final String DATABASE_NAME = "shut_the_box.db";
    private static final int DATABASE_VERSION = 2;

    //users
    public static final String USER_TABLE = "users";
    public static final String USER_EMAIL = "email";
    public static final String USER_FIRST_NAME = "first_name";
    public static final String USER_LAST_NAME = "last_name";
    public static final String USER_PASSWORD = "password";

    //games
    public static final String GAME_TABLE = "games";
    public static final String GAME_ID = "game_id";
    public static final String GAME_PLAYER_EMAIL = "player_email";
    public static final String GAME_SCORE = "score";
    public static final String GAME_DATE = "date_played";

    public DatabaseHelper(Context context)
    {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    //enable foreign keys
    @Override
    public void onConfigure(SQLiteDatabase db)
    {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    //create database
    @Override
    public void onCreate(SQLiteDatabase db)
    {
        String createUsers = "CREATE TABLE " + USER_TABLE + " (" + USER_EMAIL + " TEXT PRIMARY KEY, " + USER_FIRST_NAME + " TEXT NOT NULL, " + USER_LAST_NAME + " TEXT NOT NULL, " + USER_PASSWORD + " TEXT NOT NULL)";

        String createGames = "CREATE TABLE " + GAME_TABLE + " (" + GAME_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + GAME_PLAYER_EMAIL + " TEXT NOT NULL, " + GAME_SCORE + " INTEGER NOT NULL, " + GAME_DATE + " TEXT NOT NULL, FOREIGN KEY(" + GAME_PLAYER_EMAIL + ") REFERENCES " + USER_TABLE + "(" + USER_EMAIL + ") ON DELETE CASCADE)";

        db.execSQL(createUsers);
        db.execSQL(createGames);

        //add test data
        insertDummyData(db);
    }

    //update database
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion)
    {
        db.execSQL("DROP TABLE IF EXISTS " + GAME_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + USER_TABLE);

        onCreate(db);
    }

    //add user
    public boolean addUser(String firstName, String lastName, String email, String password)
    {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(USER_FIRST_NAME, firstName);
        values.put(USER_LAST_NAME, lastName);
        values.put(USER_EMAIL, email.toLowerCase().trim());
        values.put(USER_PASSWORD, password);

        long result = db.insert(USER_TABLE, null, values);

        return result != -1;
    }

    //get user
    public Cursor getUser(String email)
    {
        SQLiteDatabase db = getReadableDatabase();

        return db.query(USER_TABLE, null, USER_EMAIL + " = ?", new String[]{email.toLowerCase().trim()}, null, null, null);
    }

    //update user
    public boolean updateUser(String originalEmail, String firstName, String lastName, String newEmail, String password)
    {
        SQLiteDatabase db = getWritableDatabase();

        originalEmail = originalEmail.toLowerCase().trim();
        newEmail = newEmail.toLowerCase().trim();

        db.beginTransaction();

        try
        {
            //email changed
            if (!originalEmail.equals(newEmail))
            {
                Cursor existing = db.query(USER_TABLE, null, USER_EMAIL + " = ?", new String[]{newEmail}, null, null, null);

                boolean emailExists = existing.moveToFirst();
                existing.close();

                if (emailExists)
                {
                    return false;
                }

                //create updated user
                ContentValues newUserValues = new ContentValues();
                newUserValues.put(USER_EMAIL, newEmail);
                newUserValues.put(USER_FIRST_NAME, firstName);
                newUserValues.put(USER_LAST_NAME, lastName);
                newUserValues.put(USER_PASSWORD, password);

                long userResult = db.insert(USER_TABLE, null, newUserValues);

                if (userResult == -1)
                {
                    return false;
                }

                //move games to new email
                ContentValues gameValues = new ContentValues();
                gameValues.put(GAME_PLAYER_EMAIL, newEmail);

                db.update(GAME_TABLE, gameValues, GAME_PLAYER_EMAIL + " = ?", new String[]{originalEmail});

                //delete old user
                db.delete(USER_TABLE, USER_EMAIL + " = ?", new String[]{originalEmail});
            }
            else
            {
                //update normal information
                ContentValues values = new ContentValues();
                values.put(USER_FIRST_NAME, firstName);
                values.put(USER_LAST_NAME, lastName);
                values.put(USER_PASSWORD, password);

                int result = db.update(USER_TABLE, values, USER_EMAIL + " = ?", new String[]{originalEmail});

                if (result == 0)
                {
                    return false;
                }
            }

            db.setTransactionSuccessful();
            return true;
        }
        finally
        {
            db.endTransaction();
        }
    }

    //delete user
    public boolean deleteUser(String email)
    {
        SQLiteDatabase db = getWritableDatabase();

        int result = db.delete(USER_TABLE, USER_EMAIL + " = ?", new String[]{email.toLowerCase().trim()});

        return result > 0;
    }

    //check login
    public boolean checkLogin(String email, String password)
    {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(USER_TABLE, null, USER_EMAIL + " = ? AND " + USER_PASSWORD + " = ?", new String[]{email.toLowerCase().trim(), password}, null, null, null);

        boolean valid = cursor.moveToFirst();

        cursor.close();

        return valid;
    }

    //add game
    public boolean addGame(String email, int score)
    {
        SQLiteDatabase db = getWritableDatabase();

        String date = new SimpleDateFormat("MM/dd/yyyy hh:mm a", Locale.US).format(new Date());

        ContentValues values = new ContentValues();
        values.put(GAME_PLAYER_EMAIL, email.toLowerCase().trim());
        values.put(GAME_SCORE, score);
        values.put(GAME_DATE, date);

        long result = db.insert(GAME_TABLE, null, values);

        return result != -1;
    }

    //lowest scores first
    public Cursor getAllScoresLowToHigh()
    {
        SQLiteDatabase db = getReadableDatabase();

        String query = "SELECT g." + GAME_ID + ", u." + USER_FIRST_NAME + ", u." + USER_LAST_NAME + ", g." + GAME_PLAYER_EMAIL + ", g." + GAME_SCORE + ", g." + GAME_DATE + " FROM " + GAME_TABLE + " g INNER JOIN " + USER_TABLE + " u ON g." + GAME_PLAYER_EMAIL + " = u." + USER_EMAIL + " ORDER BY g." + GAME_SCORE + " ASC";

        return db.rawQuery(query, null);
    }

    //highest scores first
    public Cursor getAllScoresHighToLow()
    {
        SQLiteDatabase db = getReadableDatabase();

        String query = "SELECT g." + GAME_ID + ", u." + USER_FIRST_NAME + ", u." + USER_LAST_NAME + ", g." + GAME_PLAYER_EMAIL + ", g." + GAME_SCORE + ", g." + GAME_DATE + " FROM " + GAME_TABLE + " g INNER JOIN " + USER_TABLE + " u ON g." + GAME_PLAYER_EMAIL + " = u." + USER_EMAIL + " ORDER BY g." + GAME_SCORE + " DESC";

        return db.rawQuery(query, null);
    }

    //logged in player scores
    public Cursor getScoresForPlayer(String email)
    {
        SQLiteDatabase db = getReadableDatabase();

        String query = "SELECT g." + GAME_ID + ", u." + USER_FIRST_NAME + ", u." + USER_LAST_NAME + ", g." + GAME_PLAYER_EMAIL + ", g." + GAME_SCORE + ", g." + GAME_DATE + " FROM " + GAME_TABLE + " g INNER JOIN " + USER_TABLE + " u ON g." + GAME_PLAYER_EMAIL + " = u." + USER_EMAIL + " WHERE g." + GAME_PLAYER_EMAIL + " = ? ORDER BY g." + GAME_SCORE + " ASC";

        return db.rawQuery(query, new String[]{email.toLowerCase().trim()});
    }

    //dummy data
    private void insertDummyData(SQLiteDatabase db)
    {
        //dummy users
        insertDummyUser(db, "Spencer", "Fritz", "spencer@email.com", "pass1");
        insertDummyUser(db, "Kiki", "Meow", "kiki@email.com", "pass2");
        insertDummyUser(db, "Mitter", "Lue", "mitter@email.com", "pass3");
        insertDummyUser(db, "Casper", "Joel", "casper@email.com", "pass4");

        //spencer games
        insertDummyGame(db, "spencer@email.com", 8, "09/01/2026 10:15 AM");
        insertDummyGame(db, "spencer@email.com", 14, "12/07/2026 11:20 AM");
        insertDummyGame(db, "spencer@email.com", 5, "12/03/2026 02:30 PM");
        insertDummyGame(db, "spencer@email.com", 19, "08/22/2026 04:10 PM");

        //kiki games
        insertDummyGame(db, "kiki@email.com", 12, "12/05/2026 09:45 AM");
        insertDummyGame(db, "kiki@email.com", 7, "04/30/2026 12:10 PM");
        insertDummyGame(db, "kiki@email.com", 21, "12/03/2026 03:20 PM");
        insertDummyGame(db, "kiki@email.com", 3, "11/12/2026 05:00 PM");

        //mitter games
        insertDummyGame(db, "mitter@email.com", 16, "12/01/2026 01:00 PM");
        insertDummyGame(db, "mitter@email.com", 9, "12/02/2026 01:45 PM");
        insertDummyGame(db, "mitter@email.com", 4, "12/03/2026 06:15 PM");
        insertDummyGame(db, "mitter@email.com", 18, "12/04/2026 07:30 PM");

        //casper games
        insertDummyGame(db, "casper@email.com", 11, "11/01/2026 08:30 AM");
        insertDummyGame(db, "casper@email.com", 6, "12/02/2026 10:40 AM");
        insertDummyGame(db, "casper@email.com", 15, "12/03/2026 12:50 PM");
        insertDummyGame(db, "casper@email.com", 2, "12/04/2026 08:00 PM");
    }

    //insert dummy user
    private void insertDummyUser(SQLiteDatabase db, String firstName, String lastName, String email, String password)
    {
        ContentValues values = new ContentValues();
        values.put(USER_FIRST_NAME, firstName);
        values.put(USER_LAST_NAME, lastName);
        values.put(USER_EMAIL, email);
        values.put(USER_PASSWORD, password);

        db.insert(USER_TABLE, null, values);
    }

    //insert dummy game
    private void insertDummyGame(SQLiteDatabase db, String email, int score, String date)
    {
        ContentValues values = new ContentValues();
        values.put(GAME_PLAYER_EMAIL, email);
        values.put(GAME_SCORE, score);
        values.put(GAME_DATE, date);

        db.insert(GAME_TABLE, null, values);
    }
}