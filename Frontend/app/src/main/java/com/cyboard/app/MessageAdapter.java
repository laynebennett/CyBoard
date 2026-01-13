package com.cyboard.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

/**
 * Adapter for displaying chat messages in RecyclerView
 */
public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {
    
    private List<ChatMessage> messagesList;
    private String currentUsername;
    
    public MessageAdapter(List<ChatMessage> messagesList, String currentUsername) {
        this.messagesList = messagesList;
        this.currentUsername = currentUsername;
    }
    
    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        ChatMessage message = messagesList.get(position);
        holder.bind(message);
    }
    
    @Override
    public int getItemCount() {
        return messagesList.size();
    }
    
    public class MessageViewHolder extends RecyclerView.ViewHolder {
        private TextView messageTextView;
        
        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageTextView = itemView.findViewById(R.id.message_text);
        }
        
        public void bind(ChatMessage message) {
            messageTextView.setText(message.getMessage());
            // You can style differently for sent vs received messages here
        }
    }
}

