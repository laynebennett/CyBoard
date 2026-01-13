package com.cyboard.app;

import android.content.SharedPreferences;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

/**
 * Helper class to make floating buttons draggable
 * Allows buttons to be moved around the screen by dragging
 */
public class DraggableButtonHelper {

    private static final String PREFS_NAME = "draggable_buttons";
    
    /**
     * Makes a button draggable and saves its position
     * 
     * @param button the button view to make draggable
     * @param buttonId unique identifier for saving position
     * @param parent the parent container (FrameLayout)
     */
    public static void makeDraggable(@NonNull View button, @NonNull String buttonId, @NonNull ViewGroup parent) {
        makeDraggable(button, buttonId, parent, 0);
    }
    
    /**
     * Makes a button draggable with a bottom safe area to avoid specific regions (e.g., chat input)
     * 
     * @param button the button view to make draggable
     * @param buttonId unique identifier for saving position
     * @param parent the parent container (FrameLayout)
     * @param bottomSafeAreaPx bottom safe area in pixels (button won't be draggable below this)
     */
    public static void makeDraggable(@NonNull View button, @NonNull String buttonId, @NonNull ViewGroup parent, int bottomSafeAreaPx) {
        if (!(parent instanceof FrameLayout)) {
            return;
        }
        
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) button.getLayoutParams();
        if (params == null) {
            return;
        }
        
        // Load saved position
        SharedPreferences prefs = button.getContext().getSharedPreferences(PREFS_NAME, 0);
        int savedX = prefs.getInt(buttonId + "_x", -1);
        int savedY = prefs.getInt(buttonId + "_y", -1);
        
        // Set initial position if not saved
        if (savedX == -1 || savedY == -1) {
            // Use default margins from layout
            if (params.leftMargin == 0 && params.topMargin == 0) {
                params.leftMargin = 20;
                params.topMargin = 20;
            }
        } else {
            params.leftMargin = savedX;
            params.topMargin = savedY;
        }
        
        // Remove layout_gravity since we're using absolute positioning
        params.gravity = 0;
        button.setLayoutParams(params);
        
        // Make button draggable with bottom safe area
        button.setOnTouchListener(new DraggableTouchListener(button, buttonId, parent, bottomSafeAreaPx));
    }
    
    /**
     * Touch listener that handles dragging
     */
    private static class DraggableTouchListener implements View.OnTouchListener {
        private View button;
        private String buttonId;
        private ViewGroup parent;
        private int bottomSafeAreaPx;
        private float dX, dY;
        private boolean isDragging = false;
        private long lastClickTime = 0;
        private static final long CLICK_DELAY = 200; // milliseconds
        
        DraggableTouchListener(View button, String buttonId, ViewGroup parent) {
            this(button, buttonId, parent, 0);
        }
        
        DraggableTouchListener(View button, String buttonId, ViewGroup parent, int bottomSafeAreaPx) {
            this.button = button;
            this.buttonId = buttonId;
            this.parent = parent;
            this.bottomSafeAreaPx = bottomSafeAreaPx;
        }
        
        @Override
        public boolean onTouch(View view, MotionEvent event) {
            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) button.getLayoutParams();
            if (params == null) return false;
            
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    // Calculate offset from touch point to button's top-left corner
                    dX = event.getRawX() - view.getX();
                    dY = event.getRawY() - view.getY();
                    isDragging = false;
                    lastClickTime = System.currentTimeMillis();
                    // Return false to allow click listener to work
                    return false;
                    
                case MotionEvent.ACTION_MOVE:
                    // Get parent's screen position
                    int[] parentLocation = new int[2];
                    parent.getLocationOnScreen(parentLocation);
                    
                    // Calculate new position relative to parent
                    float newX = event.getRawX() - parentLocation[0] - dX;
                    float newY = event.getRawY() - parentLocation[1] - dY;
                    
                    // Check if movement is significant
                    float dx = Math.abs(newX - params.leftMargin);
                    float dy = Math.abs(newY - params.topMargin);
                    
                    if (dx > 10 || dy > 10) {
                        isDragging = true;
                        
                        // Constrain to parent bounds
                        int maxX = parent.getWidth() - button.getWidth();
                        int maxY = parent.getHeight() - button.getHeight() - bottomSafeAreaPx;
                        
                        newX = Math.max(0, Math.min(newX, maxX));
                        newY = Math.max(0, Math.min(newY, maxY));
                        
                        params.leftMargin = (int) newX;
                        params.topMargin = (int) newY;
                        button.setLayoutParams(params);
                        // Consume the event if dragging
                        return true;
                    }
                    // Don't consume if not dragging significantly
                    return false;
                    
                case MotionEvent.ACTION_UP:
                    if (isDragging) {
                        // Save position
                        SharedPreferences prefs = button.getContext().getSharedPreferences(PREFS_NAME, 0);
                        prefs.edit()
                            .putInt(buttonId + "_x", params.leftMargin)
                            .putInt(buttonId + "_y", params.topMargin)
                            .apply();
                        
                        // Don't trigger click if we were dragging
                        return true;
                    } else {
                        // It was a click, let the click listener handle it
                        // Return false to allow click event to propagate
                        return false;
                    }
                    
                case MotionEvent.ACTION_CANCEL:
                    return false;
            }
            return false;
        }
    }
}

