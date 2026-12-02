package com.lab.javaee.controller;

import com.lab.common.api.Result;
import com.lab.common.api.PageQuery;
import com.lab.common.api.PageResult;
import com.lab.common.dto.DeviceSaveDTO;
import com.lab.common.entity.Category;
import com.lab.common.entity.Device;
import com.lab.javaee.service.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 设备与分类接口。
 * 遵循 RESTful 风格：资源用名词复数，动作用 HTTP 方法表达。
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.ok("pong");
    }

    @GetMapping("/devices")
    public Result<PageResult<Device>> page(PageQuery query) {
        return Result.ok(deviceService.page(query));
    }

    @GetMapping("/devices/all")
    public Result<List<Device>> all() {
        return Result.ok(deviceService.listAll());
    }

    @GetMapping("/devices/{id}")
    public Result<Device> detail(@PathVariable Long id) {
        return Result.ok(deviceService.detail(id));
    }

    @PostMapping("/devices")
    public Result<Void> create(@RequestBody DeviceSaveDTO dto) {
        deviceService.save(dto);
        return Result.ok("新增成功", null);
    }

    @PutMapping("/devices/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody DeviceSaveDTO dto) {
        dto.setId(id);
        deviceService.update(dto);
        return Result.ok("修改成功", null);
    }

    @DeleteMapping("/devices/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        deviceService.remove(id);
        return Result.ok("删除成功", null);
    }

    @GetMapping("/categories")
    public Result<List<Category>> categories() {
        return Result.ok(deviceService.categories());
    }
}
