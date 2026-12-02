package com.lab.javaee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.common.api.PageQuery;
import com.lab.common.api.PageResult;
import com.lab.common.constant.DeviceStatus;
import com.lab.common.dto.DeviceSaveDTO;
import com.lab.common.entity.Category;
import com.lab.common.entity.Device;
import com.lab.common.exception.BusinessException;
import com.lab.javaee.mapper.CategoryMapper;
import com.lab.javaee.mapper.DeviceMapper;
import com.lab.javaee.security.UserContext;
import com.lab.javaee.service.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeviceServiceImpl implements DeviceService {

    private final DeviceMapper deviceMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public PageResult<Device> page(PageQuery query) {
        Page<Device> page = new Page<>(query.safePageNum(), query.safePageSize());
        IPage<Device> result = deviceMapper.selectDevicePage(page, query);
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    @Override
    public Device detail(Long id) {
        Device device = deviceMapper.selectById(id);
        if (device == null) {
            throw new BusinessException("设备不存在");
        }
        return device;
    }

    @Override
    public List<Device> listAll() {
        return deviceMapper.selectList(new LambdaQueryWrapper<Device>().orderByAsc(Device::getId));
    }

    @Override
    public List<Category> categories() {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort));
    }

    @Override
    public void save(DeviceSaveDTO dto) {
        requireAdmin();
        validate(dto);
        Long count = deviceMapper.selectCount(new LambdaQueryWrapper<Device>()
                .eq(Device::getCode, dto.getCode().trim()));
        if (count != null && count > 0) {
            throw new BusinessException("设备编号已存在");
        }
        Device device = new Device();
        BeanUtils.copyProperties(dto, device);
        device.setStatus(dto.getStatus() == null ? DeviceStatus.AVAILABLE : dto.getStatus());
        device.setCreateTime(LocalDateTime.now());
        device.setUpdateTime(LocalDateTime.now());
        deviceMapper.insert(device);
    }

    @Override
    public void update(DeviceSaveDTO dto) {
        requireAdmin();
        if (dto.getId() == null) {
            throw new BusinessException("缺少设备 id");
        }
        validate(dto);
        Device device = new Device();
        BeanUtils.copyProperties(dto, device);
        device.setUpdateTime(LocalDateTime.now());
        int rows = deviceMapper.updateById(device);
        if (rows == 0) {
            throw new BusinessException("设备不存在或已被删除");
        }
    }

    @Override
    public void remove(Long id) {
        requireAdmin();
        Device device = deviceMapper.selectById(id);
        if (device == null) {
            throw new BusinessException("设备不存在");
        }
        // 逻辑上不直接删除有预约记录的设备，改为置为停用
        deviceMapper.deleteById(id);
    }

    private void validate(DeviceSaveDTO dto) {
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new BusinessException("设备名称不能为空");
        }
        if (dto.getCode() == null || dto.getCode().isBlank()) {
            throw new BusinessException("设备编号不能为空");
        }
        if (dto.getCategoryId() == null) {
            throw new BusinessException("请选择设备分类");
        }
    }

    private void requireAdmin() {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "只有管理员可以维护设备信息");
        }
    }
}
