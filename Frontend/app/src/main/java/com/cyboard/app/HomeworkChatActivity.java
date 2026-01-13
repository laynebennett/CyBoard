package com.cyboard.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity for homework helper chat using AI WebSocket
 * Connects to /websocket/ai-homework endpoint
 * 
 * @author Aaryamann Dev Sharma
 * @version 1.0
 * @since Demo 3
 */
public class HomeworkChatActivity extends AppCompatActivity {

    private static final String TAG = "HomeworkChat";
    private static final String SERVER_URL = "http://coms-3090-012.class.las.iastate.edu:8080";
    private static final String WS_SERVER_URL = "ws://coms-3090-012.class.las.iastate.edu:8080";
    private static final String WS_ENDPOINT = "/websocket/ai-homework";
    private static final String WEBSOCKET_KEY = "homework_chat";
    private static final String URL_HISTORY = SERVER_URL + "/homework-chat/history";
    
    private RecyclerView messagesRecyclerView;
    private MessageAdapter messageAdapter;
    private List<ChatMessage> messagesList;
    
    private EditText messageEditText;
    private Button sendButton;
    private Button backButton;
    private TextView chatStatusText;
    
    private String currentUsername;
    private boolean isConnected = false;
    private boolean isAuthenticated = false;
    private String pendingMessage = null; // Store message to send after auth

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_homework_chat);
        
        // Get username from intent
        currentUsername = getIntent().getStringExtra("USERNAME");
        if (currentUsername == null || currentUsername.isEmpty()) {
            Toast.makeText(this, "Username not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Initialize views
        messagesRecyclerView = findViewById(R.id.messages_recycler_view);
        messageEditText = findViewById(R.id.message_edit_text);
        sendButton = findViewById(R.id.send_button);
        backButton = findViewById(R.id.back_button);
        chatStatusText = findViewById(R.id.chat_status_text);
        
        // Initialize data
        messagesList = new ArrayList<>();
        messageAdapter = new MessageAdapter(messagesList, currentUsername);
        messagesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        messagesRecyclerView.setHasFixedSize(true);
        messagesRecyclerView.setAdapter(messageAdapter);
        
        // Setup button listeners
        backButton.setOnClickListener(v -> finish());
        
        sendButton.setOnClickListener(v -> sendMessage());
        
        // Load chat history first, then connect to WebSocket
        loadChatHistory();
        
        // Delay connection slightly to ensure service is ready
        messageEditText.postDelayed(() -> connectToChat(), 500);
    }
    
    /**
     * Loads chat history from backend REST API
     */
    private void loadChatHistory() {
        String url = URL_HISTORY + "/" + currentUsername;
        
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            org.json.JSONObject msgJson = response.getJSONObject(i);
                            String content = msgJson.optString("content", "");
                            boolean isUserMessage = msgJson.optBoolean("isUserMessage", true);
                            String timestamp = msgJson.optString("sentTimestamp", "");
                            
                            if (!content.isEmpty()) {
                                ChatMessage chatMessage = new ChatMessage(content, isUserMessage);
                                chatMessage.setTimestamp(formatTimestamp(timestamp));
                                messagesList.add(chatMessage);
                            }
                        }
                        messageAdapter.notifyDataSetChanged();
                        if (messagesList.size() > 0) {
                            messagesRecyclerView.smoothScrollToPosition(messagesList.size() - 1);
                        }
                    } catch (org.json.JSONException e) {
                        Log.e(TAG, "Error parsing chat history: " + e.getMessage());
                    }
                },
                error -> {
                    Log.e(TAG, "Error loading chat history: " + error.getMessage());
                    // Continue anyway - history is optional
                }
        );
        
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }
    
    /**
     * Connects to the homework chat WebSocket
     */
    private void connectToChat() {
        String wsUrl = WS_SERVER_URL + WS_ENDPOINT;
        Log.d(TAG, "Attempting to connect to: " + wsUrl);
        
        Intent serviceIntent = new Intent(this, WebSocketService.class);
        serviceIntent.setAction("CONNECT");
        serviceIntent.putExtra("key", WEBSOCKET_KEY);
        serviceIntent.putExtra("url", wsUrl);
        startService(serviceIntent);
        
        chatStatusText.setText("Connecting...");
        
        // Add welcome message
        addMessage("Connecting to Homework Helper...", false);
    }
    
    /**
     * Sends a message to the chat bot
     */
    private void sendMessage() {
        String message = messageEditText.getText().toString().trim();
        if (message.isEmpty()) {
            return;
        }
        
        // Clear input
        messageEditText.setText("");
        
        // Add user message to UI
        addMessage(message, true);
        
        // If not authenticated, store message and send AUTH first
        if (!isAuthenticated) {
            pendingMessage = message;
            authenticateAndSend();
        } else {
            // Send message via WebSocket
            sendWebSocketMessage(message);
        }
    }
    
    /**
     * Authenticates with the WebSocket
     */
    private void authenticateAndSend() {
        // Send AUTH message first
        String authMessage = "AUTH:" + currentUsername;
        sendWebSocketMessage(authMessage);
    }
    
    /**
     * Sends a message through the WebSocket service
     */
    private void sendWebSocketMessage(String message) {
        Intent intent = new Intent("SendWebSocketMessage");
        intent.putExtra("key", WEBSOCKET_KEY);
        intent.putExtra("message", message);
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
    }
    
    /**
     * Adds a message to the chat UI
     */
    private void addMessage(String message, boolean isSentByMe) {
        ChatMessage chatMessage = new ChatMessage(message, isSentByMe);
        // Set current timestamp
        chatMessage.setTimestamp(formatTimestamp(getCurrentTimestamp()));
        messagesList.add(chatMessage);
        messageAdapter.notifyItemInserted(messagesList.size() - 1);
        messagesRecyclerView.smoothScrollToPosition(messagesList.size() - 1);
    }
    
    /**
     * BroadcastReceiver for WebSocket messages
     */
    private BroadcastReceiver messageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String key = intent.getStringExtra("key");
            if (WEBSOCKET_KEY.equals(key)) {
                String message = intent.getStringExtra("message");
                
                runOnUiThread(() -> {
                    Log.d(TAG, "Received WebSocket message: " + message);
                    
                    // Handle connection success from WebSocketService
                    if ("CONNECTED".equals(message)) {
                        isConnected = true;
                        chatStatusText.setText("Connected - Waiting for server...");
                        addMessage("Connected! Authenticating...", false);
                        return;
                    }
                    
                    // Handle connection errors
                    if (message.startsWith("ERROR:")) {
                        String error = message.substring(6);
                        chatStatusText.setText("Connection Error");
                        addMessage("Connection failed: " + error, false);
                        Toast.makeText(HomeworkChatActivity.this, "WebSocket Error: " + error, Toast.LENGTH_LONG).show();
                        return;
                    }
                    
                    // Handle connection closed
                    if (message.startsWith("CLOSED:")) {
                        String reason = message.substring(7);
                        chatStatusText.setText("Disconnected");
                        addMessage("Connection closed: " + reason, false);
                        return;
                    }
                    
                    // Handle connection status from server
                    if (message.contains("Connected to AI Homework Assistant")) {
                        isConnected = true;
                        chatStatusText.setText("Connected - Homework Helper");
                        // Send AUTH message
                        sendWebSocketMessage("AUTH:" + currentUsername);
                        return;
                    }
                    
                    // Handle chat history from backend
                    if (message.startsWith("[History]")) {
                        // History is already loaded via REST API, so we can skip this
                        // or parse it if needed
                        String historyContent = message.replace("[History]", "").trim();
                        if (!historyContent.isEmpty()) {
                            // Parse history lines if needed
                            String[] lines = historyContent.split("\n");
                            for (String line : lines) {
                                if (line.trim().isEmpty()) continue;
                                boolean isUser = line.startsWith("You: ");
                                String content = isUser ? line.substring(5) : (line.startsWith("AI: ") ? line.substring(4) : line);
                                if (!content.isEmpty()) {
                                    ChatMessage chatMessage = new ChatMessage(content, isUser);
                                    chatMessage.setTimestamp(formatTimestamp(getCurrentTimestamp()));
                                    messagesList.add(chatMessage);
                                }
                            }
                            messageAdapter.notifyDataSetChanged();
                            if (messagesList.size() > 0) {
                                messagesRecyclerView.smoothScrollToPosition(messagesList.size() - 1);
                            }
                        }
                        return;
                    }
                    
                    // Handle authentication confirmation
                    if (message.contains("Hello " + currentUsername) || message.contains("Ask me any homework question")) {
                        isAuthenticated = true;
                        chatStatusText.setText("Ready - Ask your question!");
                        // Send pending message if there is one
                        if (pendingMessage != null) {
                            sendWebSocketMessage(pendingMessage);
                            pendingMessage = null;
                        }
                        // Don't add this as a chat message, it's just a status
                        return;
                    }
                    
                    // Handle authentication error
                    if (message.contains("Please authenticate")) {
                        if (!isAuthenticated) {
                            sendWebSocketMessage("AUTH:" + currentUsername);
                        }
                        return;
                    }
                    
                    // Handle error messages
                    if (message.contains("Sorry, I encountered an error")) {
                        addMessage(message, false);
                        return;
                    }
                    
                    // Add AI response as a message
                    if (isAuthenticated && !message.contains("Connected") && !message.contains("Hello") 
                        && !message.startsWith("ERROR:") && !message.startsWith("CLOSED:")) {
                        addMessage(message, false);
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
        // Disconnect WebSocket
        disconnectFromChat();
    }
    
    /**
     * Disconnects from the chat WebSocket
     */
    private void disconnectFromChat() {
        Intent serviceIntent = new Intent(this, WebSocketService.class);
        serviceIntent.setAction("DISCONNECT");
        serviceIntent.putExtra("key", WEBSOCKET_KEY);
        startService(serviceIntent);
    }
    
    /**
     * Formats a timestamp string into a readable format.
     * 
     * @param timestampStr the timestamp string (ISO-8601 format or empty)
     * @return formatted timestamp string
     */
    private String formatTimestamp(String timestampStr) {
        if (timestampStr == null || timestampStr.isEmpty()) {
            return "";
        }
        
        try {
            if (timestampStr.contains("T")) {
                String[] parts = timestampStr.split("T");
                if (parts.length == 2) {
                    String date = parts[0];
                    String time = parts[1];
                    if (time.contains(".")) {
                        time = time.substring(0, time.indexOf("."));
                    }
                    String[] dateParts = date.split("-");
                    if (dateParts.length == 3) {
                        int year = Integer.parseInt(dateParts[0]);
                        int month = Integer.parseInt(dateParts[1]);
                        int day = Integer.parseInt(dateParts[2]);
                        
                        String[] timeParts = time.split(":");
                        int hour = Integer.parseInt(timeParts[0]);
                        int minute = Integer.parseInt(timeParts[1]);
                        
                        String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                                               "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
                        String monthName = monthNames[month - 1];
                        
                        String amPm = "AM";
                        if (hour >= 12) {
                            amPm = "PM";
                            if (hour > 12) hour -= 12;
                        }
                        if (hour == 0) hour = 12;
                        
                        return String.format("%s %d, %d %d:%02d %s", monthName, day, year, hour, minute, amPm);
                    }
                }
            }
            return timestampStr.length() > 16 ? timestampStr.substring(0, 16) : timestampStr;
        } catch (Exception e) {
            Log.e(TAG, "Error formatting timestamp: " + e.getMessage());
            return "";
        }
    }
    
    /**
     * Gets current timestamp in ISO-8601 format for new messages.
     * 
     * @return current timestamp as ISO-8601 string
     */
    private String getCurrentTimestamp() {
        // Use System.currentTimeMillis() for API 24+ compatibility
        long currentTime = System.currentTimeMillis();
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US);
        return sdf.format(new java.util.Date(currentTime));
    }
}

