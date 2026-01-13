package com.cyboard.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

public final class PostToggleHelper {

    private PostToggleHelper() { }

    public static void attach(@NonNull AppCompatActivity activity) {
        ViewGroup root = activity.findViewById(android.R.id.content);
        if (root == null) {
            return;
        }
        if (root.findViewById(R.id.post_toggle_container) != null) {
            return;
        }
        View overlay = LayoutInflater.from(activity).inflate(R.layout.layout_post_toggle, root, false);
        root.addView(overlay);

        View toggleButton = overlay.findViewById(R.id.post_toggle_button);
        toggleButton.setOnClickListener(v -> togglePostSheet(activity));
    }

    private static void togglePostSheet(@NonNull AppCompatActivity activity) {
        FragmentManager fm = activity.getSupportFragmentManager();
        Fragment existing = fm.findFragmentByTag(PostCreationSheet.TAG);
        if (existing instanceof PostCreationSheet && existing.isVisible()) {
            ((PostCreationSheet) existing).dismissAllowingStateLoss();
        } else {
            PostCreationSheet.newInstance().show(fm, PostCreationSheet.TAG);
        }
    }
}

