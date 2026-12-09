package org.userms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request body for creating a user")

public class UserCreateDTO {
  @Schema(example = "john.doe")

  @NotBlank
  private String username;
  @Schema(example = "john@mail.com")

  @Email
  private String email;
  @Schema(example = "ADMIN")

  private String role = "CLIENT";

  public UserCreateDTO() {
  }

  public UserCreateDTO(String username, String email, String role) {
    this.username = username;
    this.email = email;
    this.role = role;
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