package com.example.busloc8.utils;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import com.example.busloc8.ActivityForAdministrator;
import com.example.busloc8.DriverMainPage;
import com.example.busloc8.activities.ActivityForFragments;
import com.example.busloc8.login.UserTypeActivity;

public final class SessionManager {

    private static final String PREF_NAME = "Users";

    private SessionManager() {}

    public static void saveSession(Context context,
                                   String token,
                                   String email,
                                   String fullName,
                                   int userType,
                                   String assignedBus) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        editor.putBoolean("IsLoggedIn", true);
        editor.putString("TOKEN", token);
        editor.putString("userName", email);
        editor.putString("email", email);
        editor.putString("fullName", fullName != null ? fullName : "");
        editor.putInt("UserType", userType);
        editor.putString("AssignedBus", assignedBus != null && !assignedBus.isEmpty() ? assignedBus : "08");
        editor.apply();
    }

    public static boolean isLoggedIn(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getBoolean("IsLoggedIn", false) && sp.getInt("UserType", 0) > 0;
    }

    @Nullable
    public static Intent getDashboardIntent(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        if (!sp.getBoolean("IsLoggedIn", false)) {
            return null;
        }
        int userType = sp.getInt("UserType", 0);
        Intent intent;
        if (userType == 1) {
            intent = new Intent(context, ActivityForFragments.class);
        } else if (userType == 2) {
            intent = new Intent(context, DriverMainPage.class);
            intent.putExtra("busNumber", sp.getString("AssignedBus", "08"));
            intent.putExtra("driverEmail", sp.getString("email", "driver@ace.edu"));
        } else if (userType == 3) {
            intent = new Intent(context, ActivityForAdministrator.class);
        } else {
            return null;
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        return intent;
    }

    public static void logout(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().clear().putBoolean("IsLoggedIn", false).apply();

        Intent intent = new Intent(context, UserTypeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }
}
