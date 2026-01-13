package coms309.cyboard.app;

import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.util.*;

@Controller      // this is needed for this to be an endpoint to springboot
@ServerEndpoint(value = "/chat/{me}/{username}")  // me is username of the person sending dm, username is the username of person receiving.
public class ChatSocket {

  // cannot autowire static directly (instead we do it by the below
  // method
	private static MessageRepository msgRepo;

	/*
	 * Grabs the MessageRepository singleton from the Spring Application
	 * Context.  This works because of the @Controller annotation on this
	 * class and because the variable is declared as static.
	 * There are other ways to set this. However, this approach is
	 * easiest.
	 */
	@Autowired
	public void setMessageRepository(MessageRepository repo) {
		msgRepo = repo;  // we are setting the static variable
	}

	private static CyUserRepo userRepo;

	@Autowired
	public void setUserRepo(CyUserRepo repo) { userRepo = repo;}

	// Store all socket session and their corresponding username.
	private static Map<Session, String> sessionUsernameMap = new Hashtable<>();
	private static Map<String, Session> usernameSessionMap = new Hashtable<>();
	private static Map<Session, String> sessionOtherUserMap = new Hashtable<>();

	private final Logger logger = LoggerFactory.getLogger(ChatSocket.class);

	@OnOpen
	public void onOpen(Session session, @PathParam("me") String me, @PathParam("username") String username)
			throws IOException {

		logger.info("Entered into Open");

		if(!userRepo.existsByUsername(username)){
			logger.info("username not found");
			session.close();
			return;
		}

		// store connecting user information
		sessionUsernameMap.put(session, me);
		usernameSessionMap.put(me, session);
		sessionOtherUserMap.put(session, username);

		//Send chat history to the newly connected user
		sendMessageToPArticularUser(me, getChatHistory(me, username));

		// broadcast that new user joined
		String message = "User: " + me + " has joined the chat";
		sendMessageToPArticularUser(me, message);
		sendMessageToPArticularUser(username, message);
	}

	@OnMessage
	public void onMessage(Session session, String message) throws IOException {

		// Handle new messages
		logger.info("Entered into Message: Got Message:" + message);
		String me = sessionUsernameMap.get(session);
		String username = sessionOtherUserMap.get(session);

		// Validate users exist
		if(me == null || username == null){
			logger.info("Session users not found");
			return;
		}

		if(message.contains("http://coms-3090-012.class.las.iastate.edu:8080/post/")){
			//CALL POST REQUEST VIA FRONTEND
			message = message.replace("http://coms-3090-012.class.las.iastate.edu:8080/post/", "\n" + "WE WILL IMPLEMENT SHOWING POSTS LATER" + "\n" + "http://coms-3090-012.class.las.iastate.edu:8080/post/");
		}

		// send the message to the sender and receiver
		sendMessageToPArticularUser(username, me + ": " + message);
		sendMessageToPArticularUser(me, me + ": " + message);

		// Saving chat history to repository
		try {
			msgRepo.save(new Message(me, username, message));
		} catch(Exception e) {
			logger.info("Exception saving message: " + e.getMessage());
		}
	}

	@OnClose
	public void onClose(Session session) throws IOException {
		logger.info("Entered into Close");

		// remove the user connection information
		String me = sessionUsernameMap.get(session);
		String username = sessionOtherUserMap.get(session);

		sessionUsernameMap.remove(session);
		usernameSessionMap.remove(me);
		sessionOtherUserMap.remove(session);

		// broadcast that the user disconnected
		if(username != null) {
			String message = me + " disconnected";
			sendMessageToPArticularUser(username, message);
		}
	}

	@OnError
	public void onError(Session session, Throwable throwable) {
		// Do error handling here
		logger.info("Entered into Error");
		throwable.printStackTrace();
	}

	private void sendMessageToPArticularUser(String username, String message) {
		try {
			Session userSession = usernameSessionMap.get(username);
			if (userSession != null && userSession.isOpen()) {
				userSession.getBasicRemote().sendText(message);
			} else {
				logger.info("User " + username + " is not connected.");
			}
		} catch (IOException e) {
			logger.info("Exception: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private void broadcast(String message) {
		sessionUsernameMap.forEach((session, username) -> {
			try {
				if(session.isOpen()) {
					session.getBasicRemote().sendText(message);
				}
			}
			catch (IOException e) {
				logger.info("Exception: " + e.getMessage().toString());
				e.printStackTrace();
			}
		});
	}

	// Gets the Chat history from the repository
	private String getChatHistory() {
		List<Message> messages = msgRepo.findAll();

		// convert the list to a string
		StringBuilder sb = new StringBuilder();
		if(messages != null && messages.size() != 0) {
			for (Message message : messages) {
				sb.append(message.getUserName() + ": " + message.getContent() + "\n");
			}
		}
		return sb.toString();
	}

	// Gets the Chat history from the repository
	private String getChatHistory(String me, String username) {
		List<Message> messages = new ArrayList<>();
		messages.addAll(msgRepo.findByUserNameAndRecipientName(me, username));
		messages.addAll(msgRepo.findByUserNameAndRecipientName(username, me));

		messages.sort(Comparator.comparingLong(Message::getId));

		// convert the list to a string
		StringBuilder sb = new StringBuilder();
		if(messages != null && messages.size() != 0) {
			for (Message message : messages) {
				sb.append(message.getUserName() + ": " + message.getContent() + "\n");
			}
		}
		return sb.toString();
	}

} // end of Class
