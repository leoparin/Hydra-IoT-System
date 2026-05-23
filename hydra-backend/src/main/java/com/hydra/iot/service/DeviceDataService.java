package com.hydra.iot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hydra.iot.entity.DeviceData;

import java.util.List;

public interface DeviceDataService extends IService<DeviceData> {

    List<DeviceData> getHistory(String deviceId, int limit);
}
