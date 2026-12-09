package org.monitoringms.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MeasurementMessage {

  private String timestamp;
  @JsonProperty("deviceId")

  private String deviceId;
  @JsonProperty("userId")

  private String userId;
  @JsonProperty("measurementValue")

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
