package org.devicems.service;

import jakarta.transaction.Transactional;
import java.util.List;
import java.util.UUID;
import org.devicems.repository.DeviceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.devicems.dto.UserDeviceDTO;
import org.devicems.dto.builders.UserDeviceBuilder;
import org.devicems.entity.UserDevice;
import org.devicems.handler.exceptions.ResourceNotFoundException;
import org.devicems.repository.UserDeviceRepository;
import org.devicems.repository.UserRepository;

@Service
public class UserDeviceService {

  private static final Logger LOGGER = LoggerFactory.getLogger(UserDeviceService.class);
  private final UserDeviceRepository userDeviceRepository;
  private final UserRepository userRepository;
  private final DeviceRepository deviceRepository;

  @Autowired
  public UserDeviceService(UserDeviceRepository userDeviceRepository, UserRepository userRepository, DeviceRepository deviceRepository) {
    this.userDeviceRepository = userDeviceRepository;
    this.userRepository = userRepository;
    this.deviceRepository = deviceRepository;
  }

  public UUID assignDeviceToUser(UserDeviceDTO userDeviceDTO) {

    if (!userRepository.existsById(userDeviceDTO.getUserId())) {
      throw new ResourceNotFoundException("User with id: " + userDeviceDTO.getUserId());
    }
    if (!deviceRepository.existsById(userDeviceDTO.getDeviceId())) {
      throw new ResourceNotFoundException("Device with id: " + userDeviceDTO.getUserId());
    }

    if (userDeviceRepository.existsByUserIdAndDeviceId(userDeviceDTO.getUserId(),
        userDeviceDTO.getDeviceId())) {
      LOGGER.error("Device already assigned to user.");
      return userDeviceRepository.findByUserIdAndDeviceId(userDeviceDTO.getUserId(), userDeviceDTO.getDeviceId()).get().getId();
    }

    UserDevice userDevice = userDeviceRepository.save(UserDeviceBuilder.toEntity(userDeviceDTO));
    LOGGER.debug("Device with id {} was assigned to user with id {}", userDevice.getDeviceId(),
        userDevice.getUserId());
    return userDevice.getId();
  }

  public List<UserDeviceDTO> findDevicesForUser(UUID userId) {
    return userDeviceRepository.findByUserId(userId).stream().map(UserDeviceBuilder::toDTO)
        .toList();
  }

  public List<UserDeviceDTO> findUserForDevice(UUID deviceId) {
    return userDeviceRepository.findByDeviceId(deviceId).stream().map(UserDeviceBuilder::toDTO)
        .toList();
  }

  @Transactional
  public void unassignDeviceFromUser(UUID userId, UUID deviceId) {
    if (!(userDeviceRepository.existsByUserIdAndDeviceId(userId, deviceId))) {
      throw new ResourceNotFoundException(
          "UserDevice(userId=" + userId + ", deviceId=" + deviceId + ")");
    }
    userDeviceRepository.deleteByUserIdAndDeviceId(userId, deviceId);
  }

  private void ensureUserExists(UUID userId) {
    if (!userRepository.existsById(userId)) {
      throw new IllegalArgumentException("User with id " + userId + " not found");
    }
  }
}
