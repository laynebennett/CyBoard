package com.cyboard.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class AlbumAdapter extends RecyclerView.Adapter<AlbumAdapter.AlbumViewHolder> {
    /**
     * Listener for album actions.
     */
    public interface OnAlbumActionListener {
        /**
         * Called when an album item is clicked.
         *
         * @param album the clicked album
         */
        void onAlbumClicked(Album album);
        /**
         * Called when delete is requested for an album.
         *
         * @param album being deleted
         */
        void onAlbumDelete(Album album);
        /**
         * Called when rename is requested for an album.
         *
         * @param album being renamed
         */
        void onAlbumRenameClicked(Album album);
    }
    private final List<Album> albumList;
    private final OnAlbumActionListener listener;

    public AlbumAdapter(List<Album> albumList, OnAlbumActionListener listener) {
        this.albumList = (albumList != null) ? albumList : new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public AlbumViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_album, parent, false);
        return new AlbumViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull AlbumViewHolder holder, int position) {
        Album album = albumList.get(position);
        holder.bind(album, listener);
    }

    @Override
    public int getItemCount() {
        return albumList.size();
    }

    static class AlbumViewHolder extends RecyclerView.ViewHolder {

        private final TextView nameText;
        private final Button deleteBtn;
        private final Button renameBtn;
        private final TextView countText;

        AlbumViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText  = itemView.findViewById(R.id.album_name_text);
            deleteBtn = itemView.findViewById(R.id.album_delete_btn);
            renameBtn = itemView.findViewById(R.id.album_rename_btn);
            countText = itemView.findViewById(R.id.album_count_text);
        }

        void bind(final Album album, final OnAlbumActionListener listener) {
            if (album == null) return;

            String name = album.getName();
            if (name == null || name.trim().isEmpty()) {
                name = "Untitled Album";
            }
            nameText.setText(name);

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onAlbumClicked(album);
            });

            deleteBtn.setOnClickListener(v -> {
                if (listener != null) listener.onAlbumDelete(album);
            });

            renameBtn.setOnClickListener(v -> {
                if (listener != null) {
                        listener.onAlbumRenameClicked(album);
                    }
            });

            if (countText != null) {
                countText.setText(String.valueOf(album.getPostCount()));
            }


        }
    }
}
