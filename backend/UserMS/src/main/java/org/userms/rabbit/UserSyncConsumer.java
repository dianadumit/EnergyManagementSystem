package org.userms.rabbit;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.stereotype.Service;
import org.userms.entity.User;
import org.userms.repository.UserRepository;

import java.util.Map;
import java.util.UUID;

@Service
public class UserSyncConsumer {

  private final UserRepository userRepository;

  public UserSyncConsumer(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @RabbitListener(queues = "sync.user.queue")
  public void onUserSync(
      Map<String, Object> msg,
      @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String routingKey
  ) {
    switch (routingKey) {

      case "user.created" -> handleUserCreated(msg);
      case "user.updated" -> handleUserUpdated(msg);
      case "user.deleted" -> handleUserDeleted(msg);

      default -> System.out.println("Unknown routing key: " + routingKey);
    }
  }

  private void handleUserCreated(Map<String, Object> msg) {
    UUID id = UUID.fromString((String) msg.get("id"));
    String username = (String) msg.get("username");
    String email = (String) msg.get("email");
    String role = (String) msg.get("role");

    if (!userRepository.existsById(id)) {
      userRepository.save(new User(id, username, email, role));
    }
  }

  private void handleUserUpdated(Map<String, Object> msg) {
    UUID id = UUID.fromString((String) msg.get("id"));
    userRepository.findById(id).ifPresent(user -> {
      user.setUsername((String) msg.get("username"));
      user.setEmail((String) msg.get("email"));
      user.setRole((String) msg.get("role"));
      userRepository.save(user);
    });
  }

  private void handleUserDeleted(Map<String, Object> msg) {
    UUID id = UUID.fromString((String) msg.get("id"));
    userRepository.deleteById(id);
  }
}
