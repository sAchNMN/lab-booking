package com.lab.common.constant;

/**
 * 预约单状态机。
 * <pre>
 *   0 待审批 --审批通过--> 1 已通过 --归还--> 4 已完成
 *   0 待审批 --审批驳回--> 2 已驳回
 *   0 待审批 --用户取消--> 3 已取消
 *   1 已通过 --用户取消--> 3 已取消
 * </pre>
 * 状态只能按上面的路径流转，这是答辩时"为什么不用一个 boolean 表示"的标准答案。
 */
public final class BookingStatus {

    /** 待审批 */
    public static final int PENDING = 0;
    /** 已通过 */
    public static final int APPROVED = 1;
    /** 已驳回 */
    public static final int REJECTED = 2;
    /** 已取消 */
    public static final int CANCELED = 3;
    /** 已完成 */
    public static final int FINISHED = 4;

    private BookingStatus() {
    }

    public static String desc(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case PENDING -> "待审批";
            case APPROVED -> "已通过";
            case REJECTED -> "已驳回";
            case CANCELED -> "已取消";
            case FINISHED -> "已完成";
            default -> "未知";
        };
    }

    /** 占用设备时段的状态：待审批与已通过都会占用，防止重复预约 */
    public static boolean isOccupied(Integer status) {
        return status != null && (status == PENDING || status == APPROVED);
    }
}
