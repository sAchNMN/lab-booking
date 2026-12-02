package com.lab.common.constant;

/**
 * 设备状态：0 可预约，1 维修中，2 停用。
 */
public final class DeviceStatus {

    public static final int AVAILABLE = 0;
    public static final int REPAIRING = 1;
    public static final int DISABLED = 2;

    private DeviceStatus() {
    }

    public static String desc(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case AVAILABLE -> "可预约";
            case REPAIRING -> "维修中";
            case DISABLED -> "已停用";
            default -> "未知";
        };
    }
}
