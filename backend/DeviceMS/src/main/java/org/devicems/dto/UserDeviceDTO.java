package org.devicems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
@Schema(description = "Device-user relationship")

public class UserDeviceDTO {
  @Schema(description = "Mapping entry ID", example = "550e8400-e29b-41d4-a716-446655440000")

  private UUID id;
  @Schema(description = "ID of the user", example = "f1b23456-1234-4abc-91ef-2cdef0123456")

  @NotNull
  private UUID userId;
  @Schema(description = "ID of the device", example = "aabbccdd-cc99-4ffe-8888-123456789abc")

  @NotNull
  private UUID deviceId;

  public UserDeviceDTO() {

  }

  public UserDeviceDTO(UUID id, UUID userId, UUID deviceId) {
    this.id = id;
    this.userId = userId;
    this.deviceId = deviceId;
  }

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public UUID getUserId() {
    return userId;
  }

  public void setUserId(UUID userId) {
    this.userId = userId;
  }

  public UUID getDeviceId() {
    return deviceId;
  }

  public void setDeviceId(UUID deviceId) {
    this.deviceId = deviceId;
  }
}
