package com.lab.common.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class StatsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private long deviceTotal;

    private long bookingTotal;

    private long pendingTotal;

    private long todayBooking;

    /** 各状态预约单数量，用于饼图 */
    private List<NameValue> statusStats = new ArrayList<>();

    /** 设备预约次数排行，用于柱状图 */
    private List<NameValue> deviceRank = new ArrayList<>();
}
