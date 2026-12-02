package com.lab.common.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 设备已被占用的时段。
 * <p>
 * 刻意只暴露时间和状态，不带 userId / purpose —— 别人的预约用途属于隐私，
 * 前端只需要知道"这段时间不能用"。
 */
@Data
public class OccupiedSlot implements Serializable {

    private static final long serialVersionUID = 1L;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /** 0 待审批 1 已通过 */
    private Integer status;

    private String statusText;
}
