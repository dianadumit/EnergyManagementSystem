package org.monitoringms.rabbit;

import org.monitoringms.entity.Device;
import org.monitoringms.repository.DeviceRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class DeviceSyncConsumer {

  private final DeviceRepository deviceRepository;

  public DeviceSyncConsumer(DeviceRepository deviceRepository) {
    this.deviceRepository = deviceRepository;
  }

  @RabbitListener(queues = "sync.device.queue")
  public void onDeviceSync(
      Map<String, Object> msg,
      @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String routingKey
  ) {

    switch (routingKey) {

      case "device.created" -> handleDeviceCreated(msg);
      case "device.updated" -> handleDeviceUpdated(msg);
      case "device.deleted" -> handleDeviceDeleted(msg);

      default -> System.out.println("Unknown routing key: " + routingKey);
    }
  }

  private void handleDeviceCreated(Map<String, Object> msg) {
    String id = (String) msg.get("id");
    String name = (String) msg.get("name");
    Double maxConsumption = (Double) msg.get("max_consumption");

    if (!deviceRepository.existsById(id)) {
      deviceRepository.save(new Device(id, name, maxConsumption));
    }
  }

  private void handleDeviceUpdated(Map<String, Object> msg) {
    String id = (String) msg.get("id");

    deviceRepository.findById(id).ifPresent(dev -> {
      dev.setName((String) msg.get("name"));
      dev.setMaxConsumption((Double) msg.get("max_consumption"));
      deviceRepository.save(dev);
    });
  }

  private void handleDeviceDeleted(Map<String, Object> msg) {
    String id = (String) msg.get("id");
    deviceRepository.deleteById(id);
  }
}
