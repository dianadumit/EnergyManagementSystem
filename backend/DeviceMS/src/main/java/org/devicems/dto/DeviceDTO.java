package org.devicems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;
@Schema(description = "Simplified device information (id + name)")

public class DeviceDTO {
  @Schema(example = "550e8400-e29b-41d4-a716-446655440000")

  private UUID id;
  @Schema(example = "Smart Meter #1")

  private String name;

  public DeviceDTO() {
  }

  public DeviceDTO(UUID id, String name) {
    this.id = id;
    this.name = name;
  }

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }
}
