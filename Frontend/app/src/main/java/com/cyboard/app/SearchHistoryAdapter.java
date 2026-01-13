package com.cyboard.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class SearchHistoryAdapter extends RecyclerView.Adapter<SearchHistoryAdapter.SearchHistoryViewHolder> {

    public interface Callbacks {
        void onHistorySelected(String query);
        void onDeleteHistory(String query);
    }

    private final List<String> historyItems = new ArrayList<>();
    private final Callbacks callbacks;

    public SearchHistoryAdapter(Callbacks callbacks) {
        this.callbacks = callbacks;
    }

    public void submitList(List<String> history) {
        historyItems.clear();
        if (history != null) {
            historyItems.addAll(history);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SearchHistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_history, parent, false);
        return new SearchHistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SearchHistoryViewHolder holder, int position) {
        String query = historyItems.get(position);
        holder.bind(query);
    }

    @Override
    public int getItemCount() {
        return historyItems.size();
    }

    class SearchHistoryViewHolder extends RecyclerView.ViewHolder {

        private final TextView historyText;
        private final ImageButton deleteButton;

        SearchHistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            historyText = itemView.findViewById(R.id.search_history_text);
            deleteButton = itemView.findViewById(R.id.delete_history_button);
        }

        void bind(String query) {
            historyText.setText(query);
            itemView.setOnClickListener(v -> {
                if (callbacks != null) {
                    callbacks.onHistorySelected(query);
                }
            });
            deleteButton.setOnClickListener(v -> {
                if (callbacks != null) {
                    callbacks.onDeleteHistory(query);
                }
            });
        }
    }
}

