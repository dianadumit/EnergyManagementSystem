package org.monitoringms.model;

public class OverconsumptionNotification {
  private String userId;
  private String deviceId;
  private double value;
  private double limit;
  private String timestamp;

  public OverconsumptionNotification(String deviceId, String userId, double value, double limit, String timestamp) {
    this.userId = userId;
    this.deviceId = deviceId;
    this.value = value;
    this.limit = limit;
    this.timestamp = timestamp;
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

  public String getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(String timestamp) {
    this.timestamp = timestamp;
  }

  public String getUserId() {
    return userId;
  }

  public void setUserId(String userId) {
    this.userId = userId;
  }
}
