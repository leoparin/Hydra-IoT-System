package com.hydra.iot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("devices")
public class Device {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("device_id")
    private String deviceId;

    @TableField("device_name")
    private String deviceName;

    @TableField("status")
    private String status;

    @TableField("latest_temperature")
    private Double latestTemperature;

    @TableField("latest_humidity")
    private Double latestHumidity;

    @TableField("latest_updated_at")
    private LocalDateTime latestUpdatedAt;

    @TableField("created_at")
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getLatestTemperature() {
        return latestTemperature;
    }

    public void setLatestTemperature(Double latestTemperature) {
        this.latestTemperature = latestTemperature;
    }

    public Double getLatestHumidity() {
        return latestHumidity;
    }

    public void setLatestHumidity(Double latestHumidity) {
        this.latestHumidity = latestHumidity;
    }

    public LocalDateTime getLatestUpdatedAt() {
        return latestUpdatedAt;
    }

    public void setLatestUpdatedAt(LocalDateTime latestUpdatedAt) {
        this.latestUpdatedAt = latestUpdatedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
