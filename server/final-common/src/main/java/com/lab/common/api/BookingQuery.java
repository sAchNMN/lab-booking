package com.lab.common.api;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 预约单查询条件。userId 用于「只看我的预约」，
 * 管理员查询时不传 userId 即可看全部。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BookingQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    private Long userId;

    /** 设备 id，用于查某台设备的历史预约 */
    private Long deviceId;
}
