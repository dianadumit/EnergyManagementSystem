package org.authms.service;

import java.net.URI;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.client.ClientHttpRequestFactories;
import org.springframework.boot.web.client.ClientHttpRequestFactorySettings;
import org.springframework.core.env.Environment;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
public class UserClient {

  private final RestClient rest;

  @Autowired
  public UserClient(Environment env) {
    String base = env.getProperty("userms.base-url");
    int timeout = Integer.parseInt(env.getProperty("userms.timeout-ms", "2000"));

    var settings = ClientHttpRequestFactorySettings.DEFAULTS
        .withConnectTimeout(Duration.ofMillis(timeout))
        .withReadTimeout(Duration.ofMillis(timeout));

    this.rest = RestClient.builder()
        .baseUrl(base)
        .requestFactory(ClientHttpRequestFactories.get(settings))
        .build();
  }


  public UUID createUser(String username, String email, String role, String token) {
    Map<String, Object> body = new HashMap<>();
    body.put("username", username);
    body.put("email", email);
    body.put("role", role);
    String cleanToken = token.startsWith("Bearer ")
        ? token
        : "Bearer " + token;

    try {
      var resp = rest.post()
          .uri("")
          .contentType(MediaType.APPLICATION_JSON)
          .header("Authorization", cleanToken)
          .body(body)
          .retrieve()
          .toBodilessEntity();

      URI location = resp.getHeaders().getLocation();
      if (location == null) {
        throw new RuntimeException("UserMS didn't return Location header");
      }
      String path = location.getPath();
      String idStr = path.substring(path.lastIndexOf('/') + 1);
      return UUID.fromString(idStr);
    } catch (RestClientResponseException ex) {
      throw new RuntimeException("UserMS create failed: " + ex.getStatusText());
    }
  }
}
