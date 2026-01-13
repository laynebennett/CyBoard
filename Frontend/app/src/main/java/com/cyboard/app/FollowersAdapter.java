package com.cyboard.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FollowersAdapter extends RecyclerView.Adapter<FollowersAdapter.FollowViewHolder> {

    private final List<Follow> followersList;
    private final boolean isOwner;
    private final FollowersActivity host;

    public FollowersAdapter(List<Follow> followersList, boolean isOwner, FollowersActivity host) {
        this.followersList = followersList;
        this.isOwner = isOwner;
        this.host = host;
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
        Follow follow = followersList.get(position);
        holder.bind(follow, isOwner, host);
    }

    @Override
    public int getItemCount() {
        return followersList.size();
    }

    static class FollowViewHolder extends RecyclerView.ViewHolder {
        private final TextView usernameTextView;
        private final TextView followStatusTextView;
        private final Button btnAccept;
        private final Button btnDeny;
        private final Button btnRemove;

        FollowViewHolder(@NonNull View itemView) {
            super(itemView);
            usernameTextView    = itemView.findViewById(R.id.username_text);
            followStatusTextView= itemView.findViewById(R.id.follow_status_text);
            btnAccept           = itemView.findViewById(R.id.btn_accept);
            btnDeny             = itemView.findViewById(R.id.btn_deny);
            btnRemove           = itemView.findViewById(R.id.btn_remove);
        }

        void bind(Follow follow, boolean isOwner, FollowersActivity host) {
            String name = follow.getFollower();
            if (name == null || name.length() == 0) {
                name = "Unknown user";
            }
            usernameTextView.setText(name);

            if (follow.isAccepted()) {
                followStatusTextView.setText("Following");
            } else {
                followStatusTextView.setText("Pending");
            }

            if (isOwner) {
                if (follow.isPending()) {
                    if (btnAccept != null) btnAccept.setVisibility(View.VISIBLE);
                    if (btnDeny   != null) btnDeny.setVisibility(View.VISIBLE);
                    if (btnRemove != null) btnRemove.setVisibility(View.GONE);

                    if (btnAccept != null) {
                        btnAccept.setOnClickListener(v -> {
                            if (host != null) {
                                host.acceptFollow(follow.getId());
                            }
                        });
                    }
                    if (btnDeny != null) {
                        btnDeny.setOnClickListener(v -> {
                            if (host != null) {
                                host.denyFollow(follow.getId());
                            }
                        });
                    }
                } else {
                    if (btnAccept != null) btnAccept.setVisibility(View.GONE);
                    if (btnDeny   != null) btnDeny.setVisibility(View.GONE);
                    if (btnRemove != null) btnRemove.setVisibility(View.VISIBLE);

                    if (btnRemove != null) {
                        btnRemove.setOnClickListener(v -> {
                            if (host != null) {
                                host.removeFollower(follow.getId());
                            }
                        });
                    }
                }
            } else {
                if (btnAccept != null) btnAccept.setVisibility(View.GONE);
                if (btnDeny   != null) btnDeny.setVisibility(View.GONE);
                if (btnRemove != null) btnRemove.setVisibility(View.GONE);
            }
        }
    }
}