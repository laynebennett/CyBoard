package com.cyboard.app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PostCreationSheet extends BottomSheetDialogFragment {

    public static final String TAG = "PostCreationSheet";

    private static final String SERVER_URL = "http://coms-3090-012.class.las.iastate.edu:8080";
    private static final String URL_POST = SERVER_URL + "/post";
    private static final String URL_IMAGE = SERVER_URL + "/image";
    private static final String URL_TAGS = SERVER_URL + "/api/tags";

    private NestedScrollView rootScrollView;
    private EditText contentEditText;
    private ImageView imagePreview;
    private Button selectImageButton;
    private Button selectTagsButton;
    private Button submitButton;
    private ImageButton closeButton;
    private TextView tagsDisplay;

    private Uri selectedImageUri;
    private String uploadedImageURL;
    private List<Long> selectedTagIds = new ArrayList<>();
    private Long currentUserId;
    private String currentUsername;

    private ActivityResultLauncher<String> imagePickerLauncher;
    private ActivityResultLauncher<Intent> selectTagsLauncher;

    public static PostCreationSheet newInstance() {
        return new PostCreationSheet();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadUserSession();
        setupLaunchers();
    }

    private void loadUserSession() {
        Context context = getContext();
        if (context == null) return;
        SharedPreferences authPrefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE);
        long storedUserId = authPrefs.getLong("userId", -1);
        currentUserId = storedUserId > 0 ? storedUserId : null;
        currentUsername = authPrefs.getString("username", null);
    }

    private void setupLaunchers() {
        FragmentActivity activity = getActivity();
        if (activity == null) return;

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        imagePreview.setVisibility(View.VISIBLE);
                        imagePreview.setImageURI(uri);
                        uploadImage(uri);
                    }
                }
        );

        selectTagsLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        long[] tagIds = data.getLongArrayExtra("SELECTED_TAG_IDS");
                        if (tagIds != null && tagIds.length > 0) {
                            selectedTagIds.clear();
                            for (long tagId : tagIds) {
                                selectedTagIds.add(tagId);
                            }
                            updateTagsDisplay();
                        }
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.layout_post_creation_overlay, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews(view);
        setupListeners();
    }

    private void bindViews(@NonNull View root) {
        rootScrollView = root.findViewById(R.id.post_creation_root_scroll);
        contentEditText = root.findViewById(R.id.post_creation_content);
        imagePreview = root.findViewById(R.id.post_creation_image_preview);
        selectImageButton = root.findViewById(R.id.post_creation_select_image);
        selectTagsButton = root.findViewById(R.id.post_creation_select_tags);
        submitButton = root.findViewById(R.id.post_creation_submit);
        closeButton = root.findViewById(R.id.post_creation_close);
        tagsDisplay = root.findViewById(R.id.post_creation_tags_display);
    }

    private void setupListeners() {
        closeButton.setOnClickListener(v -> dismissAllowingStateLoss());

        selectImageButton.setOnClickListener(v -> {
            if (imagePickerLauncher != null) {
                imagePickerLauncher.launch("image/*");
            }
        });

        imagePreview.setOnLongClickListener(v -> {
            selectedImageUri = null;
            uploadedImageURL = null;
            imagePreview.setVisibility(View.GONE);
            Toast.makeText(getContext(), "Image removed", Toast.LENGTH_SHORT).show();
            return true;
        });

        selectTagsButton.setOnClickListener(v -> navigateToTagsSelection());

        submitButton.setOnClickListener(v -> createPost());
    }

    private void navigateToTagsSelection() {
        FragmentActivity activity = getActivity();
        if (activity == null || currentUserId == null) {
            Toast.makeText(getContext(), "Please log in first", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(activity, TagsActivity.class);
        intent.putExtra("USER_ID", currentUserId);
        intent.putExtra("SELECT_MODE", true);
        if (selectTagsLauncher != null) {
            selectTagsLauncher.launch(intent);
        }
    }

    private void updateTagsDisplay() {
        if (selectedTagIds.isEmpty()) {
            tagsDisplay.setVisibility(View.GONE);
        } else {
            tagsDisplay.setVisibility(View.VISIBLE);
            tagsDisplay.setText("Selected " + selectedTagIds.size() + " tag(s) for this post");
        }
    }

    private void createPost() {
        String content = contentEditText.getText() != null ? contentEditText.getText().toString().trim() : "";
        if (content.isEmpty()) {
            Toast.makeText(getContext(), "Please enter post content", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUserId == null || currentUserId <= 0) {
            Toast.makeText(getContext(), "Error: Invalid user ID. Please login again.", Toast.LENGTH_LONG).show();
            return;
        }

        if (currentUsername == null || currentUsername.isEmpty()) {
            Toast.makeText(getContext(), "Error: Username not found. Please login again.", Toast.LENGTH_LONG).show();
            return;
        }

        JSONObject postData = new JSONObject();
        try {
            postData.put("title", "Post by " + currentUsername);
            postData.put("content", content);
            String imageURL = (uploadedImageURL != null && !uploadedImageURL.isEmpty())
                    ? uploadedImageURL
                    : "NO_IMAGE";
            postData.put("imageURL", imageURL);
            postData.put("classification", "regular");
            JSONObject userObj = new JSONObject();
            userObj.put("id", currentUserId);
            postData.put("user", userObj);
        } catch (JSONException e) {
            Toast.makeText(getContext(), "Error creating post data: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }

        JsonObjectRequest createPostRequest = new JsonObjectRequest(
                Request.Method.POST,
                URL_POST,
                postData,
                response -> {
                    try {
                        Long postId = response.getLong("id");
                        if (!selectedTagIds.isEmpty()) {
                            addTagsToPost(postId, selectedTagIds);
                        }
                        Toast.makeText(getContext(), "Post created successfully!", Toast.LENGTH_SHORT).show();
                        resetForm();
                        dismissAllowingStateLoss();
                        notifyHomeFeedRefresh();
                    } catch (JSONException e) {
                        Log.e(TAG, "Error getting post ID: " + e.getMessage());
                        Toast.makeText(getContext(), "Post created but failed to add tags", Toast.LENGTH_SHORT).show();
                        resetForm();
                        dismissAllowingStateLoss();
                        notifyHomeFeedRefresh();
                    }
                },
                error -> {
                    String errorDetail = getVolleyErrorDetail(error);
                    Log.e(TAG, "Post creation error: " + errorDetail);
                    Toast.makeText(getContext(), "Failed to create post: " + errorDetail, Toast.LENGTH_LONG).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json; charset=utf-8");
                headers.put("Accept", "application/json");
                return headers;
            }
        };

        createPostRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        createPostRequest.setShouldCache(false);

        VolleySingleton.getInstance(requireContext().getApplicationContext()).addToRequestQueue(createPostRequest);
    }

    private void addTagsToPost(Long postId, List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }

        JSONArray tagIdsArray = new JSONArray();
        for (Long tagId : tagIds) {
            tagIdsArray.put(tagId);
        }

        StringRequest addTagsRequest = new StringRequest(
                Request.Method.POST,
                URL_TAGS + "/post/" + postId + "/tags",
                response -> Log.d(TAG, "Tags added to post: " + response),
                error -> Log.e(TAG, "Failed to add tags to post: " + getVolleyErrorDetail(error))
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }

            @Override
            public byte[] getBody() throws AuthFailureError {
                try {
                    return tagIdsArray.toString().getBytes("UTF-8");
                } catch (java.io.UnsupportedEncodingException e) {
                    return tagIdsArray.toString().getBytes();
                }
            }

            @Override
            public String getBodyContentType() {
                return "application/json; charset=utf-8";
            }
        };

        VolleySingleton.getInstance(requireContext().getApplicationContext()).addToRequestQueue(addTagsRequest);
    }

    private void uploadImage(Uri imageUri) {
        if (imageUri == null) {
            return;
        }

        try {
            File imageFile = uriToFile(imageUri);
            if (imageFile == null || !imageFile.exists()) {
                Toast.makeText(getContext(), "Failed to process image", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, String> headers = new HashMap<>();
            Map<String, String> params = new HashMap<>();
            Map<String, File> fileParams = new HashMap<>();
            fileParams.put("image", imageFile);

            MultipartRequest uploadRequest = new MultipartRequest(
                    URL_IMAGE,
                    headers,
                    params,
                    fileParams,
                    response -> {
                        uploadedImageURL = response.trim();
                        Toast.makeText(getContext(), "Image uploaded successfully!", Toast.LENGTH_SHORT).show();
                    },
                    error -> {
                        String errorDetail = getVolleyErrorDetail(error);
                        Log.e(TAG, "Image upload error: " + errorDetail);
                        Toast.makeText(getContext(), "Failed to upload image: " + errorDetail, Toast.LENGTH_LONG).show();
                        imagePreview.setVisibility(View.GONE);
                    }
            );

            uploadRequest.setRetryPolicy(new DefaultRetryPolicy(
                    30000,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
            ));

            VolleySingleton.getInstance(requireContext().getApplicationContext()).addToRequestQueue(uploadRequest);

        } catch (Exception e) {
            Log.e(TAG, "Error uploading image: " + e.getMessage());
            Toast.makeText(getContext(), "Error uploading image: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private File uriToFile(Uri uri) {
        try {
            Context context = getContext();
            if (context == null) return null;

            android.graphics.BitmapFactory.Options options = new android.graphics.BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            
            InputStream inputStream = context.getContentResolver().openInputStream(uri);
            if (inputStream == null) return null;
            
            android.graphics.BitmapFactory.decodeStream(inputStream, null, options);
            inputStream.close();
            
            int imageWidth = options.outWidth;
            int imageHeight = options.outHeight;
            
            int maxWidth = 1920;
            int maxHeight = 1080;
            
            int inSampleSize = 1;
            if (imageHeight > maxHeight || imageWidth > maxWidth) {
                int halfHeight = imageHeight / 2;
                int halfWidth = imageWidth / 2;
                while ((halfHeight / inSampleSize) >= maxHeight && (halfWidth / inSampleSize) >= maxWidth) {
                    inSampleSize *= 2;
                }
            }
            
            options.inJustDecodeBounds = false;
            options.inSampleSize = inSampleSize;
            
            inputStream = context.getContentResolver().openInputStream(uri);
            android.graphics.Bitmap bitmap = android.graphics.BitmapFactory.decodeStream(inputStream, null, options);
            inputStream.close();
            
            if (bitmap == null) return null;
            
            int orientation = getImageOrientation(uri);
            if (orientation != 0) {
                android.graphics.Matrix matrix = new android.graphics.Matrix();
                matrix.postRotate(orientation);
                bitmap = android.graphics.Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            }
            
            File tempFile = File.createTempFile("upload_", ".jpg", context.getCacheDir());
            FileOutputStream outputStream = new FileOutputStream(tempFile);
            
            int quality = 85;
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, quality, outputStream);
            outputStream.flush();
            outputStream.close();
            
            if (tempFile.length() > 2 * 1024 * 1024) {
                outputStream = new FileOutputStream(tempFile);
                quality = 70;
                bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, quality, outputStream);
                outputStream.flush();
                outputStream.close();
            }
            
            bitmap.recycle();
            return tempFile;
        } catch (Exception e) {
            Log.e(TAG, "Error converting URI to file: " + e.getMessage());
            return null;
        }
    }
    
    private int getImageOrientation(Uri uri) {
        try {
            Context context = getContext();
            if (context == null) return 0;
            
            android.media.ExifInterface exif = new android.media.ExifInterface(
                context.getContentResolver().openInputStream(uri));
            int orientation = exif.getAttributeInt(
                android.media.ExifInterface.TAG_ORIENTATION,
                android.media.ExifInterface.ORIENTATION_NORMAL);
            
            switch (orientation) {
                case android.media.ExifInterface.ORIENTATION_ROTATE_90:
                    return 90;
                case android.media.ExifInterface.ORIENTATION_ROTATE_180:
                    return 180;
                case android.media.ExifInterface.ORIENTATION_ROTATE_270:
                    return 270;
                default:
                    return 0;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error reading image orientation: " + e.getMessage());
            return 0;
        }
    }

    private void resetForm() {
        contentEditText.setText("");
        selectedImageUri = null;
        uploadedImageURL = null;
        imagePreview.setVisibility(View.GONE);
        selectedTagIds.clear();
        updateTagsDisplay();
    }

    private void notifyHomeFeedRefresh() {
        FragmentActivity activity = getActivity();
        if (activity instanceof HomeFeedActivity) {
            ((HomeFeedActivity) activity).refreshPosts();
        }
    }

    private String getVolleyErrorDetail(VolleyError error) {
        if (error == null) return "unknown";
        if (error.networkResponse != null && error.networkResponse.data != null) {
            try {
                return new String(error.networkResponse.data, java.nio.charset.StandardCharsets.UTF_8);
            } catch (Exception ignored) { }
            return "HTTP " + error.networkResponse.statusCode;
        }
        return error.getMessage() != null ? error.getMessage() : "unknown";
    }
}

