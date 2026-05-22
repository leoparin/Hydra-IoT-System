package com.hydra.iot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hydra.iot.entity.Device;
import com.hydra.iot.entity.DeviceData;

public interface DeviceService extends IService<Device> {
    void saveOrUpdateFromTelemetry(DeviceData data);

    void updateDeviceStatus(String deviceId, String status);
}
