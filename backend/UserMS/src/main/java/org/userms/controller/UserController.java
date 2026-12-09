package org.userms.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.userms.dto.*;
import org.userms.dto.UserCreateDTO;
import org.userms.dto.UserDTO;
import org.userms.dto.UserUpdateDTO;
import org.userms.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@Validated
@Tag(name = "Users", description = "CRUD operations for user management")

public class UserController {

  private final UserService userService;

  public UserController(UserService service) {
    this.userService = service;
  }
  @Operation(summary = "Get all users", description = "Returns a list of all registered users.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Users returned",
          content = @Content(schema = @Schema(implementation = UserDTO.class)))
  })
  @GetMapping
  public ResponseEntity<List<UserDTO>> getUsers() {
    return ResponseEntity.ok(userService.findUsers());
  }
  @Operation(summary = "Get user by ID", description = "Returns user information by unique ID.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "User found"),
      @ApiResponse(responseCode = "404", description = "User not found")
  })
  @GetMapping("/{id}")
  public ResponseEntity<UserDTO> getUser(@PathVariable UUID id) {
    return ResponseEntity.ok(userService.findByUserId(id));
  }
  @Operation(summary = "Create a new user", description = "Adds a new user to the system.")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "User created successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid user data")
  })
  @PostMapping
  public ResponseEntity<Void> create(@Valid @RequestBody UserCreateDTO user) {
    UUID id = userService.insert(user);
    return ResponseEntity.created(URI.create("/users/" + id)).build();
  }
  @Operation(summary = "Update a user", description = "Updates user fields based on provided ID.")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "User updated successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid user data"),
      @ApiResponse(responseCode = "404", description = "User not found")
  })
  @PutMapping("/{id}")
  public ResponseEntity<Void> update(@PathVariable UUID id,
      @Valid @RequestBody UserUpdateDTO user) {
    this.userService.update(id, user);
    return ResponseEntity.noContent().build();
  }

  @Operation(summary = "Delete a user", description = "Removes a user by ID.")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "User deleted"),
      @ApiResponse(responseCode = "404", description = "User not found")
  })
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable UUID id) {
    userService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
