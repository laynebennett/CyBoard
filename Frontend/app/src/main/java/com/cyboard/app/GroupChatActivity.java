package com.cyboard.app;

import androidx.appcompat.app.AppCompatActivity;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Group Chat Activity using WebSocket
 * Based on Unit 3 WebSocket tutorial - service approach
 */
public class GroupChatActivity extends AppCompatActivity {

    private static final String TAG = "GroupChatActivity";
    private static final String SERVER_URL = "http://coms-3090-012.class.las.iastate.edu:8080";
    private static final String WS_SERVER_URL = "ws://coms-3090-012.class.las.iastate.edu:8080";
    
    private Button sendBtn, backBtn, createPublicGroupBtn, createPrivateGroupBtn, joinGroupBtn, leaveGroupBtn, inviteFollowersBtn;
    private EditText msgEtx, groupIdEtx, groupNameEdt, groupPasswordEdt, joinPasswordEdt;
    private TextView msgTv, groupInfoTv;
    private RecyclerView messagesRecyclerView;
    private MessageAdapter messageAdapter;
    private List<ChatMessage> messagesList;
    
    private String currentUsername;
    private Long currentUserId;
    private String currentGroupId;
    private String websocketKey;
    private boolean isGroupCreator = false;
    private boolean isConnected = false;
    private boolean isPrivateGroup = false;
    private String groupPassword = null;
    
    // SharedPreferences key for storing group passwords
    private static final String PREFS_GROUP_PASSWORDS = "group_passwords";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_chat);
        
        // Get username and userId from intent
        currentUsername = getIntent().getStringExtra("USERNAME");
        currentUserId = getIntent().getLongExtra("USER_ID", -1L);
        
        // Check if we're opening a specific group chat
        String groupIdFromIntent = getIntent().getStringExtra("GROUP_ID");
        boolean isPrivateFromIntent = getIntent().getBooleanExtra("IS_PRIVATE", false);
        boolean isCreatorFromIntent = getIntent().getBooleanExtra("IS_CREATOR", false);
        
        if (currentUsername == null || currentUsername.isEmpty()) {
            Toast.makeText(this, "Error: Username not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Initialize UI elements
        sendBtn = findViewById(R.id.sendBtn);
        backBtn = findViewById(R.id.backBtn);
        createPublicGroupBtn = findViewById(R.id.createPublicGroupBtn);
        createPrivateGroupBtn = findViewById(R.id.createPrivateGroupBtn);
        joinGroupBtn = findViewById(R.id.joinGroupBtn);
        inviteFollowersBtn = findViewById(R.id.inviteFollowersBtn);
        msgEtx = findViewById(R.id.msgEdt);
        groupIdEtx = findViewById(R.id.groupIdEdt);
        groupNameEdt = findViewById(R.id.groupNameEdt);
        groupPasswordEdt = findViewById(R.id.groupPasswordEdt);
        joinPasswordEdt = findViewById(R.id.joinPasswordEdt);
        msgTv = findViewById(R.id.msgTv);
        groupInfoTv = findViewById(R.id.groupInfoTv);
        leaveGroupBtn = findViewById(R.id.leave_group_btn);
        messagesRecyclerView = findViewById(R.id.messagesRecyclerView);
        
        // Initialize messages list and adapter
        messagesList = new ArrayList<>();
        messageAdapter = new MessageAdapter(messagesList, currentUsername);
        messagesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        messagesRecyclerView.setHasFixedSize(true);
        messagesRecyclerView.setAdapter(messageAdapter);
        
        // Set up button listeners
        sendBtn.setOnClickListener(v -> {
            String message = msgEtx.getText().toString().trim();
            if (message.isEmpty()) {
                Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show();
                return;
            }
            if (currentGroupId == null || currentGroupId.isEmpty() || websocketKey == null) {
                Toast.makeText(this, "Please join or create a group first", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // broadcast this message to the WebSocketService
            // tag it with the key - to specify which WebSocketClient (connection) to send
            Intent intent = new Intent("SendWebSocketMessage");
            intent.putExtra("key", websocketKey);
            intent.putExtra("message", message);
            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
            msgEtx.setText("");
        });
        
        backBtn.setOnClickListener(view -> {
            // Disconnect WebSocket
            disconnectFromGroup();
            finish();
        });
        
        leaveGroupBtn.setOnClickListener(view -> {
            if (currentGroupId != null && !currentGroupId.isEmpty()) {
                // Remove from joined groups
                GroupChatListActivity.removeJoinedGroup(this, currentGroupId);
                // Disconnect WebSocket
                disconnectFromGroup();
                // Go back to group chat list
                Intent intent = new Intent(this, GroupChatListActivity.class);
                intent.putExtra("USERNAME", currentUsername);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
                finish();
            }
        });
        
        // Create public group button
        createPublicGroupBtn.setOnClickListener(v -> {
            String groupName = groupNameEdt.getText().toString().trim();
            if (groupName.isEmpty()) {
                Toast.makeText(this, "Please enter a group name", Toast.LENGTH_SHORT).show();
                return;
            }
            // Create public group - format: public_{groupName}
            String publicGroupId = "public_" + groupName.replaceAll("\\s+", "_");
            isGroupCreator = true;
            isPrivateGroup = false;
            groupPassword = null;
            connectToGroup(publicGroupId, false);
        });
        
        // Create private group button
        createPrivateGroupBtn.setOnClickListener(v -> {
            String groupName = groupNameEdt.getText().toString().trim();
            String password = groupPasswordEdt.getText().toString().trim();
            if (groupName.isEmpty()) {
                Toast.makeText(this, "Please enter a group name", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.isEmpty()) {
                Toast.makeText(this, "Password is required for private groups", Toast.LENGTH_SHORT).show();
                groupPasswordEdt.setVisibility(View.VISIBLE);
                return;
            }
            // Create private group - format: private_{creatorUsername}_{groupName}
            String privateGroupId = "private_" + currentUsername + "_" + groupName.replaceAll("\\s+", "_");
            isGroupCreator = true;
            isPrivateGroup = true;
            groupPassword = password;
            // Store password locally
            saveGroupPassword(privateGroupId, password);
            connectToGroup(privateGroupId, true);
        });
        
        // Toggle password field visibility when creating private group
        createPrivateGroupBtn.setOnLongClickListener(v -> {
            groupPasswordEdt.setVisibility(View.VISIBLE);
            return true;
        });
        
        // Join group button
        joinGroupBtn.setOnClickListener(v -> {
            String groupName = groupIdEtx.getText().toString().trim();
            String password = joinPasswordEdt.getText().toString().trim();
            if (groupName.isEmpty()) {
                Toast.makeText(this, "Please enter a group name", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Check if it's a private group
            String groupId = groupName;
            if (!groupId.startsWith("public_") && !groupId.startsWith("private_")) {
                // Try to find the group - check if it's private
                String privateGroupId = "private_" + currentUsername + "_" + groupName.replaceAll("\\s+", "_");
                String storedPassword = getGroupPassword(privateGroupId);
                if (storedPassword != null) {
                    // It's a private group, require password
                    if (password.isEmpty() || !password.equals(storedPassword)) {
                        Toast.makeText(this, "Incorrect password for private group", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    groupId = privateGroupId;
                    isPrivateGroup = true;
                } else {
                    // Try public group
                    groupId = "public_" + groupName.replaceAll("\\s+", "_");
                    isPrivateGroup = false;
                }
            } else {
                // Group ID format provided
                if (groupId.startsWith("private_")) {
                    isPrivateGroup = true;
                    String storedPassword = getGroupPassword(groupId);
                    if (storedPassword != null && !password.equals(storedPassword)) {
                        Toast.makeText(this, "Incorrect password", Toast.LENGTH_SHORT).show();
                        return;
                    }
                } else {
                    isPrivateGroup = false;
                }
            }
            
            isGroupCreator = false;
            connectToGroup(groupId, isPrivateGroup);
        });
        
        // Invite from followers button
        inviteFollowersBtn.setOnClickListener(v -> {
            if (currentGroupId == null || currentGroupId.isEmpty()) {
                Toast.makeText(this, "Please create or join a group first", Toast.LENGTH_SHORT).show();
                return;
            }
            // Navigate to followers list to invite
            Intent intent = new Intent(this, FollowersActivity.class);
            intent.putExtra("USERNAME", currentUsername);
            intent.putExtra("PROFILE_USERNAME", currentUsername);
            intent.putExtra("INVITE_MODE", true);
            intent.putExtra("GROUP_ID", currentGroupId);
            startActivity(intent);
        });
        
        // Initialize group info
        groupInfoTv.setText("Not connected to any group");
        
        // Initially hide leave button (only show when connected)
        if (leaveGroupBtn != null) {
            leaveGroupBtn.setVisibility(View.GONE);
        }
        
        // If group ID is provided, connect to that group immediately
        if (groupIdFromIntent != null && !groupIdFromIntent.isEmpty()) {
            currentGroupId = groupIdFromIntent;
            isGroupCreator = isCreatorFromIntent;
            // Hide create/join section
            View connectionSection = findViewById(R.id.group_connection_section);
            if (connectionSection != null) {
                connectionSection.setVisibility(View.GONE);
            }
            connectToGroup(groupIdFromIntent, isPrivateFromIntent);
        }

        SearchToggleHelper.attach(this);
    }
    
    private void disconnectFromGroup() {
        if (websocketKey != null) {
            Intent serviceIntent = new Intent(this, WebSocketService.class);
            serviceIntent.setAction("DISCONNECT");
            serviceIntent.putExtra("key", websocketKey);
            startService(serviceIntent);
        }
        isConnected = false;
    }
    
    private void connectToGroup(String groupId, boolean isPrivate) {
        // Disconnect from previous group if any
        if (websocketKey != null && !websocketKey.isEmpty()) {
            Intent disconnectIntent = new Intent(this, WebSocketService.class);
            disconnectIntent.setAction("DISCONNECT");
            disconnectIntent.putExtra("key", websocketKey);
            startService(disconnectIntent);
        }
        
        // Clear previous messages
        messagesList.clear();
        messageAdapter.notifyDataSetChanged();
        
        currentGroupId = groupId;
        websocketKey = "groupchat_" + groupId;
        
        // Build WebSocket URL: ws://coms-3090-012.class.las.iastate.edu:8080/groupchat/1/{groupId}/{username}
        String wsUrl = WS_SERVER_URL + "/groupchat/1/" + groupId + "/" + currentUsername;
        
        // start Websocket service with key (matches tutorial pattern exactly)
        Intent serviceIntent = new Intent(this, WebSocketService.class);
        serviceIntent.setAction("CONNECT");
        serviceIntent.putExtra("key", websocketKey);
        serviceIntent.putExtra("url", wsUrl);
        startService(serviceIntent);
        
        String statusText = isPrivate ? "🔒 Private Group: " + groupId : "Group: " + groupId;
        if (isGroupCreator) {
            statusText += " (You are the creator)";
        }
        groupInfoTv.setText("Connecting to " + statusText + "...");
        Toast.makeText(this, "Connecting to group...", Toast.LENGTH_SHORT).show();
        
        // Save to joined groups
        GroupChatListActivity.saveJoinedGroup(this, groupId, isPrivate, isGroupCreator);
    }
    
    /**
     * Save group password to SharedPreferences
     */
    private void saveGroupPassword(String groupId, String password) {
        SharedPreferences prefs = getSharedPreferences(PREFS_GROUP_PASSWORDS, Context.MODE_PRIVATE);
        prefs.edit().putString(groupId, password).apply();
    }
    
    /**
     * Get group password from SharedPreferences
     */
    private String getGroupPassword(String groupId) {
        SharedPreferences prefs = getSharedPreferences(PREFS_GROUP_PASSWORDS, Context.MODE_PRIVATE);
        return prefs.getString(groupId, null);
    }
    
    // For receiving messages
    // only react to messages with tag matching websocketKey
    private BroadcastReceiver messageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String key = intent.getStringExtra("key");
            if (websocketKey != null && websocketKey.equals(key)) {
                String message = intent.getStringExtra("message");
                
                runOnUiThread(() -> {
                    // Update connection status when welcome message is received
                    if (message.contains("Welcome to group chat")) {
                        isConnected = true;
                        String statusText = currentGroupId.startsWith("private_") ? "🔒 Private: " : "";
                        statusText += currentGroupId;
                        if (isGroupCreator) {
                            statusText += " (Creator)";
                        }
                        groupInfoTv.setText("Connected - " + statusText);
                        
                        // Show leave button when connected
                        if (leaveGroupBtn != null) {
                            leaveGroupBtn.setVisibility(View.VISIBLE);
                        }
                    }
                    
                    // Handle audio notification for join (backend sends JSON with audioFile)
                    // Backend sends: {"groupChatId":"...","senderId":"SYSTEM","content":"...","messageType":"JOIN_NOTIFICATION","audioFile":"angy-monkey-mp3.mp3",...}
                    if (message.contains("JOIN_NOTIFICATION") || message.contains("audioFile") || message.contains("angy-monkey")) {
                        try {
                            // Try to parse as JSON
                            org.json.JSONObject jsonMessage = new org.json.JSONObject(message);
                            String messageType = jsonMessage.optString("messageType", "");
                            String audioFile = jsonMessage.optString("audioFile", "");
                            if ("JOIN_NOTIFICATION".equals(messageType) || !audioFile.isEmpty()) {
                                // Play audio notification (monkey sound)
                                playJoinNotificationSound();
                            }
                        } catch (org.json.JSONException e) {
                            // Not JSON, check if it's a text message about joining
                            if (message.contains("has joined the group") && !message.contains("[History]")) {
                                playJoinNotificationSound();
                            }
                        }
                    }
                    
                    // Parse message - backend sends messages in format: "username: message" or system messages
                    // Also handles history messages: "[History] username: message"
                    boolean isSentByMe = false;
                    String displayMessage = message;
                    
                    // Check if it's a history message
                    if (message.startsWith("[History]")) {
                        displayMessage = message.replace("[History] ", "");
                    }
                    
                    // Check if message contains sender info
                    if (displayMessage.contains(":") && displayMessage.split(":").length > 1) {
                        String sender = displayMessage.split(":")[0].trim();
                        isSentByMe = currentUsername.equals(sender);
                    }
                    
                    // Skip duplicate messages (backend might send welcome message twice)
                    boolean isDuplicate = false;
                    for (ChatMessage existingMsg : messagesList) {
                        if (existingMsg.getMessage().equals(message)) {
                            isDuplicate = true;
                            break;
                        }
                    }
                    
                    if (!isDuplicate) {
                        // Add message to list
                        ChatMessage chatMessage = new ChatMessage(displayMessage, isSentByMe);
                        messagesList.add(chatMessage);
                        messageAdapter.notifyItemInserted(messagesList.size() - 1);
                        messagesRecyclerView.smoothScrollToPosition(messagesList.size() - 1);
                    }
                });
            }
        }
    };
    
    @Override
    protected void onStart() {
        super.onStart();
        LocalBroadcastManager.getInstance(this).registerReceiver(messageReceiver,
                new IntentFilter("WebSocketMessageReceived"));
    }
    
    @Override
    protected void onStop() {
        super.onStop();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(messageReceiver);
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Disconnect WebSocket when activity is destroyed (but don't remove from joined groups)
        disconnectFromGroup();
    }
    
    /**
     * Play audio notification sound when someone joins the group
     * Backend sends "angy-monkey-mp3.mp3" audio file notification
     */
    private void playJoinNotificationSound() {
        try {
            // Use system notification sound as fallback
            // In a real implementation, you would download and play the actual audio file
            // For now, we'll use Android's default notification sound
            android.media.RingtoneManager.getRingtone(
                getApplicationContext(),
                android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION)
            ).play();
            
            Log.d(TAG, "Played join notification sound");
        } catch (Exception e) {
            Log.e(TAG, "Error playing notification sound: " + e.getMessage());
        }
    }
}

