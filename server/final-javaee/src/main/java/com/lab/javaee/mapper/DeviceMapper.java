package com.lab.javaee.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lab.common.api.PageQuery;
import com.lab.common.entity.Device;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DeviceMapper extends BaseMapper<Device> {

    /**
     * 设备分页查询，联表带出分类名称。
     * 分页由 MyBatis-Plus 的 PaginationInnerInterceptor 自动改写 SQL 完成。
     */
    IPage<Device> selectDevicePage(IPage<Device> page, @Param("q") PageQuery query);
}
