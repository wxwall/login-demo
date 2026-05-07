package com.frxs.marketing.api.permission.response;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class PermissionNode implements Serializable {

    private Long id;
    private String name;
    private String code;
    private Integer type;
    private Long parentId;
    private String path;
    private String icon;
    private Integer sort;
    private Integer status;
    private List<PermissionNode> children = new ArrayList<>();
}
