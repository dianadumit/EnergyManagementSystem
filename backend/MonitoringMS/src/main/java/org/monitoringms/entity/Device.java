package org.monitoringms.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "device_clone")
public class Device {

  @Id
  private String id;

  private String name;

  private Double maxConsumption;

  public Device() {}

  public Device(String id, String name, Double maxConsumption) {
    this.id = id;
    this.name = name;
    this.maxConsumption = maxConsumption;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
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
