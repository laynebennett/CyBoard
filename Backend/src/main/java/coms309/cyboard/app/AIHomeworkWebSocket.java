package coms309.cyboard.app;

import com.google.cloud.vertexai.VertexAI;
import com.google.cloud.vertexai.api.GenerateContentResponse;
import com.google.cloud.vertexai.generativeai.GenerativeModel;
import com.google.cloud.vertexai.generativeai.ResponseHandler;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/websocket/ai-homework")
@Component
public class AIHomeworkWebSocket {

    private static final Logger logger = LoggerFactory.getLogger(AIHomeworkWebSocket.class);
    private static Map<Session, String> userSessions = new ConcurrentHashMap<>();

    private static final String PROJECT_ID = "dazzling-mantra-478200-g9";
    private static final String LOCATION = "us-central1";
    private static final String MODEL_NAME = "gemini-2.5-flash";

    @OnOpen
    public void onOpen(Session session) throws IOException {
        logger.info("New AI homework connection: " + session.getId());
        session.getBasicRemote().sendText("Connected to AI Homework Assistant. Send 'AUTH:username' first.");
    }

    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        if (message.startsWith("AUTH:")) {
            String username = message.substring(5).trim();
            userSessions.put(session, username);
            logger.info("User authenticated: " + username);
            session.getBasicRemote().sendText("Hello " + username + "! Ask me any homework question.");
            return;
        }

        if (!userSessions.containsKey(session)) {
            session.getBasicRemote().sendText("Please authenticate first by sending 'AUTH:your_username'");
            return;
        }

        String username = userSessions.get(session);
        logger.info("Question from " + username + ": " + message);

        try {
            // Initialize Vertex AI
            try (VertexAI vertexAI = new VertexAI(PROJECT_ID, LOCATION)) {
                GenerativeModel model = new GenerativeModel(MODEL_NAME, vertexAI);

                GenerateContentResponse response = model.generateContent(message);
                String aiResponse = ResponseHandler.getText(response);

                logger.info("AI Response: " + aiResponse);
                session.getBasicRemote().sendText(aiResponse);
            }
        } catch (Exception e) {
            logger.error("Error getting AI response", e);
            session.getBasicRemote().sendText("Sorry, I encountered an error: " + e.getMessage());
        }
    }

    @OnClose
    public void onClose(Session session) {
        String username = userSessions.remove(session);
        logger.info("Connection closed for user: " + username);
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        logger.error("Error on session " + session.getId(), throwable);
        userSessions.remove(session);
    }
}
