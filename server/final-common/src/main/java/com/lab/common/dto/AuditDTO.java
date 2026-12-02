package com.lab.common.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class AuditDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long bookingId;

    /** true 通过，false 驳回 */
    private Boolean approved;

    private String remark;
}
