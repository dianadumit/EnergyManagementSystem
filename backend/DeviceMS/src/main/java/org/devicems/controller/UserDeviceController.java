package org.devicems.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.devicems.dto.UserDeviceDTO;
import org.devicems.service.UserDeviceService;

@RestController
@RequestMapping("/user-devices")
@Validated
@Tag(name = "User-Device Mapping", description = "Assign or remove device-user links")

public class UserDeviceController {
  private final UserDeviceService userDeviceService;

  public UserDeviceController(UserDeviceService userDeviceService){
    this.userDeviceService = userDeviceService;
  }
  @Operation(summary = "Get users for a device",
      description = "Returns all users assigned to a given device ID.")
  @GetMapping("/device/{deviceId}")
  public ResponseEntity<List<UserDeviceDTO>> getUsersForDevice(@PathVariable UUID deviceId){
    return ResponseEntity.ok(userDeviceService.findUserForDevice(deviceId));
  }
  @Operation(summary = "Get devices for a user",
      description = "Returns all devices assigned to a given user ID.")
  @GetMapping("/user/{userId}")
  public ResponseEntity<List<UserDeviceDTO>> getDevicesForUser(@PathVariable UUID userId){
    return ResponseEntity.ok(userDeviceService.findDevicesForUser(userId));
  }
  @Operation(summary = "Assign device to user",
      description = "Creates a user-device mapping. Requires Authorization header.")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Assignment created successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid request data")
  })
  @PostMapping
  public ResponseEntity<Void> assign(
      @Valid @RequestBody UserDeviceDTO userDeviceDTO,
      @RequestHeader("Authorization") String token
  ) {
    UUID id = userDeviceService.assignDeviceToUser(userDeviceDTO);
    return ResponseEntity.created(URI.create("/user-devices/" + id)).build();
  }
  @Operation(summary = "Unassign device from user",
      description = "Removes a device-user link.")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Device unassigned successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid request"),
  })
  @DeleteMapping
  public ResponseEntity<Void> unassign(@Valid @RequestBody UserDeviceDTO userDeviceDTO){
    userDeviceService.unassignDeviceFromUser(userDeviceDTO.getUserId(), userDeviceDTO.getDeviceId());
    return ResponseEntity.noContent().build();
  }
}
