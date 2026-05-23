package com.hydra.iot.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hydra.iot.entity.DeviceData;
import com.hydra.iot.service.DeviceDataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/device-data")
public class DeviceDataController {
    private final DeviceDataService deviceDataService;

    public DeviceDataController(DeviceDataService deviceDataService) {
        this.deviceDataService = deviceDataService;
    }

    @PostMapping
    public ResponseEntity<DeviceData> create(@RequestBody DeviceData data) {
        deviceDataService.save(data);
        return ResponseEntity.ok(data);
    }

    @GetMapping("/history/{deviceId}")
    public ResponseEntity<List<DeviceData>> history(
            @PathVariable String deviceId,
            @RequestParam(name = "limit", defaultValue = "50") int limit
    ) {
        List<DeviceData> data = deviceDataService.getHistory(deviceId, limit);
        return ResponseEntity.ok(data);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeviceData> getById(@PathVariable Long id) {
        DeviceData data = deviceDataService.getById(id);
        if (data == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(data);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeviceData> update(@PathVariable Long id, @RequestBody DeviceData payload) {
        payload.setId(id);
        boolean ok = deviceDataService.updateById(payload);
        if (!ok) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(deviceDataService.getById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean ok = deviceDataService.removeById(id);
        if (!ok) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<Page<DeviceData>> list(
            @RequestParam(name = "deviceId", required = false) String deviceId,
            @RequestParam(name = "page", defaultValue = "1") long page,
            @RequestParam(name = "size", defaultValue = "10") long size
    ) {
        Page<DeviceData> p = new Page<>(page, size);
        QueryWrapper<DeviceData> qw = new QueryWrapper<>();
        Optional.ofNullable(deviceId).ifPresent(v -> qw.eq("device_id", v));
        Page<DeviceData> result = deviceDataService.page(p, qw);
        return ResponseEntity.ok(result);
    }
}
