package com.cyboard.app;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Activity to display list of group chats the user has joined
 */
public class GroupChatListActivity extends AppCompatActivity {

    private static final String TAG = "GroupChatListActivity";
    private static final String PREFS_NAME_PREFIX = "group_chats_";
    private static final String KEY_JOINED_GROUPS = "joined_groups";
    
    private RecyclerView groupsRecyclerView;
    private GroupChatListAdapter groupChatListAdapter;
    private List<GroupChatInfo> joinedGroupsList;
    private Button createNewGroupBtn;
    private Button backButton;
    private TextView emptyStateTextView;
    
    private String currentUsername;
    private Long currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_chat_list);
        
        // Get username and userId from intent
        currentUsername = getIntent().getStringExtra("USERNAME");
        currentUserId = getIntent().getLongExtra("USER_ID", -1L);
        
        if (currentUsername == null || currentUsername.isEmpty()) {
            Toast.makeText(this, "Error: Username not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Get userId from SharedPreferences if not in Intent
        if (currentUserId == null || currentUserId <= 0) {
            SharedPreferences authPrefs = getSharedPreferences("auth", Context.MODE_PRIVATE);
            currentUserId = authPrefs.getLong("userId", -1L);
        }
        
        // Initialize UI elements
        groupsRecyclerView = findViewById(R.id.groups_recycler_view);
        createNewGroupBtn = findViewById(R.id.create_new_group_btn);
        backButton = findViewById(R.id.back_button);
        emptyStateTextView = findViewById(R.id.empty_state_text);
        
        // Initialize groups list
        joinedGroupsList = new ArrayList<>();
        loadJoinedGroups();
        
        // Setup RecyclerView
        groupChatListAdapter = new GroupChatListAdapter(joinedGroupsList, new GroupChatListAdapter.OnGroupChatClickListener() {
            @Override
            public void onGroupChatClick(GroupChatInfo groupChatInfo) {
                // Navigate to the specific group chat
                Intent intent = new Intent(GroupChatListActivity.this, GroupChatActivity.class);
                intent.putExtra("USERNAME", currentUsername);
                intent.putExtra("USER_ID", currentUserId);
                intent.putExtra("GROUP_ID", groupChatInfo.getGroupId());
                intent.putExtra("IS_PRIVATE", groupChatInfo.isPrivate());
                intent.putExtra("IS_CREATOR", groupChatInfo.isCreator());
                startActivity(intent);
            }
        });
        groupsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        groupsRecyclerView.setHasFixedSize(true);
        groupsRecyclerView.setAdapter(groupChatListAdapter);
        
        // Create new group button
        createNewGroupBtn.setOnClickListener(v -> {
            Intent intent = new Intent(GroupChatListActivity.this, GroupChatActivity.class);
            intent.putExtra("USERNAME", currentUsername);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
        });
        
        // Back button
        backButton.setOnClickListener(v -> finish());
        
        SearchToggleHelper.attach(this);

        updateEmptyState();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Reload groups when returning to this activity
        loadJoinedGroups();
        groupChatListAdapter.notifyDataSetChanged();
        updateEmptyState();
    }
    
    private void loadJoinedGroups() {
        String prefsName = PREFS_NAME_PREFIX + (currentUserId != null && currentUserId > 0 ? currentUserId : "default");
        SharedPreferences prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE);
        String groupsJson = prefs.getString(KEY_JOINED_GROUPS, "[]");
        
        joinedGroupsList.clear();
        try {
            JSONArray groupsArray = new JSONArray(groupsJson);
            for (int i = 0; i < groupsArray.length(); i++) {
                org.json.JSONObject groupObj = groupsArray.getJSONObject(i);
                GroupChatInfo groupInfo = new GroupChatInfo(
                    groupObj.getString("groupId"),
                    groupObj.optBoolean("isPrivate", false),
                    groupObj.optBoolean("isCreator", false)
                );
                joinedGroupsList.add(groupInfo);
            }
        } catch (JSONException e) {
            android.util.Log.e(TAG, "Error loading joined groups: " + e.getMessage());
        }
    }
    
    private void updateEmptyState() {
        if (joinedGroupsList.isEmpty()) {
            emptyStateTextView.setVisibility(View.VISIBLE);
            groupsRecyclerView.setVisibility(View.GONE);
        } else {
            emptyStateTextView.setVisibility(View.GONE);
            groupsRecyclerView.setVisibility(View.VISIBLE);
        }
    }
    
    /**
     * Save a group chat to the joined groups list (user-specific)
     */
    public static void saveJoinedGroup(Context context, String groupId, boolean isPrivate, boolean isCreator) {
        Long userId = getUserIdFromContext(context);
        String prefsName = PREFS_NAME_PREFIX + (userId != null && userId > 0 ? userId : "default");
        SharedPreferences prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE);
        String groupsJson = prefs.getString(KEY_JOINED_GROUPS, "[]");
        
        try {
            JSONArray groupsArray = new JSONArray(groupsJson);
            
            // Check if group already exists
            boolean exists = false;
            for (int i = 0; i < groupsArray.length(); i++) {
                org.json.JSONObject groupObj = groupsArray.getJSONObject(i);
                if (groupObj.getString("groupId").equals(groupId)) {
                    exists = true;
                    // Update existing entry
                    groupObj.put("isPrivate", isPrivate);
                    groupObj.put("isCreator", isCreator);
                    break;
                }
            }
            
            // Add new group if it doesn't exist
            if (!exists) {
                org.json.JSONObject newGroup = new org.json.JSONObject();
                newGroup.put("groupId", groupId);
                newGroup.put("isPrivate", isPrivate);
                newGroup.put("isCreator", isCreator);
                groupsArray.put(newGroup);
            }
            
            prefs.edit().putString(KEY_JOINED_GROUPS, groupsArray.toString()).apply();
        } catch (JSONException e) {
            android.util.Log.e(TAG, "Error saving joined group: " + e.getMessage());
        }
    }
    
    /**
     * Remove a group chat from the joined groups list (user-specific)
     */
    public static void removeJoinedGroup(Context context, String groupId) {
        Long userId = getUserIdFromContext(context);
        String prefsName = PREFS_NAME_PREFIX + (userId != null && userId > 0 ? userId : "default");
        SharedPreferences prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE);
        String groupsJson = prefs.getString(KEY_JOINED_GROUPS, "[]");
        
        try {
            JSONArray groupsArray = new JSONArray(groupsJson);
            JSONArray newGroupsArray = new JSONArray();
            
            for (int i = 0; i < groupsArray.length(); i++) {
                org.json.JSONObject groupObj = groupsArray.getJSONObject(i);
                if (!groupObj.getString("groupId").equals(groupId)) {
                    newGroupsArray.put(groupObj);
                }
            }
            
            prefs.edit().putString(KEY_JOINED_GROUPS, newGroupsArray.toString()).apply();
        } catch (JSONException e) {
            android.util.Log.e(TAG, "Error removing joined group: " + e.getMessage());
        }
    }
    
    /**
     * Helper method to get userId from context SharedPreferences
     */
    private static Long getUserIdFromContext(Context context) {
        SharedPreferences authPrefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE);
        long userId = authPrefs.getLong("userId", -1L);
        return userId > 0 ? userId : null;
    }
}

