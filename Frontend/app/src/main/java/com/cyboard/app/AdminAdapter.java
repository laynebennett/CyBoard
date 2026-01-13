package com.cyboard.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import com.squareup.picasso.Picasso;
public class AdminAdapter extends RecyclerView.Adapter<AdminAdapter.AdminViewHolder> {

    public interface OnAdminActionListener {
        void onEditPost(Report report);
        void onApproveReport(Report report);
        void onRemovePost(Report report);
    }

    private final List<Report> reports;
    private final OnAdminActionListener listener;

    public AdminAdapter(List<Report> reports, OnAdminActionListener listener) {
        this.reports = reports != null ? reports : new ArrayList<Report>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public AdminViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_report, parent, false);
        return new AdminViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminViewHolder holder, int position) {
        Report report = reports.get(position);
        holder.bind(report);
    }

    @Override
    public int getItemCount() {
        return reports.size();
    }

    public class AdminViewHolder extends RecyclerView.ViewHolder {
        private final TextView authorText;
        private final TextView timestampText;
        private final TextView reasonText;
        private final TextView contentText;
        private final ImageView postImage;
        private final Button editButton;
        private final Button approveButton;
        private final Button removeButton;

        public AdminViewHolder(@NonNull View itemView) {
            super(itemView);
            authorText   = itemView.findViewById(R.id.admin_post_author);
            timestampText = itemView.findViewById(R.id.admin_post_timestamp);
            reasonText   = itemView.findViewById(R.id.admin_report_reason);
            contentText  = itemView.findViewById(R.id.admin_post_content);
            postImage    = itemView.findViewById(R.id.admin_post_image);
            editButton   = itemView.findViewById(R.id.admin_edit_button);
            approveButton = itemView.findViewById(R.id.admin_approve_button);
            removeButton = itemView.findViewById(R.id.admin_remove_button);
        }

        public void bind(Report report){
            if(report == null){
                return;
            }
            String author = report.getPostAuthor();
            if (author == null || author.trim().isEmpty()) {
                author = "Unknown Author";
            }
            authorText.setText("By: " + author);

            String ts = report.getTimeStamp();
            if (ts == null || ts.trim().isEmpty()) {
                ts = "";
            }
            timestampText.setText(ts);

            String reason = report.getReason();
            if (reason == null || reason.trim().isEmpty()) {
                reason = "Unspecified reason";
            }
            reasonText.setText("Reason: " + reason);

            String content = report.getPostContent();
            if (content == null || content.trim().isEmpty()) {
                content = "(no content)";
            }
            contentText.setText(content);

            String imageUrl = report.getImageUrl();
            if (imageUrl == null || imageUrl.trim().isEmpty()) {
                postImage.setVisibility(View.GONE);
            } else {
                postImage.setVisibility(View.VISIBLE);
                Picasso.get().load(imageUrl).placeholder(R.color.light_gray).into(postImage);
            }
            editButton.setOnClickListener(v -> {
                if (listener != null) listener.onEditPost(report);
            });

            approveButton.setOnClickListener(v -> {
                if (listener != null) listener.onApproveReport(report);
            });

            removeButton.setOnClickListener(v -> {
                if (listener != null) listener.onRemovePost(report);
            });

        }

    }
}
