package com.cyboard.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import com.cyboard.app.VolleySingleton;

public class AdminActivity extends AppCompatActivity implements AdminAdapter.OnAdminActionListener{

    private RecyclerView reportedPostsRecycler;
    private TextView emptyText;
    private ProgressBar loadingIndicator;
    private Button backButton;
    private Button makeAdminButton;
    private final List<Report> reportList = new ArrayList<>();
    private AdminAdapter adminAdapter;
    private static final String SERVER_URL = "http://coms-3090-012.class.las.iastate.edu:8080";
    private static final String REPORT_URL = SERVER_URL + "/report";
    private static final String POST_URL   = SERVER_URL + "/post";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_page);

        reportedPostsRecycler = findViewById(R.id.reported_posts_recycler);
        emptyText = findViewById(R.id.admin_empty_text);
        loadingIndicator = findViewById(R.id.admin_loading_indicator);
        backButton = findViewById(R.id.admin_back_button);
        makeAdminButton = findViewById(R.id.admin_make_admin_button);

        adminAdapter = new AdminAdapter(reportList, this);
        reportedPostsRecycler.setLayoutManager(new LinearLayoutManager(this));
        reportedPostsRecycler.setHasFixedSize(true);
        reportedPostsRecycler.setAdapter(adminAdapter);

        backButton.setOnClickListener(v -> finish());

        makeAdminButton.setOnClickListener(view -> {
            Intent intent = new Intent(AdminActivity.this, AdminEditUserActivity.class);
            startActivity(intent);
        });
        loadReports();
    }

    private void loadReports(){
        loadingIndicator.setVisibility(View.VISIBLE);
        emptyText.setVisibility(View.GONE);
        reportedPostsRecycler.setVisibility(View.GONE);

        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                REPORT_URL,
                null,
                response -> {
                    reportList.clear();
                    try{
                        for(int i = 0; i < response.length(); i++){
                            JSONObject r = response.getJSONObject(i);
                            long id = r.optLong("id", -1);
                            long postId = r.optLong("thePostId", -1);
                            String reportingUser = r.optString("reportingUser", null);
                            String reportedUser  = r.optString("reportedUser", null);
                            String reason        = r.optString("reason", "");
                            String timestamp     = r.optString("createdTime", "");
                            String postAuthor  = reportedUser;
                            String postContent = "";
                            String imageUrl    = null;

                            if(r.has("post") && !r.isNull("post")){
                                JSONObject postObj = r.optJSONObject("post");
                                if(postObj != null){
                                    postAuthor = postObj.optString("author",
                                            postObj.optString("username",
                                                    reportedUser != null ? reportedUser : ""));
                                    postContent = postObj.optString("content", "");
                                    imageUrl = postObj.optString("imageURL",
                                            postObj.optString("imageUrl", null)
                                    );
                                }
                            }
                            int reportCount = 1;
                            Report report = new Report(id, postId, postAuthor, postContent,
                                    reason, reportCount, timestamp, imageUrl, reportingUser,
                                    reportedUser);
                            reportList.add(report);
                        }
                    } catch (Exception e) {
                        Toast.makeText(AdminActivity.this, "Error reporting",
                                Toast.LENGTH_SHORT).show();
                    }
                    loadingIndicator.setVisibility(View.GONE);
                    if (reportList.isEmpty()) {
                        emptyText.setVisibility(View.VISIBLE);
                        reportedPostsRecycler.setVisibility(View.GONE);
                    } else {
                        emptyText.setVisibility(View.GONE);
                        reportedPostsRecycler.setVisibility(View.VISIBLE);
                    }

                    adminAdapter.notifyDataSetChanged();
                },
                error -> {
                    loadingIndicator.setVisibility(View.GONE);
                    emptyText.setVisibility(View.VISIBLE);
                    emptyText.setText("Failed to load reports");
                    Toast.makeText(AdminActivity.this,
                            "Failed to load reports", Toast.LENGTH_LONG).show();
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(req);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReports();
    }

    @Override
    public void onEditPost(Report report) {
        if (report == null || report.getPostId() <= 0) {
            Toast.makeText(this, "Missing post id", Toast.LENGTH_SHORT).show();
            return;
        }
        android.widget.EditText input = new android.widget.EditText(this);
        input.setText(report.getPostContent());
        input.setSelection(input.getText().length());

        new android.app.AlertDialog.Builder(this)
                .setTitle("Edit Post")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newContent = input.getText().toString().trim();
                    if (newContent.isEmpty()) {
                        Toast.makeText(this, "Content cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    updatePostContent(report, newContent);
                }).setNegativeButton("Cancel", null).show();
    }

    private void updatePostContent(Report report, String newContent){
        String url = POST_URL + "/" + report.getPostId();

        try{
            JSONObject obj = new JSONObject();
            String imageUrl = report.getImageUrl();
            obj.put("title", "Post by " + report.getPostAuthor());
            obj.put("content", newContent);
            obj.put("imageURL", imageUrl);
            obj.put("classification", "regular");


            JsonObjectRequest req = new JsonObjectRequest(
                    Request.Method.PUT,
                    url,
                    obj,
                    response -> {
                        Toast.makeText(this, "Post updated", Toast.LENGTH_SHORT).show();
                        loadReports();
                    },
                    error -> {
                        Toast.makeText(this, "Failed to update post", Toast.LENGTH_LONG).show();
                    }
            );
            VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(req) ;
        } catch (Exception e) {
            Toast.makeText(this, "Error", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onApproveReport(Report report) {
        if (report == null || report.getId() <= 0) {
            Toast.makeText(this, "Missing report id", Toast.LENGTH_SHORT).show();
            return;
        }
        try{
            JSONObject obj = new JSONObject();
            obj.put("id", report.getId());
            String url = REPORT_URL + "/" + report.getId();

            JsonObjectRequest req = new JsonObjectRequest(
                    Request.Method.DELETE,
                    url,
                    obj,
                    response -> {
                        Toast.makeText(this, "Report resolved", Toast.LENGTH_SHORT).show();
                        reportList.remove(report);
                        adminAdapter.notifyDataSetChanged();

                        if (reportList.isEmpty()) {
                            emptyText.setVisibility(View.VISIBLE);
                            reportedPostsRecycler.setVisibility(View.GONE);
                        }
                    },
                    error -> {
                        Toast.makeText(this,
                                "Failed to resolve report", Toast.LENGTH_LONG).show();
                    }
            );
            VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(req);
        }
        catch (Exception e) {
            Toast.makeText(this, "Error building delete request", Toast.LENGTH_LONG).show();
        }

    }
    @Override
    public void onRemovePost(Report report) {
        if (report == null || report.getPostId() <= 0) {
            Toast.makeText(this, "Missing post id", Toast.LENGTH_SHORT).show();
            return;
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle("Remove Post")
                .setMessage("Delete this post and its reports?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    String url = POST_URL + "/" + report.getPostId();
                    StringRequest req = new StringRequest(
                            Request.Method.DELETE,
                            url,
                            response -> {
                                Toast.makeText(this, "Post deleted", Toast.LENGTH_SHORT).show();
                                reportList.remove(report);
                                adminAdapter.notifyDataSetChanged();

                                if (reportList.isEmpty()) {
                                    emptyText.setVisibility(View.VISIBLE);
                                    reportedPostsRecycler.setVisibility(View.GONE);
                                }
                            },
                            error -> Toast.makeText(this, "Failed to delete post", Toast.LENGTH_LONG).show()
                    );
                    VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(req);

                }).setNegativeButton("Cancel", null).show();
    }
}
