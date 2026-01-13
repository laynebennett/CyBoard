package com.cyboard.app;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.cyboard.app.Post;

import java.util.List;

/**
 * Custom view that allows swiping posts left and right
 */
public class SwipeablePostView extends FrameLayout {

    private static final float SWIPE_THRESHOLD = 0.3f; // 30% of screen width
    private static final int ANIMATION_DURATION = 300;
    
    private float downX, downY;
    private float lastX, lastY;
    private boolean isDragging = false;
    private View currentCard;
    private SwipeListener swipeListener;
    
    private TextView likeOverlay;
    private TextView nopeOverlay;
    
    private Interpolator interpolator = new AccelerateDecelerateInterpolator();
    private Interpolator overshootInterpolator = new OvershootInterpolator();

    public interface SwipeListener {
        void onSwipeRight(); // Get related posts
        void onSwipeLeft();  // Get new posts
    }

    public SwipeablePostView(@NonNull Context context) {
        super(context);
        init();
    }

    public SwipeablePostView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SwipeablePostView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setClipChildren(false);
        setClipToPadding(false);
        createOverlays();
    }
    
    private void createOverlays() {
        // Create green like overlay (cyclone/checkmark)
        likeOverlay = new TextView(getContext());
        likeOverlay.setText("✓");
        likeOverlay.setTextSize(100);
        likeOverlay.setTextColor(Color.parseColor("#4CAF50"));
        likeOverlay.setGravity(Gravity.CENTER);
        likeOverlay.setAlpha(0f);
        likeOverlay.setRotation(-30f);
        likeOverlay.setScaleX(0.5f);
        likeOverlay.setScaleY(0.5f);
        likeOverlay.setTypeface(null, android.graphics.Typeface.BOLD);
        
        FrameLayout.LayoutParams likeParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        );
        likeParams.gravity = Gravity.CENTER;
        likeOverlay.setLayoutParams(likeParams);
        addView(likeOverlay);
        
        // Create red nope overlay (X)
        nopeOverlay = new TextView(getContext());
        nopeOverlay.setText("✕");
        nopeOverlay.setTextSize(100);
        nopeOverlay.setTextColor(Color.parseColor("#F44336"));
        nopeOverlay.setGravity(Gravity.CENTER);
        nopeOverlay.setAlpha(0f);
        nopeOverlay.setRotation(30f);
        nopeOverlay.setScaleX(0.5f);
        nopeOverlay.setScaleY(0.5f);
        nopeOverlay.setTypeface(null, android.graphics.Typeface.BOLD);
        
        FrameLayout.LayoutParams nopeParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        );
        nopeParams.gravity = Gravity.CENTER;
        nopeOverlay.setLayoutParams(nopeParams);
        addView(nopeOverlay);
    }

    public void setSwipeListener(SwipeListener listener) {
        this.swipeListener = listener;
    }

    public void setCurrentCard(View card) {
        // Remove existing card (but keep overlays)
        if (currentCard != null && currentCard.getParent() == this) {
            removeView(currentCard);
        }
        this.currentCard = card;
        if (card != null) {
            // Reset card state
            card.setTranslationX(0f);
            card.setRotation(0f);
            card.setAlpha(1f);
            // Add card before overlays so overlays appear on top
            addView(card, 0);
            
            // Hide overlays
            likeOverlay.setAlpha(0f);
            likeOverlay.setScaleX(0.5f);
            likeOverlay.setScaleY(0.5f);
            nopeOverlay.setAlpha(0f);
            nopeOverlay.setScaleX(0.5f);
            nopeOverlay.setScaleY(0.5f);
        }
    }
    
    private Post currentPost;
    private SwipeablePostView.PostActionListener postActionListener;
    private TextView currentLikesView; // Store reference to current likes TextView
    
    public interface PostActionListener {
        void onPassClicked(Post post);
        void onLikeClicked(Post post);
        void onCommentsClicked(Post post);
        void onLikesClicked(Post post);
        void onShuffleClicked();
    }
    
    public void setPostActionListener(PostActionListener listener) {
        this.postActionListener = listener;
    }
    
    // Method to update like count in the current view
    public void updateLikeCount(int newCount) {
        if (currentLikesView != null && currentPost != null) {
            currentPost.setLikes(newCount);
            currentLikesView.setText("❤️ " + newCount);
        }
    }
    
    public void showPost(Post post) {
        if (post == null) return;
        this.currentPost = post;
        
        // Inflate the swipeable post card layout
        android.view.LayoutInflater inflater = android.view.LayoutInflater.from(getContext());
        View cardView = inflater.inflate(R.layout.item_swipeable_post, this, false);
        
        // Bind post data to the card view
        TextView authorView = cardView.findViewById(R.id.swipe_post_author);
        TextView timestampView = cardView.findViewById(R.id.swipe_post_timestamp);
        TextView contentView = cardView.findViewById(R.id.swipe_post_content);
        TextView likesView = cardView.findViewById(R.id.swipe_post_likes);
        TextView commentsView = cardView.findViewById(R.id.swipe_post_comments);
        TextView tagsView = cardView.findViewById(R.id.swipe_post_tags);
        ImageView imageView = cardView.findViewById(R.id.swipe_post_image);
        android.widget.Button passButton = cardView.findViewById(R.id.swipe_post_pass_button);
        android.widget.Button likeButton = cardView.findViewById(R.id.swipe_post_like_button);
        android.widget.ImageButton shuffleButton = cardView.findViewById(R.id.swipe_post_shuffle_button);
        
        // Store reference to likes view for updating
        currentLikesView = likesView;
        
        if (authorView != null) authorView.setText("By: " + post.getAuthor());
        if (contentView != null) contentView.setText(post.getContent());
        if (likesView != null) likesView.setText("❤️ " + post.getLikes());
        
        // Set timestamp
        if (timestampView != null) {
            String timestamp = post.getTimestamp();
            if (timestamp != null && !timestamp.isEmpty()) {
                timestampView.setText(formatTimestamp(timestamp));
            } else {
                timestampView.setText("");
            }
        }
        
        // Load tags
        if (tagsView != null) {
            List<String> tags = post.getTags();
            if (tags != null && !tags.isEmpty()) {
                StringBuilder tagsText = new StringBuilder();
                for (int i = 0; i < tags.size(); i++) {
                    tagsText.append("#").append(tags.get(i));
                    if (i < tags.size() - 1) tagsText.append(" ");
                }
                tagsView.setText(tagsText.toString());
                tagsView.setVisibility(View.VISIBLE);
            } else {
                tagsView.setVisibility(View.GONE);
            }
        }
        
        // Load image - only show if it's a valid backend image URL
        if (imageView != null) {
            String imageURL = post.getImageURL();
            if (imageURL != null && !imageURL.isEmpty() && 
                !imageURL.equals("NO_IMAGE") && 
                !imageURL.equals("https://via.placeholder.com/300x200?text=No+Image") &&
                imageURL.startsWith("http://coms-3090-012.class.las.iastate.edu:8080/image/")) {
                imageView.setVisibility(View.VISIBLE);
                com.squareup.picasso.Picasso.get()
                    .load(imageURL)
                    .placeholder(R.color.light_gray)
                    .error(R.color.light_gray)
                    .resize(0, 800) // Resize to max height 800px, maintain aspect ratio
                    .into(imageView);
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
        
        // Setup button listeners
        if (passButton != null) {
            passButton.setOnClickListener(v -> {
                if (postActionListener != null) {
                    postActionListener.onPassClicked(post);
                }
            });
        }
        
        if (likeButton != null) {
            likeButton.setOnClickListener(v -> {
                if (postActionListener != null) {
                    postActionListener.onLikeClicked(post);
                }
            });
        }
        
        if (shuffleButton != null) {
            shuffleButton.setOnClickListener(v -> {
                if (postActionListener != null) {
                    postActionListener.onShuffleClicked();
                }
            });
        }
        
        // Hide comments view - only show Pass and Like buttons
        if (commentsView != null) {
            commentsView.setVisibility(View.GONE);
        }
        
        // Make likes view non-clickable and just display count
        if (likesView != null) {
            likesView.setClickable(false);
            likesView.setFocusable(false);
        }
        
        // Set the card
        setCurrentCard(cardView);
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

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (currentCard == null) return false;
        
        switch (ev.getAction()) {
            case MotionEvent.ACTION_DOWN:
                downX = ev.getX();
                downY = ev.getY();
                lastX = downX;
                lastY = downY;
                isDragging = false;
                return false; // Let child handle it first
                
            case MotionEvent.ACTION_MOVE:
                float dx = Math.abs(ev.getX() - downX);
                float dy = Math.abs(ev.getY() - downY);
                
                // Start dragging if horizontal movement is significant
                if (dx > 20 && dx > dy) {
                    isDragging = true;
                    getParent().requestDisallowInterceptTouchEvent(true);
                    return true;
                }
                return false;
                
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                isDragging = false;
                getParent().requestDisallowInterceptTouchEvent(false);
                return false;
        }
        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (currentCard == null || !isDragging) {
            return super.onTouchEvent(event);
        }

        switch (event.getAction()) {
            case MotionEvent.ACTION_MOVE:
                float dx = event.getX() - lastX;
                float dy = event.getY() - lastY;
                
                // Only move horizontally
                float newTranslationX = currentCard.getTranslationX() + dx;
                currentCard.setTranslationX(newTranslationX);
                currentCard.setRotation(newTranslationX * 0.1f);
                
                // Update overlay visibility based on swipe direction
                float translationX = currentCard.getTranslationX();
                float progress = Math.abs(translationX) / (getWidth() * SWIPE_THRESHOLD);
                progress = Math.min(1.0f, progress);
                
                if (translationX > 0) {
                    // Swiping right - show green checkmark
                    likeOverlay.setAlpha(progress);
                    float scale = 0.5f + (progress * 0.5f);
                    likeOverlay.setScaleX(scale);
                    likeOverlay.setScaleY(scale);
                    likeOverlay.setRotation(-30f + (progress * 30f));
                    
                    nopeOverlay.setAlpha(0f);
                    nopeOverlay.setScaleX(0.5f);
                    nopeOverlay.setScaleY(0.5f);
                } else if (translationX < 0) {
                    // Swiping left - show red X
                    nopeOverlay.setAlpha(progress);
                    float scale = 0.5f + (progress * 0.5f);
                    nopeOverlay.setScaleX(scale);
                    nopeOverlay.setScaleY(scale);
                    nopeOverlay.setRotation(30f - (progress * 30f));
                    
                    likeOverlay.setAlpha(0f);
                    likeOverlay.setScaleX(0.5f);
                    likeOverlay.setScaleY(0.5f);
                } else {
                    // No swipe - hide both
                    likeOverlay.setAlpha(0f);
                    likeOverlay.setScaleX(0.5f);
                    likeOverlay.setScaleY(0.5f);
                    nopeOverlay.setAlpha(0f);
                    nopeOverlay.setScaleX(0.5f);
                    nopeOverlay.setScaleY(0.5f);
                }
                
                // Fade out card based on distance
                float distance = Math.abs(translationX);
                float alpha = 1.0f - (distance / (getWidth() * 0.5f));
                currentCard.setAlpha(Math.max(0.3f, alpha));
                
                lastX = event.getX();
                lastY = event.getY();
                return true;
                
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                handleSwipeRelease();
                isDragging = false;
                return true;
        }
        return super.onTouchEvent(event);
    }

    private void handleSwipeRelease() {
        if (currentCard == null) return;
        
        float translationX = currentCard.getTranslationX();
        float threshold = getWidth() * SWIPE_THRESHOLD;
        
        if (Math.abs(translationX) > threshold) {
            // Swipe detected
            if (translationX > 0) {
                // Swipe right - related posts
                animateCardOut(true, () -> {
                    if (swipeListener != null) {
                        swipeListener.onSwipeRight();
                    }
                });
            } else {
                // Swipe left - new posts
                animateCardOut(false, () -> {
                    if (swipeListener != null) {
                        swipeListener.onSwipeLeft();
                    }
                });
            }
        } else {
            // Snap back to center
            animateCardBack();
        }
    }

    private void animateCardOut(boolean right, Runnable onComplete) {
        if (currentCard == null) return;
        
        float targetX = right ? getWidth() * 1.5f : -getWidth() * 1.5f;
        float targetRotation = right ? 30f : -30f;
        
        // Animate overlay zoom in before card exits
        TextView activeOverlay = right ? likeOverlay : nopeOverlay;
        activeOverlay.animate()
                .scaleX(1.2f)
                .scaleY(1.2f)
                .alpha(1.0f)
                .setDuration(ANIMATION_DURATION / 2)
                .setInterpolator(overshootInterpolator)
                .start();
        
        currentCard.animate()
                .translationX(targetX)
                .rotation(targetRotation)
                .alpha(0f)
                .setDuration(ANIMATION_DURATION)
                .setInterpolator(interpolator)
                .withEndAction(() -> {
                    // Hide overlay
                    activeOverlay.setAlpha(0f);
                    activeOverlay.setScaleX(0.5f);
                    activeOverlay.setScaleY(0.5f);
                    
                    if (onComplete != null) {
                        onComplete.run();
                    }
                    resetCard();
                })
                .start();
    }

    private void animateCardBack() {
        if (currentCard == null) return;
        
        // Hide overlays
        likeOverlay.animate()
                .alpha(0f)
                .scaleX(0.5f)
                .scaleY(0.5f)
                .setDuration(ANIMATION_DURATION / 2)
                .start();
        nopeOverlay.animate()
                .alpha(0f)
                .scaleX(0.5f)
                .scaleY(0.5f)
                .setDuration(ANIMATION_DURATION / 2)
                .start();
        
        currentCard.animate()
                .translationX(0f)
                .rotation(0f)
                .alpha(1f)
                .setDuration(ANIMATION_DURATION)
                .setInterpolator(interpolator)
                .start();
    }

    private void resetCard() {
        if (currentCard != null) {
            currentCard.setTranslationX(0f);
            currentCard.setRotation(0f);
            currentCard.setAlpha(1f);
        }
    }
}
