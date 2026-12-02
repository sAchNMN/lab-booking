package com.lab.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审批流水。每一次状态变更都落一条，保证预约单可追溯，
 * 也是 JavaEE 课"声明式事务"最好的演示场景（主表 + 流水表要么都成功要么都回滚）。
 */
@Data
public class ApprovalLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long bookingId;

    private Long operatorId;

    /** SUBMIT / APPROVE / REJECT / CANCEL / FINISH */
    private String action;

    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String operatorName;
}
