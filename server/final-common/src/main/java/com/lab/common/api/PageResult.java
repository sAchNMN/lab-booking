package com.lab.common.api;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 分页返回结构，避免前端直接依赖 MyBatis-Plus 的 IPage。
 */
@Data
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private long total;

    private long pageNum;

    private long pageSize;

    private List<T> records = new ArrayList<>();

    public static <T> PageResult<T> of(long total, long pageNum, long pageSize, List<T> records) {
        PageResult<T> p = new PageResult<>();
        p.setTotal(total);
        p.setPageNum(pageNum);
        p.setPageSize(pageSize);
        p.setRecords(records == null ? new ArrayList<>() : records);
        return p;
    }

    public static <T> PageResult<T> empty(long pageNum, long pageSize) {
        return of(0, pageNum, pageSize, new ArrayList<>());
    }
}
