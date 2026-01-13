package com.cyboard.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TagsAdapter extends RecyclerView.Adapter<TagsAdapter.TagViewHolder> {
    
    private List<Tag> tagsList;
    private OnTagClickListener onTagClickListener;
    
    public interface OnTagClickListener {
        void onTagClick(Tag tag);
    }
    
    public TagsAdapter(List<Tag> tagsList, OnTagClickListener onTagClickListener) {
        this.tagsList = tagsList;
        this.onTagClickListener = onTagClickListener;
    }
    
    @NonNull
    @Override
    public TagViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tag, parent, false);
        return new TagViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull TagViewHolder holder, int position) {
        Tag tag = tagsList.get(position);
        holder.bind(tag);
    }
    
    @Override
    public int getItemCount() {
        return tagsList.size();
    }
    
    public class TagViewHolder extends RecyclerView.ViewHolder {
        private TextView tagNameTextView;
        private TextView tagDescriptionTextView;
        private TextView usageCountTextView;
        private CheckBox tagCheckBox;
        private Button editTagButton;
        
        public TagViewHolder(@NonNull View itemView) {
            super(itemView);
            tagNameTextView = itemView.findViewById(R.id.tag_name_text);
            tagDescriptionTextView = itemView.findViewById(R.id.tag_description_text);
            usageCountTextView = itemView.findViewById(R.id.usage_count_text);
            tagCheckBox = itemView.findViewById(R.id.tag_checkbox);
            editTagButton = itemView.findViewById(R.id.edit_tag_button);
            
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getBindingAdapterPosition(); // Replaces deprecated getAdapterPosition()
                    if (position != RecyclerView.NO_POSITION) {
                        Tag tag = tagsList.get(position);
                        if (onTagClickListener != null) {
                            onTagClickListener.onTagClick(tag);
                        }
                    }
                }
            });
        }
        
        public void bind(Tag tag) {
            tagNameTextView.setText(tag.getName());
            tagDescriptionTextView.setText(tag.getDescription());
            usageCountTextView.setText("Used " + tag.getUsageCount() + " times");
            tagCheckBox.setChecked(tag.isSelected());
            
            // Show edit button (for future implementation)
            // editTagButton.setVisibility(View.VISIBLE);
            // editTagButton.setOnClickListener(v -> {
            //     // TODO: Implement tag editing
            // });
        }
    }
}
