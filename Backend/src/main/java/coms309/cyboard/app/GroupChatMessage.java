package coms309.cyboard.app;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "group_chat_messages")
public class GroupChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "group_message_id")
    private Long groupMessageId;

    @Column(name = "group_chat_id", nullable = false)
    private String groupChatId;

    @Column(name = "sender_id", nullable = false)
    private String senderId;

    @Lob
    @Column(name = "content", nullable = false)
    private String content;

    @Column(name = "sent_timestamp", nullable = false)
    private LocalDateTime sentTimestamp;

    @Column(name = "message_type")
    private String messageType; // "CHAT" or "JOIN_NOTIFICATION"

    @Column(name = "audio_file")
    private String audioFile; // e.g., "angy-monkey-mp3.mp3"

    // Default constructor
    public GroupChatMessage() {
    }

    // Getters and Setters
    public Long getGroupMessageId() {
        return groupMessageId;
    }

    public void setGroupMessageId(Long groupMessageId) {
        this.groupMessageId = groupMessageId;
    }

    public String getGroupChatId() {
        return groupChatId;
    }

    public void setGroupChatId(String groupChatId) {
        this.groupChatId = groupChatId;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getSentTimestamp() {
        return sentTimestamp;
    }

    public void setSentTimestamp(LocalDateTime sentTimestamp) {
        this.sentTimestamp = sentTimestamp;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    public String getAudioFile() {
        return audioFile;
    }

    public void setAudioFile(String audioFile) {
        this.audioFile = audioFile;
    }
}
