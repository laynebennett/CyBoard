package com.cyboard.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter for displaying list of joined group chats
 */
public class GroupChatListAdapter extends RecyclerView.Adapter<GroupChatListAdapter.GroupChatViewHolder> {
    
    private List<GroupChatInfo> groupsList;
    private OnGroupChatClickListener clickListener;
    
    public interface OnGroupChatClickListener {
        void onGroupChatClick(GroupChatInfo groupChatInfo);
    }
    
    public GroupChatListAdapter(List<GroupChatInfo> groupsList, OnGroupChatClickListener clickListener) {
        this.groupsList = groupsList;
        this.clickListener = clickListener;
    }
    
    @NonNull
    @Override
    public GroupChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_group_chat, parent, false);
        return new GroupChatViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull GroupChatViewHolder holder, int position) {
        GroupChatInfo groupInfo = groupsList.get(position);
        holder.bind(groupInfo);
    }
    
    @Override
    public int getItemCount() {
        return groupsList.size();
    }
    
    class GroupChatViewHolder extends RecyclerView.ViewHolder {
        private TextView groupNameTextView;
        private TextView groupInfoTextView;
        
        public GroupChatViewHolder(@NonNull View itemView) {
            super(itemView);
            groupNameTextView = itemView.findViewById(R.id.group_name_text);
            groupInfoTextView = itemView.findViewById(R.id.group_info_text);
        }
        
        public void bind(GroupChatInfo groupInfo) {
            groupNameTextView.setText(groupInfo.getDisplayName());
            
            StringBuilder info = new StringBuilder();
            if (groupInfo.isPrivate()) {
                info.append("🔒 Private");
            } else {
                info.append("🌐 Public");
            }
            if (groupInfo.isCreator()) {
                info.append(" • Creator");
            }
            groupInfoTextView.setText(info.toString());
            
            itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onGroupChatClick(groupInfo);
                }
            });
        }
    }
}

