package org.authms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
@Schema(description = "Request body used for creating a new user account")

public class RegisterRequest {
  @Schema(example = "jane.doe")

  @NotBlank
  private String username;
  @Schema(example = "securePassword123")

  @NotBlank
  private String password;
  @Schema(example = "jane.doe@example.com")

  @Email
  private String email;
  @Schema(description = "User role", example = "ADMIN")

  private String role;

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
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
