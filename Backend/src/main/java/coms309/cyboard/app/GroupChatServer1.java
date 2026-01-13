package coms309.cyboard.app;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;

// websocket url
@ServerEndpoint(value = "/groupchat/1/{groupId}/{username}")
@Component
public class GroupChatServer1 {

    // keeps track of who's in which group
    private static Map<String, Map<Session, String>> groupSessionMap = new ConcurrentHashMap<>();
    private static Map<String, Map<String, Session>> groupUsernameMap = new ConcurrentHashMap<>();
    private static Map<Session, String> sessionGroupMap = new Hashtable<>();

    // for logging stuff
    private final Logger logger = LoggerFactory.getLogger(GroupChatServer1.class);

    // talks to database
    private static GroupChatMessageRepository messageRepository;

    @Autowired
    public void setMessageRepository(GroupChatMessageRepository messageRepository) {
        GroupChatServer1.messageRepository = messageRepository;
    }

    // when someone joins
    @OnOpen
    public void onOpen(Session session, @PathParam("groupId") String groupId, @PathParam("username") String username) throws IOException {
        logger.info("[onOpen] User: " + username + " joining group: " + groupId);

        // make new group if it doesn't exist
        groupSessionMap.putIfAbsent(groupId, new Hashtable<>());
        groupUsernameMap.putIfAbsent(groupId, new Hashtable<>());

        Map<String, Session> usernameMap = groupUsernameMap.get(groupId);

        // kick them out if username already taken
        if (usernameMap.containsKey(username)) {
            session.getBasicRemote().sendText("Username already exists in this group");
            session.close();
            return;
        }

        // add them to the group
        groupSessionMap.get(groupId).put(session, username);
        usernameMap.put(username, session);
        sessionGroupMap.put(session, groupId);

        // send them old messages
        try {
            List<GroupChatMessage> previousMessages = messageRepository.findByGroupChatIdOrderBySentTimestampAsc(groupId);
            for (GroupChatMessage msg : previousMessages) {
                // Skip audio notifications in history
                if (!"JOIN_NOTIFICATION".equals(msg.getMessageType())) {
                    session.getBasicRemote().sendText("[History] " + msg.getSenderId() + ": " + msg.getContent());
                }
            }
        } catch (Exception e) {
            logger.error("[Load History Exception] " + e.getMessage());
        }

        // welcome message
        sendMessageToParticularUser(groupId, username, "Welcome to group chat " + groupId + ", " + username);

        // CREATE AND BROADCAST AUDIO NOTIFICATION FOR MONKEY SOUND
        try {
            GroupChatMessage audioNotification = new GroupChatMessage();
            audioNotification.setGroupChatId(groupId);
            audioNotification.setSenderId("SYSTEM");
            audioNotification.setContent(username + " has joined the group");
            audioNotification.setMessageType("JOIN_NOTIFICATION");
            audioNotification.setAudioFile("angy-monkey-mp3.mp3");
            audioNotification.setSentTimestamp(LocalDateTime.now());

            // Save to database
            messageRepository.save(audioNotification);

            // Broadcast as JSON to all users
            ObjectMapper mapper = new ObjectMapper();
            String jsonMessage = mapper.writeValueAsString(audioNotification);
            broadcastJson(groupId, jsonMessage);

            logger.info("[Audio Notification] Sent monkey sound for user: " + username);
        } catch (Exception e) {
            logger.error("[Audio Notification Exception] " + e.getMessage());
            // Fallback to text-only if JSON fails
            broadcast(groupId, "User: " + username + " has joined the group");
            saveMessageToDatabase(groupId, "SYSTEM", "User: " + username + " has joined the group");
        }
    }

    // when someone sends a message
    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        String groupId = sessionGroupMap.get(session);
        String username = groupSessionMap.get(groupId).get(session);

        logger.info("[onMessage] Group: " + groupId + " | " + username + ": " + message);

        // check if they're trying to DM someone
        if (message.startsWith("@")) {
            String[] split_msg = message.split("\\s+");

            // make sure they typed it right
            if (split_msg.length < 2) {
                sendMessageToParticularUser(groupId, username, "Invalid DM format. Use: @username message");
                return;
            }

            // get who they're messaging
            String destUserName = split_msg[0].substring(1);

            // get the actual message part
            StringBuilder actualMessageBuilder = new StringBuilder();
            for (int i = 1; i < split_msg.length; i++) {
                actualMessageBuilder.append(split_msg[i]).append(" ");
            }
            String actualMessage = actualMessageBuilder.toString();

            // send the DM if that person exists
            if (groupUsernameMap.get(groupId).containsKey(destUserName)) {
                sendMessageToParticularUser(groupId, destUserName, "[DM from " + username + "]: " + actualMessage);
                sendMessageToParticularUser(groupId, username, "[DM to " + destUserName + "]: " + actualMessage);
                saveMessageToDatabase(groupId, username, "@" + destUserName + " " + actualMessage);
            } else {
                sendMessageToParticularUser(groupId, username, "User " + destUserName + " not found in this group");
            }
        } else {
            // normal message, send to everyone
            broadcast(groupId, username + ": " + message);
            saveMessageToDatabase(groupId, username, message);
        }
    }

    // when someone leaves
    @OnClose
    public void onClose(Session session) {
        try {
            String groupId = sessionGroupMap.get(session);
            String username = groupSessionMap.get(groupId).get(session);

            logger.info("[onClose] Group: " + groupId + " | User: " + username);

            // remove them from everything
            groupSessionMap.get(groupId).remove(session);
            groupUsernameMap.get(groupId).remove(username);
            sessionGroupMap.remove(session);

            // tell everyone they left
            broadcast(groupId, username + " has left the group");
            saveMessageToDatabase(groupId, "SYSTEM", username + " has left the group");

            // delete group if nobody's left
            if (groupSessionMap.get(groupId).isEmpty()) {
                groupSessionMap.remove(groupId);
                groupUsernameMap.remove(groupId);
            }
        } catch (Exception e) {
            logger.error("[onClose Exception] " + e.getMessage());
        }
    }

    // if something breaks
    @OnError
    public void onError(Session session, Throwable throwable) {
        try {
            String groupId = sessionGroupMap.get(session);
            String username = groupSessionMap.get(groupId).get(session);
            logger.error("[onError] Group: " + groupId + " | User: " + username + ": " + throwable.getMessage());
        } catch (Exception e) {
            logger.error("[onError] " + throwable.getMessage());
        }
    }

    // send message to just one person
    private void sendMessageToParticularUser(String groupId, String username, String message) {
        try {
            groupUsernameMap.get(groupId).get(username).getBasicRemote().sendText(message);
        } catch (Exception e) {
            logger.error("[DM Exception] " + e.getMessage());
        }
    }

    // send message to everyone in group
    private void broadcast(String groupId, String message) {
        try {
            for (Map.Entry<Session, String> entry : groupSessionMap.get(groupId).entrySet()) {
                entry.getKey().getBasicRemote().sendText(message);
            }
        } catch (Exception e) {
            logger.error("[Broadcast Exception] " + e.getMessage());
        }
    }

    // send JSON message to everyone in group
    private void broadcastJson(String groupId, String jsonMessage) {
        try {
            for (Map.Entry<Session, String> entry : groupSessionMap.get(groupId).entrySet()) {
                entry.getKey().getBasicRemote().sendText(jsonMessage);
            }
        } catch (Exception e) {
            logger.error("[Broadcast JSON Exception] " + e.getMessage());
        }
    }

    // save to database
    private void saveMessageToDatabase(String groupId, String senderId, String content) {
        try {
            GroupChatMessage message = new GroupChatMessage();
            message.setGroupChatId(groupId);
            message.setSenderId(senderId);
            message.setContent(content);
            message.setMessageType("CHAT");
            message.setSentTimestamp(LocalDateTime.now());
            messageRepository.save(message);
        } catch (Exception e) {
            logger.error("[Database Save Exception] " + e.getMessage());
        }
    }
}
