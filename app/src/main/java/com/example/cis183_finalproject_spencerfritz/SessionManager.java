//===============================================
//Name    : Spencer Fritz
//Date Due: 13 December 2026
//Desc.   : Shut the Box
//===============================================

package com.example.cis183_finalproject_spencerfritz;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager
{

    private static final String PREF_NAME = "ShutTheBoxSession";
    private static final String KEY_EMAIL = "loggedInEmail";
    private final SharedPreferences preferences;

    public SessionManager(Context context)
    {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void login(String email)
    {
        preferences.edit().putString(KEY_EMAIL, email).apply();
    }

    public void logout()
    {
        preferences.edit().remove(KEY_EMAIL).apply();
    }

    public boolean isLoggedIn()
    {
        return preferences.contains(KEY_EMAIL);
    }

    public String getLoggedInEmail()
    {
        return preferences.getString(KEY_EMAIL, "");
    }
}