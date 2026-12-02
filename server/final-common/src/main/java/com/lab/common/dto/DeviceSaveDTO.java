package com.lab.common.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class DeviceSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String code;

    private String name;

    private Long categoryId;

    private String location;

    private Integer status;

    private String description;

    private String image;
}
