package org.devicems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.UUID;
@Schema(description = "Full device representation with editable details")

public class DeviceDetailsDTO {
  @Schema(description = "Device unique identifier", example = "550e8400-e29b-41d4-a716-446655440000")

  private UUID id;
  @Schema(description = "Device name", example = "Smart Meter #1")

  @NotBlank(message = "Name is required")
  private String name;
  @Schema(description = "Maximum allowed consumption (kWh)", example = "5.5")

  @NotNull @Positive(message = "Maximum Consumption Value must be > 0")
  private Double maxConsumption;

  public DeviceDetailsDTO() {
  }

  public DeviceDetailsDTO(UUID id, String name, Double maxConsumption) {
    this.id = id;
    this.name = name;
    this.maxConsumption = maxConsumption;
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

  public Double getMaxConsumption() {
    return maxConsumption;
  }

  public void setMaxConsumption(Double maxConsumption) {
    this.maxConsumption = maxConsumption;
  }
}
