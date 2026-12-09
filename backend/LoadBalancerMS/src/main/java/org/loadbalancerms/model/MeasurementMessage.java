package org.loadbalancerms.model;

public class MeasurementMessage {

  private String timestamp;
  private String deviceId;
  private String userId;

  private double measurementValue;

  public MeasurementMessage() {
  }

  public MeasurementMessage(double measurementValue) {
    this.measurementValue = measurementValue;
  }

  public String getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(String timestamp) {
    this.timestamp = timestamp;
  }

  public String getDeviceId() {
    return deviceId;
  }

  public void setDeviceId(String device_id) {
    this.deviceId = device_id;
  }

  public double getMeasurementValue() {
    return measurementValue;
  }

  public String getUserId() {
    return userId;
  }

  public void setUserId(String userId) {
    this.userId = userId;
  }

  public void setMeasurementValue(double measurement_value) {
    this.measurementValue = measurement_value;
  }
}
