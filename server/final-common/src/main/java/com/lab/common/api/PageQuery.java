package com.lab.common.api;

import lombok.Data;

import java.io.Serializable;

/**
 * 通用分页查询参数。前端通过 query 传递，?pageNum=1&pageSize=10&keyword=显微镜
 */
@Data
public class PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long pageNum = 1L;

    private Long pageSize = 10L;

    private String keyword;

    /** 分类过滤（可选） */
    private Long categoryId;

    /** 状态过滤（可选） */
    private Integer status;

    public long safePageNum() {
        return pageNum == null || pageNum < 1 ? 1 : pageNum;
    }

    public long safePageSize() {
        if (pageSize == null || pageSize < 1) {
            return 10;
        }
        return Math.min(pageSize, 100);
    }
}
