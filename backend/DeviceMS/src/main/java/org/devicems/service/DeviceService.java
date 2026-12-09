package org.devicems.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.devicems.dto.DeviceDetailsDTO;
import org.devicems.dto.builders.DeviceBuilder;
import org.devicems.entity.Device;
import org.devicems.handler.exceptions.ResourceNotFoundException;
import org.devicems.rabbit.DeviceSyncPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.devicems.repository.DeviceRepository;

@Service
public class DeviceService {

  private static final Logger LOGGER = LoggerFactory.getLogger(DeviceService.class);
  private final DeviceRepository deviceRepository;
  private final DeviceSyncPublisher deviceSyncPublisher;

  @Autowired
  public DeviceService(DeviceRepository deviceRepository, DeviceSyncPublisher deviceSyncPublisher) {
    this.deviceRepository = deviceRepository;
    this.deviceSyncPublisher = deviceSyncPublisher;
  }

  public List<DeviceDetailsDTO> findDevices() {
    List<Device> deviceList = deviceRepository.findAll();
    return deviceList.stream().map(DeviceBuilder::toDeviceDetailsDTO).collect(Collectors.toList());
  }

  public DeviceDetailsDTO findDeviceById(UUID id) {
    Optional<Device> prosumerOptional = deviceRepository.findById(id);
    if (!prosumerOptional.isPresent()) {
      LOGGER.error("Device with id {} was not found in the database", id);
      throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id);
    }
    return DeviceBuilder.toDeviceDetailsDTO(prosumerOptional.get());
  }

  public UUID insert(DeviceDetailsDTO deviceDetailsDTO) {
    Device device = DeviceBuilder.toEntity(deviceDetailsDTO);
    device = deviceRepository.save(device);
    LOGGER.debug("Device with id {} was inserted in the database", device.getId());
    deviceSyncPublisher.sendDeviceCreated(device.getId(), device.getName(), device.getMaxConsumption());
    return device.getId();
  }
  public void update(UUID id, DeviceDetailsDTO deviceDetailsDTO) {
    Device device = deviceRepository.findById(id)
        .orElseThrow(
            () -> new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id));
    device.setName(deviceDetailsDTO.getName());
    device.setMaxConsumption(deviceDetailsDTO.getMaxConsumption());
    deviceRepository.save(device);
    deviceSyncPublisher.sendDeviceUpdated(device.getId(), device.getName(), device.getMaxConsumption());
  }

  public void delete(UUID id) {
    if (!deviceRepository.existsById(id)) {
      throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id);
    }
    deviceRepository.deleteById(id);
    deviceSyncPublisher.sendDeviceDeleted(id);
  }
}

