package com.hydra.iot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hydra.iot.entity.DeviceData;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DeviceDataMapper extends BaseMapper<DeviceData> {
}
