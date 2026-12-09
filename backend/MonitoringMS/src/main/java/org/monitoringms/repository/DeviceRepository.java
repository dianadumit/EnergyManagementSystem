package org.monitoringms.repository;
import org.monitoringms.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DeviceRepository extends JpaRepository<Device, String> {

}
