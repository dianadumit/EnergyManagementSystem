package org.websocketms.customersupport.controller;

import java.time.LocalDateTime;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.websocketms.customersupport.chatbot.SupportChatbot;
import org.websocketms.customersupport.model.ChatMessage;

@Controller
public class ChatWsController {

  private static final String ADMIN_ID = "49325594-f037-422e-a466-6dc5efd7b966";

  private final SimpMessagingTemplate messagingTemplate;
  private final SupportChatbot chatbot;

  public ChatWsController(
      SimpMessagingTemplate messagingTemplate,
      SupportChatbot chatbot
  ) {
    this.messagingTemplate = messagingTemplate;
    this.chatbot = chatbot;
  }

  @MessageMapping("/chat.send")
  public void send(ChatMessage msg) {

    msg.setTimestamp(LocalDateTime.now());

    if ("CLIENT".equals(msg.getSenderRole())
        && msg.getContent() != null
        && msg.getContent().startsWith("auto:")) {

      String response = chatbot.reply(msg.getContent());

      ChatMessage botMsg = new ChatMessage(
          "BOT",
          msg.getSenderId(),
          "BOT",
          response
      );
      botMsg.setTimestamp(LocalDateTime.now());

      messagingTemplate.convertAndSend(
          "/queue/chat.client." + msg.getSenderId(),
          botMsg
      );
      return;
    }

    if ("CLIENT".equals(msg.getSenderRole())) {

      msg.setReceiverId(ADMIN_ID);

      messagingTemplate.convertAndSend(
          "/queue/chat.admin." + msg.getReceiverId(),
          msg
      );

      messagingTemplate.convertAndSend(
          "/queue/chat.client." + msg.getSenderId(),
          msg
      );

    } else {
      messagingTemplate.convertAndSend(
          "/queue/chat.client." + msg.getReceiverId(),
          msg
      );

      messagingTemplate.convertAndSend(
          "/queue/chat.admin." + msg.getSenderId(),
          msg
      );
    }
  }
}
