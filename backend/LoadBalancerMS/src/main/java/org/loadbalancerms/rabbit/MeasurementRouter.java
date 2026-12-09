package org.loadbalancerms.rabbit;

import org.loadbalancerms.model.MeasurementMessage;
import org.loadbalancerms.service.RoutingService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class MeasurementRouter {

  private final RoutingService routingService;

  public MeasurementRouter(RoutingService routingService) {
    this.routingService = routingService;
  }

  @RabbitListener(queues = "data_collection_queue")
  public void receiveMeasurement(MeasurementMessage msg) {
    routingService.route(msg);
  }
}
