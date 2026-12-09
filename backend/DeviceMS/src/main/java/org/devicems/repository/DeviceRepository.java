package org.devicems.repository;

import java.util.Optional;
import org.devicems.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DeviceRepository extends JpaRepository<Device, UUID> {

  List<Device> findByName(String name);

  @Query(value = "SELECT p " +
      "FROM Device p " +
      "WHERE p.name = :name " +
      "AND p.maxConsumption >= 30 ")
  Optional<Device> findBigDevicesByName(@Param("name") String name);

}
