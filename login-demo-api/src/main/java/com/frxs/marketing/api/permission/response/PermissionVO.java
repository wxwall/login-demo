package com.frxs.marketing.api.permission.response;

import lombok.Data;

import java.io.Serializable;

@Data
public class PermissionVO implements Serializable {

    private Long id;
    private String name;
    private String code;
    private Integer type;
    private Long parentId;
    private String path;
    private String icon;
    private Integer sort;
    private Integer status;
    private String parentName;
    private String createTime;
    private String updateTime;
}
