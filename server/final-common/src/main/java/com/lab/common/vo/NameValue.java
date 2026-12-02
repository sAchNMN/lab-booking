package com.lab.common.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 通用「名称-数值」结构，用于图表数据。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NameValue implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;

    private Long value;
}
