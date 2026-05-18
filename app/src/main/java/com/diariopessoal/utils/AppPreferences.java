package com.diariopessoal.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

public class AppPreferences {
    private static final String PREF_NAME = "diario_prefs";
    private static final String KEY_TEXT_COLOR = "text_color";
    private static final String KEY_BG_COLOR = "bg_color";

    public static void setTextColor(Context context, int color) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit();
        editor.putInt(KEY_TEXT_COLOR, color);
        editor.apply();
    }

    public static int getTextColor(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getInt(KEY_TEXT_COLOR, Color.BLACK);
    }

    public static void setBgColor(Context context, String colorHex) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit();
        editor.putString(KEY_BG_COLOR, colorHex);
        editor.apply();
    }

    public static String getBgColor(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getString(KEY_BG_COLOR, "DEFAULT");
    }

    public static void resetDefaults(Context context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit().clear().apply();
    }
}
