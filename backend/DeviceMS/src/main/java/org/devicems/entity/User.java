package org.devicems.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Entity
@Table(name = "user_clone")
public class User {

  @Id
  private UUID id;

  @Column(nullable = false, unique = true)
  private String username;

  public User() {}

  public User(UUID id, String username) {
    this.id = id;
    this.username = username;
  }

  public UUID getId() { return id; }
  public String getUsername() { return username; }

  public void setId(UUID id) { this.id = id; }
  public void setUsername(String username) { this.username = username; }
}
