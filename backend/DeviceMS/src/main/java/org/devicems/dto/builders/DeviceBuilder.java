package org.devicems.dto.builders;

import org.devicems.dto.DeviceDTO;
import org.devicems.dto.DeviceDetailsDTO;
import org.devicems.entity.Device;

public class DeviceBuilder {

  private DeviceBuilder() {
  }

  public static DeviceDTO toDeviceDTO(Device device) {
    return new DeviceDTO(device.getId(), device.getName());
  }

  public static DeviceDetailsDTO toDeviceDetailsDTO(Device device) {
    return new DeviceDetailsDTO(device.getId(), device.getName(), device.getMaxConsumption());
  }

  public static Device toEntity(DeviceDetailsDTO deviceDetailsDTO) {
    return new Device(deviceDetailsDTO.getName(),
        deviceDetailsDTO.getMaxConsumption());
  }
}
