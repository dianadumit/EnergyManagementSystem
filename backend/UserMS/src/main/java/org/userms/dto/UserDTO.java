package org.userms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;
@Schema(description = "User details returned by the service")

public class UserDTO {
  @Schema(example = "550e8400-e29b-41d4-a716-446655440000")

  private UUID id;
  @Schema(example = "john.doe")

  private String username;
  @Schema(example = "john@mail.com")

  private String email;
  @Schema(example = "ADMIN")

  private String role;

  public UserDTO() {
  }

  public UserDTO(UUID id, String username, String email, String role) {
    this.id = id;
    this.username = username;
    this.email = email;
    this.role = role;
  }

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getRole() {
    return role;
  }

  public void setRole(String role) {
    this.role = role;
  }
}
