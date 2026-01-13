package com.cyboard.app;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.java_websocket.handshake.ServerHandshake;

public class DmActivity extends AppCompatActivity implements WebSocketListener {

    // Base endpoint: /chat/{me}/{username}
    private static final String WS_BASE_URL =
            "ws://coms-3090-012.class.las.iastate.edu:8080/chat";

    private Button sendBtn;
    private Button backBtn;
    private Button connectBtn;
    private EditText msgEditText;
    private EditText peerEditText;
    private TextView msgTextView;
    private TextView titleText;
    private ScrollView messagesScrollView;
    private String meUsername;
    private String peerUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.message_nav);

        meUsername = normalizeUsername(getIntent().getStringExtra("USERNAME"));
        if (meUsername.isEmpty()) {
            meUsername = "Guest";
        }

        sendBtn            = findViewById(R.id.dm_send_btn);
        backBtn            = findViewById(R.id.back_btn);
        connectBtn         = findViewById(R.id.dm_connect_btn);
        msgEditText        = findViewById(R.id.dm_msg_edit_text);
        peerEditText       = findViewById(R.id.dm_user_edit);
        msgTextView        = findViewById(R.id.dm_messages_text_view);
        titleText          = findViewById(R.id.dm_title_text);
        messagesScrollView = findViewById(R.id.dm_messages_scroll_view);

        titleText.setText("Direct Message (" + meUsername + ")");

        DmWebSocketManager.getInstance().setWebSocketListener(this);
        connectBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String typed = normalizeUsername(peerEditText.getText().toString());
                if (typed.isEmpty()) {
                    Toast.makeText(DmActivity.this,
                            "Enter a username to chat with", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (typed.equals(meUsername)) {
                    Toast.makeText(DmActivity.this,
                            "You cannot DM yourself", Toast.LENGTH_SHORT).show();
                    return;
                }
                startDmWithPeer(typed);
            }
        });

        sendBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendCurrentMessage();
            }
        });

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DmWebSocketManager.getInstance().disconnectWebSocket();
                finish();
            }
        });

        SearchToggleHelper.attach(this);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        DmWebSocketManager.getInstance().removeWebSocketListener();
        DmWebSocketManager.getInstance().disconnectWebSocket();
    }

    private String normalizeUsername(String raw) {
        if(raw == null){
            return "";
        }
        raw = raw.trim();
        if (raw.startsWith("@")) {
            raw = raw.substring(1);
        }
        return raw;
    }

    private void startDmWithPeer(String peer) {
        peerUsername = peer;
        peer = normalizeUsername(peer);
        titleText.setText(peerUsername);
        msgTextView.setText("Connecting to " + peerUsername + "...\n");

        DmWebSocketManager.getInstance().disconnectWebSocket();
        String url = WS_BASE_URL + "/" + meUsername + "/" + peerUsername;
        DmWebSocketManager.getInstance().connectWebSocket(url);
    }

    private void sendCurrentMessage() {
        String body = msgEditText.getText().toString().trim();

        if (body.isEmpty()) {
            Toast.makeText(this, "Message cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }
        if (peerUsername == null || peerUsername.isEmpty()) {
            Toast.makeText(this, "Choose who to chat with first", Toast.LENGTH_SHORT).show();
            return;
        }

        DmWebSocketManager.getInstance().sendMessage(body);
        msgEditText.setText("");
    }

    private void appendMessageLine(String line) {
        String existing = msgTextView.getText().toString();
        if (existing == null) existing = "";
        msgTextView.setText(existing + "\n" + line);

        messagesScrollView.post(new Runnable() {
            @Override
            public void run() {
                messagesScrollView.fullScroll(View.FOCUS_DOWN);
            }
        });
    }

    @Override
    public void onWebSocketMessage(final String message) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                appendMessageLine(message);
            }
        });
    }

    @Override
    public void onWebSocketClose(final int code, final String reason, final boolean remote) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                String who = remote ? "server" : "client";
                appendMessageLine("[Connection closed by " + who + " : " + reason + "]");
            }
        });
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                appendMessageLine("[Connected]");
            }
        });
    }

    @Override
    public void onWebSocketError(final Exception ex) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                appendMessageLine("[Error: " + ex.getMessage() + "]");
            }
        });
    }
}