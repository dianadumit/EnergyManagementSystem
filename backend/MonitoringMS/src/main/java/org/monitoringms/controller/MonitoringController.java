package org.monitoringms.controller;

import org.monitoringms.entity.HourlyConsumption;
import org.monitoringms.repository.HourlyConsumptionRepository;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.util.List;

@RestController
@RequestMapping("/monitoring")
public class MonitoringController {

  private final HourlyConsumptionRepository repository;

  public MonitoringController(HourlyConsumptionRepository repository) {
    this.repository = repository;
  }

  @GetMapping("/{deviceId}/{day}")
  public List<HourlyConsumption> getDaily(
      @PathVariable String deviceId,
      @PathVariable String day) {

    return repository.findAllByDeviceIdAndDate(deviceId, Date.valueOf(day));
  }
}
