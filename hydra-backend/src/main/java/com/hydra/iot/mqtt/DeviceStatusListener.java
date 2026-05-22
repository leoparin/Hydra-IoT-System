package com.hydra.iot.mqtt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hydra.iot.service.DeviceService;
import com.hydra.iot.service.RedisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Async;

@Component
public class DeviceStatusListener {
    private static final Logger log = LoggerFactory.getLogger(DeviceStatusListener.class);
    private final RedisService redisService;
    private final DeviceService deviceService;
    private final ObjectMapper objectMapper;

    public DeviceStatusListener(
            RedisService redisService,
            DeviceService deviceService,
            ObjectMapper objectMapper
    ) {
        this.redisService = redisService;
        this.deviceService = deviceService;
        this.objectMapper = objectMapper;
    }

    @Async
    @ServiceActivator(inputChannel = "mqttStatusChannel")
    public void handle(Message<String> message) {
        String payload = message.getPayload();
        try {
            JsonNode node = objectMapper.readTree(payload);
            String deviceId = node.path("deviceId").asText(null);
            String status = node.path("status").asText(null);
            if (deviceId != null && status != null) {
                redisService.saveDeviceStatus(deviceId, status);
                deviceService.updateDeviceStatus(deviceId, status);
                log.info("[状态变更] 设备 {} 当前状态为: {}", deviceId, status);
            }
        } catch (Exception ignored) {
        }
    }
}
