//package org.monitoringms.rabbit;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.monitoringms.model.MeasurementMessage;
//import org.monitoringms.service.MeasurementService;
//import org.springframework.amqp.rabbit.annotation.RabbitListener;
//import org.springframework.stereotype.Component;
//
//@Component
//public class MeasurementListener {
//
//  //private final ObjectMapper objectMapper;
//  private final MeasurementService measurementService;
//
//  public MeasurementListener(
//      MeasurementService measurementService) {//, ObjectMapper objectMapper) {
//    this.measurementService = measurementService;
//    //this.objectMapper = objectMapper;
//  }
//
//  @RabbitListener(queues = "#{systemEnvironment['INGEST_QUEUE']}")
//  public void consume(MeasurementMessage msg) {
//    measurementService.process(msg);
//  }
//}
package org.monitoringms.rabbit;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.monitoringms.model.MeasurementMessage;
import org.monitoringms.service.MeasurementService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class MeasurementListener {

  private final ObjectMapper objectMapper;
  private final MeasurementService measurementService;

  public MeasurementListener(MeasurementService measurementService, ObjectMapper objectMapper) {
    this.measurementService = measurementService;
    this.objectMapper = objectMapper;
  }

  @RabbitListener(queues = "data_collection_queue")
  public void consume(MeasurementMessage measurementMessage) {
    measurementService.process(measurementMessage);
  }

}
