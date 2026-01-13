package com.cyboard.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter that renders live search results in a card list.
 */
public class SearchResultAdapter extends RecyclerView.Adapter<SearchResultAdapter.SearchResultViewHolder> {

    public interface Callbacks {
        void onResultSelected(SearchResultItem item);
    }

    private final List<SearchResultItem> items = new ArrayList<>();
    private final Callbacks callbacks;

    public SearchResultAdapter(Callbacks callbacks) {
        this.callbacks = callbacks;
    }

    public void submitList(List<SearchResultItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SearchResultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_result, parent, false);
        return new SearchResultViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SearchResultViewHolder holder, int position) {
        SearchResultItem item = items.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class SearchResultViewHolder extends RecyclerView.ViewHolder {

        private final TextView titleView;
        private final TextView subtitleView;
        private final ImageView iconView;

        SearchResultViewHolder(@NonNull View itemView) {
            super(itemView);
            titleView = itemView.findViewById(R.id.search_result_title);
            subtitleView = itemView.findViewById(R.id.search_result_subtitle);
            iconView = itemView.findViewById(R.id.search_result_icon);
        }

        void bind(SearchResultItem item) {
            titleView.setText(item.getTitle());
            subtitleView.setText(item.getSubtitle());
            switch (item.getType()) {
                case USER:
                    iconView.setImageResource(android.R.drawable.ic_menu_myplaces);
                    iconView.setContentDescription("User result");
                    break;
                case TAG:
                    iconView.setImageResource(android.R.drawable.ic_menu_sort_by_size);
                    iconView.setContentDescription("Tag result");
                    break;
                default:
                    iconView.setImageResource(android.R.drawable.ic_menu_search);
                    iconView.setContentDescription("Search result");
                    break;
            }

            itemView.setOnClickListener(v -> {
                if (callbacks != null) {
                    callbacks.onResultSelected(item);
                }
            });
        }
    }
}

