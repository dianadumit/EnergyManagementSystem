package org.devicems.dto.builders;

import org.devicems.dto.UserDeviceDTO;
import org.devicems.entity.UserDevice;

public class UserDeviceBuilder {

  private UserDeviceBuilder() {
  }

  public static UserDevice toEntity(UserDeviceDTO userDeviceDTO) {
    return new UserDevice(userDeviceDTO.getUserId(), userDeviceDTO.getDeviceId());
  }

  public static UserDeviceDTO toDTO(UserDevice userDevice) {
    return new UserDeviceDTO(userDevice.getId(), userDevice.getUserId(), userDevice.getDeviceId());
  }
}
