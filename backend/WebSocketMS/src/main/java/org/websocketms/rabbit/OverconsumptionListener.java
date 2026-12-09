package org.websocketms.rabbit;

import org.websocketms.model.OverconsumptionNotification;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class OverconsumptionListener {

  private final SimpMessagingTemplate messagingTemplate;

  public OverconsumptionListener(SimpMessagingTemplate messagingTemplate) {
    this.messagingTemplate = messagingTemplate;
  }

  @RabbitListener(
      queues = "sync.overconsumption.queue",
      containerFactory = "rabbitListenerContainerFactory"
  )
  public void receive(OverconsumptionNotification notif) {
    System.out.println("SENDING TO TOPIC:"+ notif.getUserId());

    messagingTemplate.convertAndSend(
        "/topic/alerts/" + notif.getUserId(),
        notif
    );
  }
}