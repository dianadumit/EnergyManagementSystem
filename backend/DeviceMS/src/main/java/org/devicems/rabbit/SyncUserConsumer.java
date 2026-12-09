package org.devicems.rabbit;

import org.devicems.entity.User;
import org.devicems.repository.UserRepository;
import org.devicems.repository.UserDeviceRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class SyncUserConsumer {

  private final UserRepository userRepository;
  private final UserDeviceRepository userDeviceRepository;

  public SyncUserConsumer(UserRepository userRepository,
      UserDeviceRepository userDeviceRepository) {
    this.userRepository = userRepository;
    this.userDeviceRepository = userDeviceRepository;
  }

  @RabbitListener(queues = "sync.userclone.queue")
  public void onUserSync(
      Map<String, Object> msg,
      @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String routingKey
  ) {

    switch (routingKey) {

      case "user.created" -> handleUserCreated(msg);
      case "user.updated" -> handleUserUpdated(msg);
      case "user.deleted" -> handleUserDeleted(msg);

      default -> {
        System.out.println("Ignoring unknown routing key: " + routingKey);
      }
    }
  }

  private void handleUserCreated(Map<String, Object> msg) {

    UUID id = UUID.fromString((String) msg.get("id"));
    String username = (String) msg.get("username");

    if (!userRepository.existsById(id)) {
      userRepository.save(new User(id, username));
    }
  }

  private void handleUserUpdated(Map<String, Object> msg) {

    UUID id = UUID.fromString((String) msg.get("id"));
    String username = (String) msg.get("username");

    userRepository.findById(id).ifPresent(user -> {
      user.setUsername(username);
      userRepository.save(user);
    });
  }

  private void handleUserDeleted(Map<String, Object> msg) {

    UUID id = UUID.fromString((String) msg.get("id"));
    userDeviceRepository.findByUserId(id)
        .forEach(userDeviceRepository::delete);
    userRepository.deleteById(id);
  }
}
