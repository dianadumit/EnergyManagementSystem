package org.authms.service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.authms.dto.RegisterRequest;
import org.authms.dto.TokenResponse;
import org.authms.entity.Credential;
import org.authms.rabbit.UserSyncPublisher;
import org.authms.repository.CredentialRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

  private final CredentialRepository credentialRepository;
  private final BCryptPasswordEncoder encoder;
  private final JwtService jwt;
  //private final UserClient userClient;
  private final UserSyncPublisher userSyncPublisher;

  public AuthService(CredentialRepository credentialRepository,
      BCryptPasswordEncoder encoder,
      JwtService jwt,
      //UserClient userClient,
      UserSyncPublisher userSyncPublisher) {
    this.credentialRepository = credentialRepository;
    this.encoder = encoder;
    this.jwt = jwt;
    //this.userClient = userClient;
    this.userSyncPublisher = userSyncPublisher;
  }

  @Transactional
  public UUID register(RegisterRequest request, String token) {
    String role = (request.getRole() == null || request.getRole().isBlank()) ? "CLIENT" : request.getRole();

    if (credentialRepository.existsByUsername(request.getUsername())) {
      throw new IllegalArgumentException("Username already taken");
    }

    //UUID userId = userClient.createUser(request.getUsername(), request.getEmail(), role, token);
    UUID userId = UUID.randomUUID();
    String hash = encoder.encode(request.getPassword());
    Credential credential = new Credential(request.getUsername(), hash, role, userId);
    credentialRepository.save(credential);
    userSyncPublisher.publishUserCreated(
        userId,
        request.getUsername(),
        request.getEmail(),
        role
    );
    return userId;
  }

  public TokenResponse login(String username, String password) {
    var credential = credentialRepository.findByUsername(username)
        .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

    if (!encoder.matches(password, credential.getPasswordHash())) {
      throw new IllegalArgumentException("Invalid credentials");
    }

    Map<String, Object> claims = new HashMap<>();
    claims.put("uid", credential.getUserId().toString());
    claims.put("role", credential.getRole());

    String token = jwt.generate(credential.getUsername(), claims);
    return new TokenResponse(
        token,
        jwt.getExpiresSeconds(),
        credential.getRole(),
        credential.getUserId().toString()
    );

  }
}
