package org.userms.rabbit;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class SyncPublisher {

  private final RabbitTemplate rabbitTemplate;

  public SyncPublisher(RabbitTemplate rabbitTemplate) {
    this.rabbitTemplate = rabbitTemplate;
  }

  public void sendUserCreated(UUID id, String username) {
    rabbitTemplate.convertAndSend(
        RabbitConfig.SYNC_EXCHANGE,
        "user.created",
        Map.of(
            "id", id.toString(),
            "username", username
        )
    );
  }

  public void sendUserUpdated(UUID id, String username) {
    rabbitTemplate.convertAndSend(
        RabbitConfig.SYNC_EXCHANGE,
        "user.updated",
        Map.of(
            "id", id.toString(),
            "username", username
        )
    );
  }

  public void sendUserDeleted(UUID id) {
    rabbitTemplate.convertAndSend(
        RabbitConfig.SYNC_EXCHANGE,
        "user.deleted",
        Map.of("id", id.toString())
    );
  }
}
