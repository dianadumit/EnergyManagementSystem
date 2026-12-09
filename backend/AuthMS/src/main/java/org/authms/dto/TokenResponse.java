package org.authms.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response returned after successful login")

public class TokenResponse {
  @Schema(description = "Response returned after successful login")

  private String accessToken;
  @Schema(description = "Expiration time in seconds", example = "3600")

  private long expiresIn;
  @Schema(description = "User role", example = "CLIENT")

  private String role;
  @Schema(description = "User ID", example = "123")

  private String userId;

  public TokenResponse(String accessToken, long expiresIn, String role, String userId) {
    this.accessToken = accessToken;
    this.expiresIn = expiresIn;
    this.role = role;
    this.userId = userId;
  }

  public TokenResponse(String accessToken, long expiresIn) {
    this.accessToken = accessToken;
    this.expiresIn = expiresIn;
  }

  public String getAccessToken() {
    return accessToken;
  }

  public void setAccessToken(String accessToken) {
    this.accessToken = accessToken;
  }

  public long getExpiresIn() {
    return expiresIn;
  }

  public void setExpiresIn(long expiresIn) {
    this.expiresIn = expiresIn;
  }

  public String getRole() {
    return role;
  }

  public void setRole(String role) {
    this.role = role;
  }

  public String getUserId() {
    return userId;
  }

  public void setUserId(String userId) {
    this.userId = userId;
  }
}
