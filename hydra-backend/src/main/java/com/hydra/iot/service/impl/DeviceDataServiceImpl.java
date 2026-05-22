package com.hydra.iot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hydra.iot.entity.DeviceData;
import com.hydra.iot.mapper.DeviceDataMapper;
import com.hydra.iot.service.DeviceDataService;
import org.springframework.stereotype.Service;


@Service
public class DeviceDataServiceImpl extends ServiceImpl<DeviceDataMapper, DeviceData> implements DeviceDataService {
}
