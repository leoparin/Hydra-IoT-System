package com.hydra.iot.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hydra.iot.dto.DeviceControlRequest;
import com.hydra.iot.entity.Device;
import com.hydra.iot.service.DeviceControlService;
import com.hydra.iot.service.DeviceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {
    private final DeviceControlService deviceControlService;
    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService, DeviceControlService deviceControlService) {
        this.deviceService = deviceService;
        this.deviceControlService = deviceControlService;
    }

    @GetMapping
    public ResponseEntity<Page<Device>> list(
            @RequestParam(name = "deviceId", required = false) String deviceId,
            @RequestParam(name = "page", defaultValue = "1") long page,
            @RequestParam(name = "size", defaultValue = "10") long size
    ) {
        Page<Device> p = new Page<>(page, size);
        LambdaQueryWrapper<Device> qw = new LambdaQueryWrapper<Device>()
                .orderByDesc(Device::getLatestUpdatedAt)
                .orderByDesc(Device::getId);

        if (deviceId != null && !deviceId.isBlank()) {
            qw.like(Device::getDeviceId, deviceId);
        }

        return ResponseEntity.ok(deviceService.page(p, qw));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean ok = deviceService.removeById(id);
        if (!ok) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/control")
    public ResponseEntity<?> control(@RequestBody DeviceControlRequest request) {
        if (request.getDeviceId() == null || request.getDeviceId().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "deviceId 不能为空"));
        }

        try {
            deviceControlService.sendPowerCommand(request.getDeviceId().trim(), request.getAction());
            return ResponseEntity.ok(Map.of(
                    "message", "控制指令已发送",
                    "deviceId", request.getDeviceId().trim(),
                    "action", request.getAction()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.internalServerError().body(Map.of("message", e.getMessage()));
        }
    }
}
