package org.authms.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import org.authms.dto.LoginRequest;
import org.authms.dto.RegisterRequest;
import org.authms.dto.TokenResponse;
import org.authms.service.AuthService;
import org.authms.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Validated
@Tag(name = "Authentication", description = "Endpoints for login, register and token validation")

public class AuthController {

  private final AuthService authService;
  @Autowired
  private JwtService jwtService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }
  @Operation(summary = "Register a new user",
      description = "Creates a new user account. Requires a valid admin token in Authorization header.")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "User successfully created"),
      @ApiResponse(responseCode = "400", description = "Validation error"),
      @ApiResponse(responseCode = "401", description = "Unauthorized"),
  })
  @PostMapping("/register")
  public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest req,  @RequestHeader("Authorization") String token) {
    var userId = authService.register(req, token);
    return ResponseEntity.created(URI.create("/users/" + userId)).build();
  }
  @Operation(summary = "Login",
      description = "Authenticates a user and returns an access token.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Successful login",
          content = @Content(mediaType = "application/json",
              schema = @Schema(implementation = TokenResponse.class))),
      @ApiResponse(responseCode = "401", description = "Invalid credentials")
  })
  @PostMapping("/login")
  public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest req) {
    return ResponseEntity.ok(authService.login(req.getUsername(), req.getPassword()));
  }
  @Operation(summary = "Validate JWT token",
      description = "Checks whether a token is valid and returns the associated user info.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Token valid"),
      @ApiResponse(responseCode = "400", description = "Invalid Authorization header"),
      @ApiResponse(responseCode = "401", description = "Token invalid or expired")
  })
  @GetMapping("/validate")
  public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String tokenHeader) {
    try {
      if (!tokenHeader.startsWith("Bearer ")) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body("Invalid Authorization header format");
      }

      String token = tokenHeader.substring(7);

      if (jwtService.validateToken(token)) {
        String username = jwtService.extractUsername(token);
        String role = jwtService.extractRole(token);

        Map<String, Object> response = new HashMap<>();
        response.put("valid", true);
        response.put("username", username);
        response.put("role", role);

        return ResponseEntity.ok(response);
      } else {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body("Token invalid or expired");
      }
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body("Token validation failed: " + e.getMessage());
    }
  }
}
