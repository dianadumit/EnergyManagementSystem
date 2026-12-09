package org.devicems.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.devicems.dto.DeviceDTO;
import org.devicems.dto.DeviceDetailsDTO;
import org.devicems.service.DeviceService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import io.swagger.v3.oas.annotations.tags.Tag;


@RestController
@RequestMapping("/devices")
@Validated
@Tag(name = "Devices", description = "CRUD operations for device management")
public class DeviceController {

  private final DeviceService deviceService;

  public DeviceController(DeviceService deviceService) {
    this.deviceService = deviceService;
  }
  @Operation(summary = "Get all devices",
      description = "Returns a list with all registered devices.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "List of devices returned successfully",
          content = @Content(mediaType = "application/json",
              schema = @Schema(implementation = DeviceDetailsDTO.class)))
  })
  @GetMapping
  public ResponseEntity<List<DeviceDetailsDTO>> getDevices() {
    return ResponseEntity.ok(deviceService.findDevices());
  }
  @Operation(summary = "Create a new device",
      description = "Adds a new device to the system.")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Device successfully created"),
      @ApiResponse(responseCode = "400", description = "Invalid input data")
  })
  @PostMapping
  public ResponseEntity<Void> create(@Valid @RequestBody DeviceDetailsDTO device) {
    UUID id = deviceService.insert(device);
    URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id)
        .toUri();
    return ResponseEntity.created(location).build();
  }
  @Operation(summary = "Get device by ID",
      description = "Returns device information for the given ID.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Device found",
          content = @Content(mediaType = "application/json",
              schema = @Schema(implementation = DeviceDetailsDTO.class))),
      @ApiResponse(responseCode = "404", description = "Device not found")
  })
  @GetMapping("/{id}")
  public ResponseEntity<DeviceDetailsDTO> getDevice(@PathVariable UUID id) {
    return ResponseEntity.ok(deviceService.findDeviceById(id));
  }
  @Operation(summary = "Update a device",
      description = "Updates device fields based on the provided ID.")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Device updated successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid device data"),
      @ApiResponse(responseCode = "404", description = "Device not found")
  })
  @PutMapping("/{id}")
  public ResponseEntity<Void> update(@PathVariable UUID id,
      @Valid @RequestBody DeviceDetailsDTO dto) {
    deviceService.update(id, dto);
    return ResponseEntity.noContent().build();
  }
  @Operation(summary = "Delete a device",
      description = "Removes a device based on its ID.")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Device deleted successfully"),
      @ApiResponse(responseCode = "404", description = "Device not found")
  })
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable UUID id) {
    deviceService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
