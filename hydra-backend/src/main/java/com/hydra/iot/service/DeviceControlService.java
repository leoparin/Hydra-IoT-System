package com.hydra.iot.service;

public interface DeviceControlService {
    void sendPowerCommand(String deviceId, String action);
}
