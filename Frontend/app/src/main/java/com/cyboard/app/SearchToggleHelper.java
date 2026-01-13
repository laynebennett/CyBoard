package com.cyboard.app;

import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

/**
 * Injects a floating toggle button into any activity so the search overlay can be opened anywhere.
 * The button is draggable and automatically adjusts position to avoid chat input boxes.
 */
public final class SearchToggleHelper {

    private static final String BUTTON_ID = "search_toggle";
    private static final String PREFS_NAME = "draggable_buttons";
    private static final int CHAT_INPUT_HEIGHT_DP = 80; // Approximate height of chat input area

    private SearchToggleHelper() { }

    public static void attach(@NonNull AppCompatActivity activity) {
        ViewGroup root = activity.findViewById(android.R.id.content);
        if (root == null) {
            return;
        }
        if (root.findViewById(R.id.search_toggle_container) != null) {
            return;
        }
        View overlay = LayoutInflater.from(activity).inflate(R.layout.layout_search_toggle, root, false);
        root.addView(overlay);

        View toggleButton = overlay.findViewById(R.id.search_toggle_button);
        toggleButton.setOnClickListener(v -> toggleSearchSheet(activity));
        
        // Check if this is a chat activity
        boolean isChatActivity = activity instanceof HomeworkChatActivity 
                              || activity instanceof GroupChatActivity 
                              || activity instanceof DmActivity;
        
        // Make button draggable with bottom safe area for chat activities
        if (isChatActivity) {
            // Convert dp to pixels for bottom safe area
            float density = toggleButton.getContext().getResources().getDisplayMetrics().density;
            int bottomSafeAreaPx = (int) (CHAT_INPUT_HEIGHT_DP * density);
            DraggableButtonHelper.makeDraggable(toggleButton, BUTTON_ID, root, bottomSafeAreaPx);
        } else {
            DraggableButtonHelper.makeDraggable(toggleButton, BUTTON_ID, root);
        }
        
        // Adjust position if in chat activity to avoid covering input box
        // Use post() to ensure layout is measured first
        root.post(() -> adjustPositionForChatActivity(activity, toggleButton, root));
    }

    /**
     * Adjusts the search button position if the activity is a chat activity
     * to avoid covering the chat input box at the bottom
     */
    private static void adjustPositionForChatActivity(@NonNull AppCompatActivity activity, 
                                                     @NonNull View button, 
                                                     @NonNull ViewGroup root) {
        // Check if this is a chat activity
        boolean isChatActivity = activity instanceof HomeworkChatActivity 
                              || activity instanceof GroupChatActivity 
                              || activity instanceof DmActivity;
        
        if (!isChatActivity) {
            return;
        }
        
        // Check if position is already saved (user has moved it manually)
        SharedPreferences prefs = button.getContext().getSharedPreferences(PREFS_NAME, 0);
        int savedX = prefs.getInt(BUTTON_ID + "_x", -1);
        int savedY = prefs.getInt(BUTTON_ID + "_y", -1);
        
        // If user hasn't manually positioned it, adjust default position
        if (savedX == -1 || savedY == -1) {
            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) button.getLayoutParams();
            if (params != null) {
                // Convert dp to pixels
                float density = button.getContext().getResources().getDisplayMetrics().density;
                int chatInputHeightPx = (int) (CHAT_INPUT_HEIGHT_DP * density);
                
                // Position button higher up to avoid chat input
                // Default is bottom|start with 20dp margin
                // We'll position it higher, leaving space for chat input
                int defaultMargin = (int) (20 * density);
                params.leftMargin = defaultMargin;
                
                // Calculate safe Y position (above chat input area)
                int parentHeight = root.getHeight();
                if (parentHeight > 0) {
                    // Position button above the chat input area
                    params.topMargin = parentHeight - button.getHeight() - chatInputHeightPx - defaultMargin;
                } else {
                    // If parent height not available yet, use a default higher position
                    params.topMargin = (int) (200 * density); // Position higher up
                }
                
                params.gravity = 0; // Remove gravity for absolute positioning
                button.setLayoutParams(params);
                
                // Save this adjusted position
                prefs.edit()
                    .putInt(BUTTON_ID + "_x", params.leftMargin)
                    .putInt(BUTTON_ID + "_y", params.topMargin)
                    .apply();
            }
        } else {
            // User has manually positioned it, but check if it's too low and might cover chat input
            float density = button.getContext().getResources().getDisplayMetrics().density;
            int chatInputHeightPx = (int) (CHAT_INPUT_HEIGHT_DP * density);
            int parentHeight = root.getHeight();
            
            if (parentHeight > 0 && savedY > parentHeight - chatInputHeightPx - button.getHeight()) {
                // Button is too low, adjust it up
                FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) button.getLayoutParams();
                if (params != null) {
                    int safeY = parentHeight - button.getHeight() - chatInputHeightPx - (int)(20 * density);
                    params.topMargin = safeY;
                    button.setLayoutParams(params);
                    
                    // Update saved position
                    prefs.edit()
                        .putInt(BUTTON_ID + "_y", safeY)
                        .apply();
                }
            }
        }
    }

    private static void toggleSearchSheet(@NonNull AppCompatActivity activity) {
        FragmentManager fm = activity.getSupportFragmentManager();
        Fragment existing = fm.findFragmentByTag(SearchOverlaySheet.TAG);
        if (existing instanceof SearchOverlaySheet && existing.isVisible()) {
            ((SearchOverlaySheet) existing).dismissAllowingStateLoss();
        } else {
            SearchOverlaySheet.newInstance().show(fm, SearchOverlaySheet.TAG);
        }
    }
}

