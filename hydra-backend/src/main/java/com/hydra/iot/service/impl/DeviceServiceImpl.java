package com.hydra.iot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hydra.iot.entity.Device;
import com.hydra.iot.entity.DeviceData;
import com.hydra.iot.mapper.DeviceMapper;
import com.hydra.iot.service.DeviceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements DeviceService {

    @Override
    @Transactional
    public void saveOrUpdateFromTelemetry(DeviceData data) {
        if (data == null || data.getDeviceId() == null || data.getDeviceId().isBlank()) {
            return;
        }

        LocalDateTime updatedAt = data.getTimestamp() != null ? data.getTimestamp() : LocalDateTime.now();

        Device device = getOne(new LambdaQueryWrapper<Device>()
                .eq(Device::getDeviceId, data.getDeviceId())
                .last("limit 1"));

        if (device == null) {
            device = new Device();
            device.setDeviceId(data.getDeviceId());
            device.setDeviceName(data.getDeviceId());
            device.setCreatedAt(LocalDateTime.now());
        }

        device.setLatestTemperature(data.getTemperature());
        device.setLatestHumidity(data.getHumidity());
        device.setLatestUpdatedAt(updatedAt);
        device.setStatus("online");

        saveOrUpdate(device);
    }

    @Override
    @Transactional
    public void updateDeviceStatus(String deviceId, String status) {
        if (deviceId == null || deviceId.isBlank() || status == null || status.isBlank()) {
            return;
        }

        Device device = getOne(new LambdaQueryWrapper<Device>()
                .eq(Device::getDeviceId, deviceId)
                .last("limit 1"));

        if (device == null) {
            device = new Device();
            device.setDeviceId(deviceId);
            device.setDeviceName(deviceId);
            device.setCreatedAt(LocalDateTime.now());
        }

        device.setStatus(status);
        saveOrUpdate(device);
    }
}
