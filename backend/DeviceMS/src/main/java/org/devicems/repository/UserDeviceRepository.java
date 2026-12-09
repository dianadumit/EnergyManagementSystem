package org.devicems.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.devicems.entity.UserDevice;

public interface UserDeviceRepository extends JpaRepository<UserDevice, UUID> {
  List<UserDevice> findByUserId(UUID id);
  List<UserDevice> findByDeviceId(UUID deviceId);
  Optional<UserDevice> findByUserIdAndDeviceId(UUID userId, UUID deviceId);
  boolean existsByUserIdAndDeviceId(UUID userId,UUID deviceID);
  long deleteByUserIdAndDeviceId(UUID userId, UUID deviceId);
}
