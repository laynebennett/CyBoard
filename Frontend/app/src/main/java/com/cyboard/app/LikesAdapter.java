package com.cyboard.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class LikesAdapter extends RecyclerView.Adapter<LikesAdapter.LikeViewHolder> {
    
    private List<Like> likesList;
    
    public LikesAdapter(List<Like> likesList) {
        this.likesList = likesList;
    }
    
    @NonNull
    @Override
    public LikeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_like, parent, false);
        return new LikeViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull LikeViewHolder holder, int position) {
        Like like = likesList.get(position);
        holder.bind(like);
    }
    
    @Override
    public int getItemCount() {
        return likesList.size();
    }
    
    public static class LikeViewHolder extends RecyclerView.ViewHolder {
        private TextView usernameTextView;
        private TextView likeStatusTextView;
        
        public LikeViewHolder(@NonNull View itemView) {
            super(itemView);
            usernameTextView = itemView.findViewById(R.id.username_text);
            likeStatusTextView = itemView.findViewById(R.id.like_status_text);
        }
        
        public void bind(Like like) {
            usernameTextView.setText(like.getUsername());
            likeStatusTextView.setText(like.isLiked() ? "Liked" : "Not Liked");
        }
    }
}
