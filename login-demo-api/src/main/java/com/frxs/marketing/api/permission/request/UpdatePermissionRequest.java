package com.frxs.marketing.api.permission.request;

import lombok.Data;

import java.io.Serializable;

@Data
public class UpdatePermissionRequest implements Serializable {

    private String name;
    private String code;
    private Integer type;
    private Long parentId;
    private String path;
    private String icon;
    private Integer sort;
    private Integer status;
}
