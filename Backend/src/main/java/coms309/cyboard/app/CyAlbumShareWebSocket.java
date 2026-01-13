package coms309.cyboard.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class CyAlbumShareWebSocket extends TextWebSocketHandler {

    private static Set<WebSocketSession> sessions = new CopyOnWriteArraySet<>();
    private static Map<String, WebSocketSession> userSessions = new ConcurrentHashMap<>();

    @Autowired
    private CySharedAlbumRepo albumRepo;

    @Autowired
    private CySharedAlbumPostRepo albumPostRepo;

    @Autowired
    private CyPostRepo postRepo;

    @Autowired
    private CyUserRepo userRepo;

    private ObjectMapper objectMapper = new ObjectMapper();
    private static final String BASE_URL = "http://coms-3090-012.class.las.iastate.edu:8080";

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
        String username = extractUsername(session);
        if (username != null) {
            userSessions.put(username, session);

            String welcome = "Connected as: " + username + "\n" +
                    "Available commands:\n" +
                    "  create album {name}\n" +
                    "  list albums\n" +
                    "  get album {albumId}\n" +
                    "  add post {postId} to album {albumId}\n" +
                    "  delete post {postId} from album {albumId}\n" +
                    "  delete album {albumId}\n" +
                    "  share album {albumId} to {username}\n" +
                    "  share post {postId} to album {albumId} with {username}\n" +
                    "  help";

            session.sendMessage(new TextMessage(welcome));
            System.out.println("User connected: " + username);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload().trim();
        String username = extractUsername(session);

        if (payload.equalsIgnoreCase("help")) {
            sendHelp(session);
        }
        else if (payload.toLowerCase().startsWith("create album")) {
            handleCreateAlbum(payload, session, username);
        }
        else if (payload.equalsIgnoreCase("list albums")) {
            listAlbums(session, username);
        }
        else if (payload.toLowerCase().startsWith("get album")) {
            handleGetAlbum(payload, session);
        }
        else if (payload.toLowerCase().startsWith("add post")) {
            handleAddPostToAlbum(payload, session, username);
        }
        else if (payload.toLowerCase().startsWith("delete post")) {
            handleDeletePostFromAlbum(payload, session, username);
        }
        else if (payload.toLowerCase().startsWith("delete album")) {
            handleDeleteAlbum(payload, session, username);
        }
        else if (payload.toLowerCase().startsWith("share album")) {
            handleShareAlbum(payload, session, username);
        }
        else if (payload.toLowerCase().startsWith("share post")) {
            handleSharePost(payload, session, username);
        }
        else {
            session.sendMessage(new TextMessage("Unknown command. Type 'help' for available commands."));
        }
    }

    private void handleCreateAlbum(String command, WebSocketSession session, String username) throws IOException {
        try {
            String albumName = command.replace("create album", "").trim();

            if (albumName.isEmpty()) {
                session.sendMessage(new TextMessage("Format: create album {name}\nExample: create album My Photos"));
                return;
            }

            CyUser user = userRepo.getCyUserByUsername(username);
            if (user == null) {
                session.sendMessage(new TextMessage("User not found"));
                return;
            }

            CySharedAlbum album = new CySharedAlbum();
            album.setName(albumName);
            album.setOwner(user);

            CySharedAlbum savedAlbum = albumRepo.save(album);

            String response = String.format(
                    "Album created successfully!\n" +
                            "Album ID: %d\n" +
                            "Album Name: %s\n" +
                            "Owner: %s",
                    savedAlbum.getId(), savedAlbum.getName(), username
            );

            session.sendMessage(new TextMessage(response));

        } catch (Exception e) {
            session.sendMessage(new TextMessage("Error creating album: " + e.getMessage()));
        }
    }

    private void handleAddPostToAlbum(String command, WebSocketSession session, String username) throws IOException {
        try {
            String[] parts = command.split(" to album ");
            if (parts.length != 2) {
                session.sendMessage(new TextMessage("Format: add post {postId} to album {albumId}\nExample: add post 69 to album 1"));
                return;
            }

            Long postId = Long.valueOf(parts[0].replace("add post", "").trim());
            Long albumId = Long.valueOf(parts[1].trim());

            Optional<CySharedAlbum> album = albumRepo.findById(albumId);
            Optional<CyPost> post = postRepo.findById(postId);

            if (!album.isPresent()) {
                session.sendMessage(new TextMessage("Album " + albumId + " not found"));
                return;
            }
            if (!post.isPresent()) {
                session.sendMessage(new TextMessage("Post " + postId + " not found"));
                return;
            }

            if (!album.get().getOwner().getUsername().equals(username)) {
                session.sendMessage(new TextMessage("You can only add posts to your own albums"));
                return;
            }

            // FIXED: Use Album_Id instead of AlbumId
            List<CySharedAlbumPost> existing = albumPostRepo.findByAlbum_Id(albumId);
            for (CySharedAlbumPost ap : existing) {
                if (ap.getPost().getId().equals(postId)) {
                    session.sendMessage(new TextMessage("Post " + postId + " is already in album " + albumId));
                    return;
                }
            }

            CySharedAlbumPost albumPost = new CySharedAlbumPost();
            albumPost.setAlbum(album.get());
            albumPost.setPost(post.get());
            albumPostRepo.save(albumPost);

            session.sendMessage(new TextMessage("Post " + postId + " added to album " + albumId));

        } catch (NumberFormatException e) {
            session.sendMessage(new TextMessage("Format: add post {postId} to album {albumId}\nExample: add post 69 to album 1"));
        } catch (Exception e) {
            session.sendMessage(new TextMessage("Error adding post: " + e.getMessage()));
        }
    }

    private void handleDeletePostFromAlbum(String command, WebSocketSession session, String username) throws IOException {
        try {
            String[] parts = command.split(" from album ");
            if (parts.length != 2) {
                session.sendMessage(new TextMessage("Format: delete post {postId} from album {albumId}\nExample: delete post 69 from album 1"));
                return;
            }

            Long postId = Long.valueOf(parts[0].replace("delete post", "").trim());
            Long albumId = Long.valueOf(parts[1].trim());

            Optional<CySharedAlbum> album = albumRepo.findById(albumId);
            if (!album.isPresent()) {
                session.sendMessage(new TextMessage("Album " + albumId + " not found"));
                return;
            }

            if (!album.get().getOwner().getUsername().equals(username)) {
                session.sendMessage(new TextMessage("You can only delete posts from your own albums"));
                return;
            }

            // FIXED: Use Album_Id instead of AlbumId
            List<CySharedAlbumPost> albumPosts = albumPostRepo.findByAlbum_Id(albumId);
            boolean found = false;
            for (CySharedAlbumPost ap : albumPosts) {
                if (ap.getPost().getId().equals(postId)) {
                    albumPostRepo.delete(ap);
                    found = true;
                    break;
                }
            }

            if (found) {
                session.sendMessage(new TextMessage("Post " + postId + " removed from album " + albumId));
            } else {
                session.sendMessage(new TextMessage("Post " + postId + " not found in album " + albumId));
            }

        } catch (NumberFormatException e) {
            session.sendMessage(new TextMessage("Format: delete post {postId} from album {albumId}\nExample: delete post 69 from album 1"));
        } catch (Exception e) {
            session.sendMessage(new TextMessage("Error deleting post: " + e.getMessage()));
        }
    }

    private void handleDeleteAlbum(String command, WebSocketSession session, String username) throws IOException {
        try {
            Long albumId = Long.valueOf(command.replace("delete album", "").trim());

            Optional<CySharedAlbum> album = albumRepo.findById(albumId);
            if (!album.isPresent()) {
                session.sendMessage(new TextMessage("Album " + albumId + " not found"));
                return;
            }

            if (!album.get().getOwner().getUsername().equals(username)) {
                session.sendMessage(new TextMessage("You can only delete your own albums"));
                return;
            }

            // FIXED: Use Album_Id instead of AlbumId
            List<CySharedAlbumPost> posts = albumPostRepo.findByAlbum_Id(albumId);
            for (CySharedAlbumPost post : posts) {
                albumPostRepo.delete(post);
            }

            albumRepo.delete(album.get());
            session.sendMessage(new TextMessage("Album " + albumId + " deleted successfully"));

        } catch (NumberFormatException e) {
            session.sendMessage(new TextMessage("Format: delete album {albumId}\nExample: delete album 1"));
        } catch (Exception e) {
            session.sendMessage(new TextMessage("Error deleting album: " + e.getMessage()));
        }
    }

    private void handleShareAlbum(String command, WebSocketSession session, String sender) throws IOException {
        try {
            String[] parts = command.split(" to ");
            if (parts.length != 2) {
                session.sendMessage(new TextMessage("Format: share album {albumId} to {username}"));
                return;
            }

            String albumPart = parts[0].replace("share album", "").trim();
            String recipient = parts[1].trim();
            Long albumId = Long.valueOf(albumPart);

            Optional<CySharedAlbum> album = albumRepo.findById(albumId);
            if (!album.isPresent()) {
                session.sendMessage(new TextMessage("Album " + albumId + " not found"));
                return;
            }

            String albumURL = BASE_URL + "/shared-albums/" + albumId;
            String albumName = album.get().getName();

            String notification = String.format(
                    "Album shared from %s:\n" +
                            "Album: %s\n" +
                            "URL: %s",
                    sender, albumName, albumURL
            );

            sendToUser(recipient, notification);
            session.sendMessage(new TextMessage("Album shared to " + recipient));

        } catch (NumberFormatException e) {
            session.sendMessage(new TextMessage("Album ID must be a number"));
        } catch (Exception e) {
            session.sendMessage(new TextMessage("Error: " + e.getMessage()));
        }
    }

    private void handleSharePost(String command, WebSocketSession session, String sender) throws IOException {
        try {
            String[] parts = command.split(" with ");
            if (parts.length != 2) {
                session.sendMessage(new TextMessage("Format: share post {postId} to album {albumId} with {username}"));
                return;
            }

            String recipient = parts[1].trim();
            String[] middleParts = parts[0].split(" to album ");

            Long postId = Long.valueOf(middleParts[0].replace("share post", "").trim());
            Long albumId = Long.valueOf(middleParts[1].trim());

            Optional<CySharedAlbum> album = albumRepo.findById(albumId);
            Optional<CyPost> post = postRepo.findById(postId);

            if (!album.isPresent()) {
                session.sendMessage(new TextMessage("Album " + albumId + " not found"));
                return;
            }
            if (!post.isPresent()) {
                session.sendMessage(new TextMessage("Post " + postId + " not found"));
                return;
            }

            CySharedAlbumPost albumPost = new CySharedAlbumPost();
            albumPost.setAlbum(album.get());
            albumPost.setPost(post.get());
            albumPostRepo.save(albumPost);

            String postURL = BASE_URL + "/post/" + postId;
            String albumURL = BASE_URL + "/shared-albums/" + albumId;
            String postTitle = post.get().getTitle() != null ? post.get().getTitle() : "Untitled Post";

            String notification = String.format(
                    "Post shared from %s:\n" +
                            "Post: %s\n" +
                            "Post URL: %s\n" +
                            "Album: %s\n" +
                            "Album URL: %s",
                    sender, postTitle, postURL, album.get().getName(), albumURL
            );

            sendToUser(recipient, notification);
            session.sendMessage(new TextMessage("Post " + postId + " shared to album and sent to " + recipient));

        } catch (NumberFormatException e) {
            session.sendMessage(new TextMessage("ID must be a number"));
        } catch (Exception e) {
            session.sendMessage(new TextMessage("Error: " + e.getMessage()));
        }
    }

    private void handleGetAlbum(String command, WebSocketSession session) throws IOException {
        try {
            Long albumId = Long.valueOf(command.replace("get album", "").trim());
            Optional<CySharedAlbum> album = albumRepo.findById(albumId);

            if (!album.isPresent()) {
                session.sendMessage(new TextMessage("Album " + albumId + " not found"));
                return;
            }

            // FIXED: Use Album_Id instead of AlbumId
            List<CySharedAlbumPost> posts = albumPostRepo.findByAlbum_Id(albumId);
            String response = String.format(
                    "Album Details:\n" +
                            "ID: %d\n" +
                            "Name: %s\n" +
                            "Owner: %s\n" +
                            "Posts: %d\n" +
                            "URL: %s",
                    albumId, album.get().getName(), album.get().getOwner().getUsername(),
                    posts.size(), BASE_URL + "/shared-albums/" + albumId
            );

            session.sendMessage(new TextMessage(response));
        } catch (NumberFormatException e) {
            session.sendMessage(new TextMessage("Album ID must be a number"));
        }
    }

    private void listAlbums(WebSocketSession session, String username) throws IOException {
        try {
            CyUser user = userRepo.getCyUserByUsername(username);

            if (user == null) {
                session.sendMessage(new TextMessage("User '" + username + "' not found"));
                return;
            }

            List<CySharedAlbum> albums = albumRepo.findByOwner_Id(user.getId());

            if (albums.isEmpty()) {
                session.sendMessage(new TextMessage("No albums found"));
                return;
            }

            StringBuilder response = new StringBuilder("Your Albums:\n");
            for (CySharedAlbum album : albums) {
                response.append(String.format("[%d] %s (Owner: %s)\n",
                        album.getId(), album.getName(), album.getOwner().getUsername()));
            }

            session.sendMessage(new TextMessage(response.toString()));
        } catch (Exception e) {
            session.sendMessage(new TextMessage("Error listing albums: " + e.getMessage()));
        }
    }

    private void sendHelp(WebSocketSession session) throws IOException {
        String help = "Available Commands:\n\n" +
                "1. Create a new album:\n" +
                "   create album {name}\n" +
                "   Example: create album My Photos\n\n" +
                "2. List your albums:\n" +
                "   list albums\n\n" +
                "3. Get album details:\n" +
                "   get album {albumId}\n" +
                "   Example: get album 1\n\n" +
                "4. Add a post to your album:\n" +
                "   add post {postId} to album {albumId}\n" +
                "   Example: add post 69 to album 1\n\n" +
                "5. Delete a post from your album:\n" +
                "   delete post {postId} from album {albumId}\n" +
                "   Example: delete post 69 from album 1\n\n" +
                "6. Delete your album:\n" +
                "   delete album {albumId}\n" +
                "   Example: delete album 1\n\n" +
                "7. Share an album:\n" +
                "   share album {albumId} to {username}\n" +
                "   Example: share album 1 to jane_smith\n\n" +
                "8. Share a post to an album:\n" +
                "   share post {postId} to album {albumId} with {username}\n" +
                "   Example: share post 69 to album 1 with jane_smith\n\n" +
                "9. Show this help:\n" +
                "   help";

        session.sendMessage(new TextMessage(help));
    }

    private void sendToUser(String username, String message) throws IOException {
        WebSocketSession recipientSession = userSessions.get(username);
        if (recipientSession != null && recipientSession.isOpen()) {
            recipientSession.sendMessage(new TextMessage(message));
        } else {
            System.out.println("User " + username + " is not connected");
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, org.springframework.web.socket.CloseStatus status) throws Exception {
        sessions.remove(session);
        String username = extractUsername(session);
        if (username != null) {
            userSessions.remove(username);
            System.out.println("User disconnected: " + username);
        }
    }

    private String extractUsername(WebSocketSession session) {
        String uri = session.getUri().toString();
        if (uri.contains("/albumshare/")) {
            return uri.substring(uri.lastIndexOf("/") + 1);
        }
        return null;
    }
}
