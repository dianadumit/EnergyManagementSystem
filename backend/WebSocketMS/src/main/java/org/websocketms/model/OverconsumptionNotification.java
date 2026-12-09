package org.websocketms.model;

import java.time.LocalDateTime;

public class OverconsumptionNotification {

  private String deviceId;
  private double value;
  private double limit;
  private LocalDateTime timestamp;
  private String userId;

  public OverconsumptionNotification() {}

  public OverconsumptionNotification(String deviceId, double value, double limit, LocalDateTime timestamp, String userId) {
    this.deviceId = deviceId;
    this.value = value;
    this.limit = limit;
    this.timestamp = timestamp;
    this.userId = userId;
  }

  public String getDeviceId() {
    return deviceId;
  }

  public void setDeviceId(String deviceId) {
    this.deviceId = deviceId;
  }

  public double getValue() {
    return value;
  }

  public void setValue(double value) {
    this.value = value;
  }

  public double getLimit() {
    return limit;
  }

  public void setLimit(double limit) {
    this.limit = limit;
  }

  public LocalDateTime getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(LocalDateTime timestamp) {
    this.timestamp = timestamp;
  }

  public String getUserId() {
    return userId;
  }

  public void setUserId(String userId) {
    this.userId = userId;
  }
}
