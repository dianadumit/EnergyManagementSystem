package org.authms.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response returned after validating a JWT token")

public class ValidateResponse {
  @Schema(description = "Indicates whether the provided token is valid", example = "true")

  private boolean valid;

  public ValidateResponse(boolean valid) { this.valid = valid; }

  public boolean isValid() {
    return valid;
  }

  public void setValid(boolean valid) {
    this.valid = valid;
  }
}
