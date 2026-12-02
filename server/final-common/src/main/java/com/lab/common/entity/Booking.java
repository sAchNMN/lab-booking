package com.lab.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.Version;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 预约单，系统核心表。
 * <p>
 * version 字段配合 MyBatis-Plus 的乐观锁插件使用：
 * 审批时若两人同时操作同一张单子，后提交者会因 version 不匹配而更新失败，
 * 从而避免"重复审批""重复归还"。
 */
@Data
public class Booking implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long deviceId;

    private Long userId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    private String purpose;

    /** 见 BookingStatus */
    private Integer status;

    /** 乐观锁版本号 */
    @Version
    private Integer version;

    private String auditRemark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String deviceName;

    @TableField(exist = false)
    private String deviceCode;

    @TableField(exist = false)
    private String deviceLocation;

    @TableField(exist = false)
    private String userName;

    @TableField(exist = false)
    private String statusText;
}
