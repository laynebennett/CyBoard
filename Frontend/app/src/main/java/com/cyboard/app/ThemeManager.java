package com.cyboard.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.TextView;

public class ThemeManager {
    private static final String PREFS_NAME = "theme_prefs";
    private static final String KEY_THEME = "theme_mode";
    
    public static final String THEME_DARK = "dark";
    public static final String THEME_LIGHT = "light";
    
    public static String getTheme(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_THEME, THEME_DARK);
    }
    
    public static void setTheme(Context context, String theme) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_THEME, theme).apply();
    }
    
    public static int getBackgroundColor(Context context) {
        String theme = getTheme(context);
        if (THEME_LIGHT.equals(theme)) {
            return context.getResources().getColor(R.color.light_bg, null);
        }
        return context.getResources().getColor(R.color.dark_bg, null);
    }
    
    public static Drawable getBackgroundDrawable(Context context) {
        String theme = getTheme(context);
        if (THEME_LIGHT.equals(theme)) {
            // Use ISU wall image for light mode
            try {
                // Try PNG first
                int resId = context.getResources().getIdentifier("isu_wall", "drawable", context.getPackageName());
                if (resId != 0) {
                    return context.getResources().getDrawable(resId, null);
                }
                // Try JPG as fallback
                resId = context.getResources().getIdentifier("isu_wall", "drawable", context.getPackageName());
                if (resId != 0) {
                    return context.getResources().getDrawable(resId, null);
                }
            } catch (Exception e) {
                // Fallback to color if image not found
            }
        }
        return null;
    }
    
    public static int getCardBackgroundColor(Context context) {
        String theme = getTheme(context);
        if (THEME_LIGHT.equals(theme)) {
            // Use semi-transparent white for light mode so posts stand out on image background
            return context.getResources().getColor(R.color.light_card_bg, null);
        }
        return context.getResources().getColor(R.color.card_bg, null);
    }
    
    public static int getTextPrimaryColor(Context context) {
        String theme = getTheme(context);
        if (THEME_LIGHT.equals(theme)) {
            return context.getResources().getColor(R.color.light_text_primary, null);
        }
        return context.getResources().getColor(R.color.text_primary, null);
    }
    
    public static int getTextSecondaryColor(Context context) {
        String theme = getTheme(context);
        if (THEME_LIGHT.equals(theme)) {
            return context.getResources().getColor(R.color.light_text_secondary, null);
        }
        return context.getResources().getColor(R.color.text_secondary, null);
    }
    
    public static void applyThemeToView(View view) {
        Context context = view.getContext();
        view.setBackgroundColor(getBackgroundColor(context));
    }
    
    public static void applyThemeToCard(View cardView) {
        Context context = cardView.getContext();
        cardView.setBackgroundColor(getCardBackgroundColor(context));
    }
    
    public static void applyThemeToTextView(TextView textView, boolean isPrimary) {
        if (textView == null) return;
        Context context = textView.getContext();
        if (isPrimary) {
            textView.setTextColor(getTextPrimaryColor(context));
        } else {
            textView.setTextColor(getTextSecondaryColor(context));
        }
    }
}




