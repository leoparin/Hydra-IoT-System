package com.hydra.iot.mqtt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hydra.iot.entity.DeviceData;
import com.hydra.iot.service.DeviceService;
import com.hydra.iot.service.DeviceDataService;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Async;

@Component
public class MqttMessageHandler {
    private final DeviceDataService deviceDataService;
    private final DeviceService deviceService;
    private final ObjectMapper objectMapper;

    public MqttMessageHandler(
            DeviceDataService deviceDataService,
            DeviceService deviceService,
            ObjectMapper objectMapper
    ) {
        this.deviceDataService = deviceDataService;
        this.deviceService = deviceService;
        this.objectMapper = objectMapper;
    }

    @Async
    @ServiceActivator(inputChannel = "mqttInputChannel")
    public void handle(Message<String> message) {
        String payload = message.getPayload();
        try {
            DeviceData data = objectMapper.readValue(payload, DeviceData.class);
            deviceDataService.save(data);
            deviceService.saveOrUpdateFromTelemetry(data);
        } catch (Exception ignored) {
        }
    }
}
