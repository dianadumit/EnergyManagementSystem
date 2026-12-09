package org.devicems.rabbit;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class DeviceSyncPublisher {

  private final RabbitTemplate rabbitTemplate;

  public DeviceSyncPublisher(RabbitTemplate rabbitTemplate) {
    this.rabbitTemplate = rabbitTemplate;
  }

  public void sendDeviceCreated(UUID id, String name, double maxConsumption) {
    rabbitTemplate.convertAndSend(
        RabbitConfig.SYNC_EXCHANGE,
        "device.created",
        Map.of(
            "id", id.toString(),
            "name", name,
            "max_consumption", maxConsumption
        )
    );
  }

  public void sendDeviceUpdated(UUID id, String name, double maxConsumption) {
    rabbitTemplate.convertAndSend(
        RabbitConfig.SYNC_EXCHANGE,
        "device.updated",
        Map.of(
            "id", id.toString(),
            "name", name,
            "max_consumption", maxConsumption
        )
    );
  }

  public void sendDeviceDeleted(UUID id) {
    rabbitTemplate.convertAndSend(
        RabbitConfig.SYNC_EXCHANGE,
        "device.deleted",
        Map.of("id", id.toString())
    );
  }
}
