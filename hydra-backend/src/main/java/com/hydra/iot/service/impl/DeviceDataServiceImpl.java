package com.hydra.iot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hydra.iot.entity.DeviceData;
import com.hydra.iot.mapper.DeviceDataMapper;
import com.hydra.iot.service.DeviceDataService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class DeviceDataServiceImpl extends ServiceImpl<DeviceDataMapper, DeviceData> implements DeviceDataService {

    @Override
    public List<DeviceData> getHistory(String deviceId, int limit) {
        LambdaQueryWrapper<DeviceData> wrapper = new LambdaQueryWrapper<DeviceData>()
                .eq(DeviceData::getDeviceId, deviceId)
                .orderByDesc(DeviceData::getTimestamp)
                .last("LIMIT " + Math.max(1, limit));

        List<DeviceData> list = list(wrapper);
        Collections.reverse(list);
        return list;
    }
}
