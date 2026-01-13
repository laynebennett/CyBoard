package com.cyboard.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FollowingAdapter extends RecyclerView.Adapter<FollowingAdapter.FollowViewHolder> {

    private final List<Follow> followingList;

    public FollowingAdapter(List<Follow> followingList) {
        this.followingList = followingList;
    }

    @NonNull
    @Override
    public FollowViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_follow, parent, false);
        return new FollowViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FollowViewHolder holder, int position) {
        holder.bind(followingList.get(position));
    }

    @Override
    public int getItemCount() {
        return followingList.size();
    }

    static class FollowViewHolder extends RecyclerView.ViewHolder {
        private final TextView usernameTextView;
        private final TextView followStatusTextView;

        FollowViewHolder(@NonNull View itemView) {
            super(itemView);
            usernameTextView = itemView.findViewById(R.id.username_text);
            followStatusTextView = itemView.findViewById(R.id.follow_status_text);
        }

        void bind(Follow follow) {
            String name = follow.getFollowing();
            if (name == null || name.length() == 0) {
                name = "Unknown user";
            }
            usernameTextView.setText(name);
            if (follow.isAccepted()) {
                followStatusTextView.setText("Following");
            } else {
                followStatusTextView.setText("Pending");
            }
        }
    }
}