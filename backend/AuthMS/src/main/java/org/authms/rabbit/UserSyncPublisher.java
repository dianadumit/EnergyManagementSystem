package org.authms.rabbit;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class UserSyncPublisher {

  private final RabbitTemplate rabbitTemplate;

  public UserSyncPublisher(RabbitTemplate rabbitTemplate) {
    this.rabbitTemplate = rabbitTemplate;
  }

  public void publishUserCreated(UUID id, String username, String email, String role) {
    rabbitTemplate.convertAndSend(
        RabbitConfig.SYNC_EXCHANGE,
        "user.created",
        Map.of(
            "id", id.toString(),
            "username", username,
            "email", email,
            "role", role
        )
    );
  }
}
