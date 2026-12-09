package org.devicems.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Entity
@Table(name= "device")
public class Device {

  @Id
  @GeneratedValue
  @UuidGenerator
  @JdbcTypeCode(SqlTypes.UUID)
  private UUID id;

  @Column(name = "name", nullable = false)
  private String name;

  @Column(name = "maxConsumption", nullable = false)
  private Double maxConsumption;


  public Device() {

  }

  public Device(String name, Double maxConsumption) {
    this.name = name;
    this.maxConsumption = maxConsumption;
  }

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public Double getMaxConsumption() {
    return maxConsumption;
  }

  public void setMaxConsumption(Double maxConsumption) {
    this.maxConsumption = maxConsumption;
  }
}
