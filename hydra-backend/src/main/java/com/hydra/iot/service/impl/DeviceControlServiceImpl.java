package com.hydra.iot.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hydra.iot.service.DeviceControlService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Map;

@Service
public class DeviceControlServiceImpl implements DeviceControlService {
    private final MessageChannel mqttOutboundChannel;
    private final ObjectMapper objectMapper;

    public DeviceControlServiceImpl(
            @Qualifier("mqttOutboundChannel") MessageChannel mqttOutboundChannel,
            ObjectMapper objectMapper
    ) {
        this.mqttOutboundChannel = mqttOutboundChannel;
        this.objectMapper = objectMapper;
    }

    @Override
    public void sendPowerCommand(String deviceId, String action) {
        String normalizedState = normalizeAction(action);
        String topic = "cmnd/" + deviceId + "/power";
        String payload = toPayload(normalizedState);

        Message<String> message = MessageBuilder.withPayload(payload)
                .setHeader(MqttHeaders.TOPIC, topic)
                .setHeader(MqttHeaders.QOS, 1)
                .build();

        boolean sent = mqttOutboundChannel.send(message);
        if (!sent) {
            throw new IllegalStateException("MQTT 指令发送失败");
        }
    }

    private String normalizeAction(String action) {
        if (action == null || action.isBlank()) {
            throw new IllegalArgumentException("action 不能为空");
        }

        String normalized = action.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "on" -> "ON";
            case "off" -> "OFF";
            default -> throw new IllegalArgumentException("action 仅支持 on 或 off");
        };
    }

    private String toPayload(String state) {
        try {
            return objectMapper.writeValueAsString(Map.of("state", state));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("MQTT 消息序列化失败", e);
        }
    }
}
