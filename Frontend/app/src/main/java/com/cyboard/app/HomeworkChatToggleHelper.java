package com.cyboard.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Helper class to attach a floating action button for homework chat
 * Similar to PostToggleHelper pattern
 */
public final class HomeworkChatToggleHelper {

    private HomeworkChatToggleHelper() { }

    /**
     * Attaches a floating homework chat button to the activity
     * 
     * @param activity the activity to attach the button to
     */
    public static void attach(@NonNull AppCompatActivity activity) {
        ViewGroup root = activity.findViewById(android.R.id.content);
        if (root == null) {
            return;
        }
        // Don't add if already exists
        if (root.findViewById(R.id.homework_chat_toggle_container) != null) {
            return;
        }
        View overlay = LayoutInflater.from(activity).inflate(R.layout.layout_homework_chat_toggle, root, false);
        root.addView(overlay);

        View toggleButton = overlay.findViewById(R.id.homework_chat_toggle_button);
        toggleButton.setOnClickListener(v -> openHomeworkChat(activity));
        
        // Make button draggable
        DraggableButtonHelper.makeDraggable(toggleButton, "homework_chat_toggle", root);
    }

    /**
     * Opens the homework chat activity
     * 
     * @param activity the current activity
     */
    private static void openHomeworkChat(@NonNull AppCompatActivity activity) {
        // Get username from SharedPreferences or Intent
        String username = null;
        if (activity instanceof HomeFeedActivity) {
            username = ((HomeFeedActivity) activity).getLoggedInUsername();
        }
        
        if (username == null || username.isEmpty()) {
            SharedPreferences prefs = activity.getSharedPreferences("auth", android.content.Context.MODE_PRIVATE);
            username = prefs.getString("username", null);
        }
        
        if (username == null || username.isEmpty()) {
            android.widget.Toast.makeText(activity, "Please log in first", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        
        Intent intent = new Intent(activity, HomeworkChatActivity.class);
        intent.putExtra("USERNAME", username);
        activity.startActivity(intent);
    }
}




