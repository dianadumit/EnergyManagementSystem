package org.websocketms.customersupport.model;

import java.time.LocalDateTime;

public class ChatMessage {

  private String senderId;
  private String receiverId;
  private String senderRole;
  private String content;
  private LocalDateTime timestamp;

  public ChatMessage() {}

  public ChatMessage(String senderId, String receiverId,
      String senderRole, String content) {
    this.senderId = senderId;
    this.receiverId = receiverId;
    this.senderRole = senderRole;
    this.content = content;
    this.timestamp = LocalDateTime.now();
  }

  public String getSenderId() {
    return senderId;
  }

  public void setSenderId(String senderId) {
    this.senderId = senderId;
  }

  public String getReceiverId() {
    return receiverId;
  }

  public void setReceiverId(String receiverId) {
    this.receiverId = receiverId;
  }

  public String getSenderRole() {
    return senderRole;
  }

  public void setSenderRole(String senderRole) {
    this.senderRole = senderRole;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public LocalDateTime getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(LocalDateTime timestamp) {
    this.timestamp = timestamp;
  }
}
