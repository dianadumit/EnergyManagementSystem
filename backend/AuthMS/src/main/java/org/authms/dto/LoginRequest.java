package org.authms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
@Schema(description = "Login request payload")

public class LoginRequest {
  @Schema(description = "User's username", example = "john.doe")
  @NotBlank
  private String username;
  @Schema(description = "User's password", example = "myStrongPassword123")
  @NotBlank
  private String password;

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
}
