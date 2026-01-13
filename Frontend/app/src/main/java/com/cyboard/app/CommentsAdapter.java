package com.cyboard.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CommentsAdapter extends RecyclerView.Adapter<CommentsAdapter.CommentViewHolder> {
    
    private List<Comment> commentsList;
    private CommentsActivity activity;
    
    public CommentsAdapter(List<Comment> commentsList, CommentsActivity activity) {
        this.commentsList = commentsList;
        this.activity = activity;
    }
    
    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_comment, parent, false);
        return new CommentViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        Comment comment = commentsList.get(position);
        holder.bind(comment);
    }
    
    @Override
    public int getItemCount() {
        return commentsList.size();
    }
    
    public class CommentViewHolder extends RecyclerView.ViewHolder {
        private TextView authorTextView;
        private TextView contentTextView;
        private TextView timestampTextView;
        private Button deleteButton;
        
        public CommentViewHolder(@NonNull View itemView) {
            super(itemView);
            authorTextView = itemView.findViewById(R.id.comment_author_text);
            contentTextView = itemView.findViewById(R.id.comment_content_text);
            deleteButton = itemView.findViewById(R.id.delete_comment_button);
            // Try to find timestamp TextView (may not exist in layout)
            timestampTextView = itemView.findViewById(R.id.comment_timestamp_text);
        }
        
        public void bind(Comment comment) {
            authorTextView.setText("By: " + comment.getAuthor());
            contentTextView.setText(comment.getContent());
            
            // Display timestamp if available
            if (timestampTextView != null) {
                String timestamp = comment.getTimestamp();
                if (timestamp != null && !timestamp.isEmpty()) {
                    timestampTextView.setText(formatTimestamp(timestamp));
                    timestampTextView.setVisibility(View.VISIBLE);
                } else {
                    timestampTextView.setVisibility(View.GONE);
                }
            }
            
            deleteButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    activity.deleteComment(comment.getId());
                }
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
