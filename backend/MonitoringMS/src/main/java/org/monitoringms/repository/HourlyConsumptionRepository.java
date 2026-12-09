package org.monitoringms.repository;

import org.monitoringms.entity.HourlyConsumption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.sql.Date;
import java.util.List;

public interface HourlyConsumptionRepository extends JpaRepository<HourlyConsumption, Long> {

  List<HourlyConsumption> findAllByDeviceIdAndDate(String deviceId, Date date);
}
