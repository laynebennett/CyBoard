package com.cyboard.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;

import java.util.List;

/**
 * Adapter for swipeable post cards in Tinder-style view
 */
public class SwipeablePostAdapter extends RecyclerView.Adapter<SwipeablePostAdapter.SwipeableViewHolder> {

    private List<Post> posts;
    private HomeFeedActivity activity;
    private String loggedInUsername;

    public SwipeablePostAdapter(List<Post> posts, HomeFeedActivity activity) {
        this.posts = posts;
        this.activity = activity;
        this.loggedInUsername = activity.getLoggedInUsername();
    }

    @NonNull
    @Override
    public SwipeableViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_swipeable_post, parent, false);
        return new SwipeableViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SwipeableViewHolder holder, int position) {
        if (posts == null || position >= posts.size()) {
            return;
        }
        Post post = posts.get(position);
        holder.bind(post);
    }

    @Override
    public int getItemCount() {
        return posts != null ? posts.size() : 0;
    }

    public void updatePosts(List<Post> newPosts) {
        this.posts = newPosts;
        notifyDataSetChanged();
    }

    class SwipeableViewHolder extends RecyclerView.ViewHolder {
        private TextView authorTextView;
        private TextView timestampTextView;
        private ImageView imageView;
        private TextView contentTextView;
        private TextView tagsTextView;
        private TextView likesTextView;
        private TextView commentsTextView;

        SwipeableViewHolder(@NonNull View itemView) {
            super(itemView);
            authorTextView = itemView.findViewById(R.id.swipe_post_author);
            timestampTextView = itemView.findViewById(R.id.swipe_post_timestamp);
            imageView = itemView.findViewById(R.id.swipe_post_image);
            contentTextView = itemView.findViewById(R.id.swipe_post_content);
            tagsTextView = itemView.findViewById(R.id.swipe_post_tags);
            likesTextView = itemView.findViewById(R.id.swipe_post_likes);
            commentsTextView = itemView.findViewById(R.id.swipe_post_comments);
        }

        void bind(Post post) {
            authorTextView.setText("By: " + post.getAuthor());
            
            // Set timestamp
            String timestamp = post.getTimestamp();
            if (timestamp != null && !timestamp.isEmpty()) {
                timestampTextView.setText(formatTimestamp(timestamp));
            } else {
                String classification = post.getClassification();
                if (classification != null && !classification.isEmpty()) {
                    timestampTextView.setText("Type: " + classification);
                } else {
                    timestampTextView.setText("");
                }
            }
            
            contentTextView.setText(post.getContent());
            likesTextView.setText("❤️ " + post.getLikes());
            
            String imageURL = post.getImageURL();
            if (imageURL != null && !imageURL.isEmpty() && 
                !imageURL.equals("NO_IMAGE") && 
                !imageURL.equals("https://via.placeholder.com/300x200?text=No+Image") &&
                imageURL.startsWith("http://coms-3090-012.class.las.iastate.edu:8080/image/")) {
                imageView.setVisibility(View.VISIBLE);
                Picasso.get()
                    .load(imageURL)
                    .placeholder(R.color.light_gray)
                    .error(R.color.light_gray)
                    .resize(0, 800) // Resize to max height 800px, maintain aspect ratio
                    .into(imageView);
            } else {
                imageView.setVisibility(View.GONE);
            }
            
            List<String> tags = post.getTags();
            if (tags != null && !tags.isEmpty()) {
                StringBuilder tagsText = new StringBuilder();
                for (int i = 0; i < tags.size(); i++) {
                    tagsText.append("#").append(tags.get(i));
                    if (i < tags.size() - 1) {
                        tagsText.append(" ");
                    }
                }
                tagsTextView.setText(tagsText.toString());
                tagsTextView.setVisibility(View.VISIBLE);
            } else {
                tagsTextView.setVisibility(View.GONE);
            }
            
            authorTextView.setOnClickListener(v -> {
                activity.navigateToUserPage(post.getAuthor(), post.getUserId());
            });
            
            likesTextView.setOnClickListener(v -> {
                activity.navigateToLikes(post.getId());
            });
            
            commentsTextView.setOnClickListener(v -> {
                activity.navigateToComments(post.getId());
            });
        }
        
        /**
         * Format timestamp string from backend
         */
        private String formatTimestamp(String timestampStr) {
            if (timestampStr == null || timestampStr.isEmpty()) {
                return "";
            }
            
            try {
                if (timestampStr.contains("T")) {
                    String[] parts = timestampStr.split("T");
                    if (parts.length == 2) {
                        String date = parts[0];
                        String time = parts[1];
                        if (time.contains(".")) {
                            time = time.substring(0, time.indexOf("."));
                        }
                        String[] dateParts = date.split("-");
                        if (dateParts.length == 3) {
                            int year = Integer.parseInt(dateParts[0]);
                            int month = Integer.parseInt(dateParts[1]);
                            int day = Integer.parseInt(dateParts[2]);
                            
                            String[] timeParts = time.split(":");
                            int hour = Integer.parseInt(timeParts[0]);
                            int minute = Integer.parseInt(timeParts[1]);
                            
                            String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                                                   "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
                            String monthName = monthNames[month - 1];
                            
                            String amPm = "AM";
                            if (hour >= 12) {
                                amPm = "PM";
                                if (hour > 12) hour -= 12;
                            }
                            if (hour == 0) hour = 12;
                            
                            return String.format("%s %d, %d %d:%02d %s", monthName, day, year, hour, minute, amPm);
                        }
                    }
                }
                return timestampStr.length() > 16 ? timestampStr.substring(0, 16) : timestampStr;
            } catch (Exception e) {
                return timestampStr.length() > 16 ? timestampStr.substring(0, 16) : timestampStr;
            }
        }
    }
}
