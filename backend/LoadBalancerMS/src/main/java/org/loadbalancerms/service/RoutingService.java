package org.loadbalancerms.service;

import org.loadbalancerms.model.MeasurementMessage;
import org.loadbalancerms.rabbit.RabbitConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Service
public class RoutingService {

  private final RabbitTemplate rabbitTemplate;
  @Value("${LB_USERS}")
  private int USERS;

  public RoutingService(RabbitTemplate rabbitTemplate) {
    this.rabbitTemplate = rabbitTemplate;
  }

  public void route(MeasurementMessage msg) {

    int queueIndex = Math.abs(msg.getUserId().hashCode()) % USERS;
    String queueName = "ingest.user." + queueIndex;

    rabbitTemplate.convertAndSend(
        queueName,
        msg
    );
  }
}

