package org.websocketms.customersupport.chatbot;

import org.springframework.stereotype.Component;

@Component
public class SupportChatbot {

  public String reply(String message) {

    message = message.toLowerCase();

    if (message.contains("hello") || message.contains("hi"))
      return "Hello! How can I help you today?";

    if (message.contains("device") && message.contains("add"))
      return "To add a device, go to Devices → Add Device.";

    if (message.contains("assign"))
      return "Only admins can assign devices to users.";

    if (message.contains("consumption"))
      return "You can view energy consumption in the View Consumption section.";

    if (message.contains("overconsumption"))
      return "You will receive a notification when a device exceeds its limit.";

    if (message.contains("password"))
      return "You can reset your password from the login page.";

    if (message.contains("login"))
      return "Make sure your credentials are correct and try again.";

    if (message.contains("logout"))
      return "Click the Logout button in the top menu.";

    if (message.contains("support"))
      return "You are currently chatting with customer support.";

    if (message.contains("thanks") || message.contains("thank you"))
      return "You're welcome!";

    return "I'm sorry, I didn't understand your question. Please try again.";
  }
}
