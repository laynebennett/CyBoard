package com.cyboard.app;

import androidx.annotation.NonNull;

/**
 * Simple model representing a search result item (user, tag, etc).
 */
public class SearchResultItem {

    public enum ResultType {
        USER,
        TAG
    }

    private final long id;
    private final String title;
    private final String subtitle;
    private final ResultType type;

    public SearchResultItem(long id, String title, String subtitle, ResultType type) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.type = type;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public ResultType getType() {
        return type;
    }

    @NonNull
    @Override
    public String toString() {
        return "SearchResultItem{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", subtitle='" + subtitle + '\'' +
                ", type=" + type +
                '}';
    }
}

