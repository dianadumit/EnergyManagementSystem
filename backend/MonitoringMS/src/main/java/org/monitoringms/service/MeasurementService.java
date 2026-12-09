package org.monitoringms.service;

import org.monitoringms.entity.HourlyConsumption;
import org.monitoringms.model.MeasurementMessage;
import org.monitoringms.model.OverconsumptionNotification;
import org.monitoringms.rabbit.RabbitConfig;
import org.monitoringms.repository.DeviceRepository;
import org.monitoringms.repository.HourlyConsumptionRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.LocalDateTime;

@Service
public class MeasurementService {

  private final HourlyConsumptionRepository hourlyConsumptionRepository;
  private final DeviceRepository deviceRepository;
  private final RabbitTemplate rabbitTemplate;

  public MeasurementService(HourlyConsumptionRepository hourlyConsumptionRepository, DeviceRepository deviceRepository, RabbitTemplate rabbitTemplate) {
    this.hourlyConsumptionRepository = hourlyConsumptionRepository;
    this.deviceRepository = deviceRepository;
    this.rabbitTemplate = rabbitTemplate;
  }

  public void process(MeasurementMessage measurementMessage) {
    if (!deviceRepository.existsById(measurementMessage.getDeviceId())) {
      System.out.println("Ignoring measurement: device no longer exists!");
      return;
    }
    LocalDateTime timestamp = LocalDateTime.parse(measurementMessage.getTimestamp());
    Date sqlDate = Date.valueOf(timestamp.toLocalDate());
    int hour = timestamp.getHour();
    double value = measurementMessage.getMeasurementValue();

    var device = deviceRepository.findById(measurementMessage.getDeviceId()).orElse(null);

    if (device == null) {
      return;
    }

    if (value > device.getMaxConsumption()) {
      System.out.println("Overconsumption detected for device " + measurementMessage.getDeviceId());
      System.out.println("and user " + measurementMessage.getUserId());

      rabbitTemplate.convertAndSend(
          RabbitConfig.SYNC_EXCHANGE,
          "overconsumption.alert",
          new OverconsumptionNotification(
              measurementMessage.getDeviceId(),
              measurementMessage.getUserId(),
              value,
              device.getMaxConsumption(),
              measurementMessage.getTimestamp()
          )
      );
    }


    HourlyConsumption existing = hourlyConsumptionRepository.findAllByDeviceIdAndDate(
            measurementMessage.getDeviceId(), sqlDate)
        .stream()
        .filter(e -> e.getHour() == hour)
        .findFirst()
        .orElse(null);

    if (existing == null) {
      HourlyConsumption hourlyConsumption = new HourlyConsumption();
      hourlyConsumption.setDeviceId(measurementMessage.getDeviceId());
      hourlyConsumption.setDate(sqlDate);
      hourlyConsumption.setHour(hour);
      hourlyConsumption.setConsumption(value);
      hourlyConsumptionRepository.save(hourlyConsumption);
    } else {
      existing.setConsumption(existing.getConsumption() + value);
      hourlyConsumptionRepository.save(existing);
    }
  }
}
