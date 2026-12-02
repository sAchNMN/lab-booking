package com.lab.javaee.service;

import com.lab.common.api.PageQuery;
import com.lab.common.api.PageResult;
import com.lab.common.dto.DeviceSaveDTO;
import com.lab.common.entity.Category;
import com.lab.common.entity.Device;

import java.util.List;

public interface DeviceService {

    PageResult<Device> page(PageQuery query);

    Device detail(Long id);

    List<Device> listAll();

    List<Category> categories();

    void save(DeviceSaveDTO dto);

    void update(DeviceSaveDTO dto);

    void remove(Long id);
}
