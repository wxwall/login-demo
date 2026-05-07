package com.frxs.marketing.service.domain.permission.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
public class PermissionDomain implements Serializable {

    private Long id;
    private String name;
    private String code;
    private Integer type;
    private Long parentId;
    private String path;
    private String icon;
    private Integer sort;
    private Integer status;
    private Date createTime;
    private Date updateTime;

    /** Transient tree children */
    private List<PermissionDomain> children = new ArrayList<>();
}
