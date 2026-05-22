package com.hydra.iot.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisService {
    private final StringRedisTemplate stringRedisTemplate;

    public RedisService(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public void saveDeviceStatus(String deviceId, String status) {
        String key = "device:status:" + deviceId;
        stringRedisTemplate.opsForValue().set(key, status);
    }

    public String getDeviceStatus(String deviceId) {
        String key = "device:status:" + deviceId;
        return stringRedisTemplate.opsForValue().get(key);
    }
}
