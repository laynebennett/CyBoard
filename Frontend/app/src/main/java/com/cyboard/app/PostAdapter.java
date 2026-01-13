package com.cyboard.app;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.view.animation.ScaleAnimation;
import android.view.animation.AnimationSet;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Adapter for displaying posts in a RecyclerView.
 * Handles binding post data to views, image loading with Picasso,
 * and managing user interactions like like, edit, and delete.
 * 
 * @author Aaryamann Dev Sharma
 * @version 1.0
 * @since Demo 2
 */
public class PostAdapter extends RecyclerView.Adapter<PostAdapter.PostViewHolder> {

    private List<Post> postsList;
    private HomeFeedActivity activity;
    private String loggedInUsername;
    private Set<Long> likedPostIds = new HashSet<>();
    private static final String SERVER_URL = "http://coms-3090-012.class.las.iastate.edu:8080";

    public PostAdapter(List<Post> postsList, HomeFeedActivity activity) {
        this.postsList = postsList;
        this.activity = activity;
        this.loggedInUsername = activity.getLoggedInUsername();
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.post_item, parent, false);
        return new PostViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        Post post = postsList.get(position);
        holder.bind(post);
    }

    @Override
    public int getItemCount() {
        return postsList.size();
    }

    class PostViewHolder extends RecyclerView.ViewHolder {
        private TextView contentTextView;
        private TextView authorTextView;
        private TextView timestampTextView;
        private TextView likesTextView;
        private TextView postTagsTextView;
        private View postTagsContainer;
        private ImageView postImageView;
        private Button cycloneLikeButton;
        private Button commentButton;
        private Button savedButton;
        private Button reportButton;
        private ImageButton editButton;
        private ImageButton deleteButton;
        private LinearLayout postActionsTop;

        public PostViewHolder(@NonNull View itemView) {
            super(itemView);
            contentTextView = itemView.findViewById(R.id.post_content);
            authorTextView = itemView.findViewById(R.id.post_author);
            timestampTextView = itemView.findViewById(R.id.post_timestamp);
            likesTextView = itemView.findViewById(R.id.post_likes);
            postTagsTextView = itemView.findViewById(R.id.post_tags);
            postTagsContainer = itemView.findViewById(R.id.post_tags_container);
            postImageView = itemView.findViewById(R.id.post_image);
            cycloneLikeButton = itemView.findViewById(R.id.cyclone_like_button);
            commentButton = itemView.findViewById(R.id.comment_button);
            savedButton = itemView.findViewById(R.id.saved_button);
            editButton = itemView.findViewById(R.id.edit_button);
            deleteButton = itemView.findViewById(R.id.delete_button);
            postActionsTop = itemView.findViewById(R.id.post_actions_top);
            reportButton = itemView.findViewById(R.id.report_button);

        }

        /**
         * Binds post data to the view holder.
         * Sets up text content, image loading with Picasso,
         * and configures click listeners for buttons.
         * 
         * @param post The post object containing data to display
         */
        public void bind(Post post) {
            // Apply theme to card
            ThemeManager.applyThemeToCard(itemView);
            
            // Make cards slightly opaque in light mode so they stand out on image background
            String theme = ThemeManager.getTheme(itemView.getContext());
            if (ThemeManager.THEME_LIGHT.equals(theme)) {
                itemView.setAlpha(0.98f);
            } else {
                itemView.setAlpha(1.0f);
            }
            
            // Apply theme to text views
            ThemeManager.applyThemeToTextView(contentTextView, true);
            ThemeManager.applyThemeToTextView(authorTextView, false);
            ThemeManager.applyThemeToTextView(timestampTextView, false);
            ThemeManager.applyThemeToTextView(likesTextView, false);
            if (postTagsTextView != null) {
                ThemeManager.applyThemeToTextView(postTagsTextView, false);
            }
            
            contentTextView.setText(post.getContent());
            authorTextView.setText("By: " + post.getAuthor());
            timestampTextView.setText("Type: " + post.getClassification());
            likesTextView.setText("Likes: " + post.getLikes());

            // Check if this is the logged-in user's post
            boolean isOwnPost = loggedInUsername != null && 
                               post.getAuthor() != null && 
                               post.getAuthor().equals(loggedInUsername);

            // Show/hide edit and delete buttons
            if (isOwnPost && postActionsTop != null) {
                postActionsTop.setVisibility(View.VISIBLE);
            } else if (postActionsTop != null) {
                postActionsTop.setVisibility(View.GONE);
            }

            // Check if post is already liked and update button appearance
            checkAndUpdateLikeStatus(post.getId());

            // Handle image display - only show if it's a valid backend image URL
            String imageURL = post.getImageURL();
            if (imageURL != null && !imageURL.isEmpty() && 
                !imageURL.equals("NO_IMAGE") && 
                !imageURL.equals("https://via.placeholder.com/300x200?text=No+Image") &&
                imageURL.startsWith("http://coms-3090-012.class.las.iastate.edu:8080/image/")) {
                postImageView.setVisibility(View.VISIBLE);
                Picasso.get()
                    .load(imageURL)
                    .placeholder(R.color.light_gray)
                    .error(R.color.light_gray)
                    .resize(0, 800) // Resize to max height 800px, maintain aspect ratio
                    .into(postImageView);
            } else {
                postImageView.setVisibility(View.GONE);
            }

            // Handle tags display
            List<String> tags = post.getTags();
            if (tags != null && !tags.isEmpty()) {
                postTagsContainer.setVisibility(View.VISIBLE);
                StringBuilder tagsText = new StringBuilder();
                for (int i = 0; i < tags.size(); i++) {
                    tagsText.append("#").append(tags.get(i));
                    if (i < tags.size() - 1) {
                        tagsText.append(", ");
                    }
                }
                postTagsTextView.setText(tagsText.toString());
            } else {
                postTagsContainer.setVisibility(View.GONE);
            }

            /* set up click listeners */
            // Author name click - navigate to user page
            authorTextView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    activity.navigateToUserPage(post.getAuthor(), post.getUserId());
                }
            });

            // Likes count click - navigate to likes activity to see who liked
            likesTextView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    activity.navigateToLikes(post.getId());
                }
            });

            boolean isCurrentlyLiked = likedPostIds.contains(post.getId());
            updateLikeButtonAppearance(post.getId(), isCurrentlyLiked);

            cycloneLikeButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean isLiked = likedPostIds.contains(post.getId());
                    
                    // Optimistically update UI
                    if (isLiked) {
                        likedPostIds.remove(post.getId());
                        updateLikeButtonAppearance(post.getId(), false);
                    } else {
                        likedPostIds.add(post.getId());
                        updateLikeButtonAppearance(post.getId(), true);
                    }
                    
                    animateLikeButton(v);
                    
                    // Toggle like on backend
                    activity.toggleLike(post.getId(), new HomeFeedActivity.LikeCallback() {
                        @Override
                        public void onSuccess() {
                            // Success - UI already updated
                        }

                        @Override
                        public void onError() {
                            // Revert UI on error
                            if (isLiked) {
                                likedPostIds.add(post.getId());
                                updateLikeButtonAppearance(post.getId(), true);
                            } else {
                                likedPostIds.remove(post.getId());
                                updateLikeButtonAppearance(post.getId(), false);
                            }
                            Toast.makeText(activity, "Failed to toggle like", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            });

            commentButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    activity.navigateToComments(post.getId());
                }
            });

            savedButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    activity.savePost(post.getId());
                }
            });

            editButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Verify ownership before editing
                    if (isOwnPost) {
                        showEditDialog(post);
                    } else {
                        Toast.makeText(activity, "You can only edit your own posts", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            deleteButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Verify ownership before deleting
                    if (isOwnPost) {
                        showDeleteConfirmationDialog(post);
                    } else {
                        Toast.makeText(activity, "You can only delete your own posts", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            reportButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    reportReason(post);
                }
            });
        }

        private void checkAndUpdateLikeStatus(Long postId) {
            activity.checkIfLiked(postId, new HomeFeedActivity.LikeStatusCallback() {
                @Override
                public void onResult(boolean isLiked) {
                    if (isLiked) {
                        likedPostIds.add(postId);
                    } else {
                        likedPostIds.remove(postId);
                    }

                    updateLikeButtonAppearance(postId, isLiked);
                }
            });
        }

        private void updateLikeButtonAppearance(Long postId, boolean isLiked) {
            if (cycloneLikeButton == null) {
                return;
            }

            if (isLiked) {
                cycloneLikeButton.setText("🌪️");
                cycloneLikeButton.setTextColor(ContextCompat.getColor(activity, R.color.is_red));
                cycloneLikeButton.setTextSize(28);
                cycloneLikeButton.setBackgroundResource(R.drawable.cyclone_like_filled_bg);
            } else {
                cycloneLikeButton.setText("🌪️");
                cycloneLikeButton.setTextColor(ContextCompat.getColor(activity, R.color.text_secondary));
                cycloneLikeButton.setTextSize(24);
                cycloneLikeButton.setBackgroundResource(android.R.color.transparent);
            }
        }

        private void animateLikeButton(View view) {
            AnimationSet animationSet = new AnimationSet(true);

            ScaleAnimation scaleAnimation = new ScaleAnimation(
                    1.0f, 1.3f,
                    1.0f, 1.3f,
                    Animation.RELATIVE_TO_SELF, 0.5f,
                    Animation.RELATIVE_TO_SELF, 0.5f
            );
            scaleAnimation.setDuration(200);

            RotateAnimation rotateAnimation = new RotateAnimation(
                    0f, 360f,
                    Animation.RELATIVE_TO_SELF, 0.5f,
                    Animation.RELATIVE_TO_SELF, 0.5f
            );
            rotateAnimation.setDuration(200);

            animationSet.addAnimation(scaleAnimation);
            animationSet.addAnimation(rotateAnimation);
            animationSet.setFillAfter(false);

            view.startAnimation(animationSet);
        }

        private void showDeleteConfirmationDialog(Post post) {
            AlertDialog.Builder builder = new AlertDialog.Builder(activity);
            builder.setTitle("Delete Post")
                    .setMessage("Are you sure you want to delete this post?")
                    .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            activity.deletePost(post.getId(), post.getAuthor());
                        }
                    })
                    .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.cancel();
                        }
                    });
            builder.create().show();
        }
    }

    private void showEditDialog(Post post) {
        // creeates an dialogue box for editing
        final EditText editText = new EditText(activity);
        editText.setText(post.getContent());
        editText.setHint("Enter new post content");
        editText.setMinLines(2);
        editText.setMaxLines(4);

        // Create the dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("Edit Post")
                .setView(editText)
                .setPositiveButton("Save :))", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String newContent = editText.getText().toString().trim();

                        if (!newContent.isEmpty()) {
                            // Pass the full post object to preserve all fields
                            activity.editPost(post.getId(), newContent, post);
                        } else {
                            Toast.makeText(activity, "Post content cannot be empty", Toast.LENGTH_SHORT).show();
                        }

                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override

                    public void onClick(DialogInterface dialog, int which) {
                        dialog.cancel();
                    }
                });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void reportReason(Post post) {
        final String[] reasons = {"Harassment or bullying", "Sexual content",
                "Hateful content", "Dangerous content", "Violent content"
        };
        final int[] selectedReason = {0};

        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("Report post")
                .setSingleChoiceItems(reasons, 0, (dialogInterface, i) -> {
                    selectedReason[0] = i;
                }).setPositiveButton("Report", (dialogInterface, i) -> {
                    String selectedChoice = reasons[selectedReason[0]];
                    activity.submitReport(post, selectedChoice);
                }).setNegativeButton("Cancel",
                        (dialogInterface, i) -> dialogInterface.dismiss());
                builder.create().show();
    }
    public boolean isAdmin(){
        return isAdmin();
    }
}
