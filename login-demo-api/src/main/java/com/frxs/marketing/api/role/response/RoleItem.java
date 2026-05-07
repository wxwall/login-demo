package com.frxs.marketing.api.role.response;

import lombok.Data;

import java.io.Serializable;

@Data
public class RoleItem implements Serializable {

    private Long id;
    private String name;
    private String code;
    private Integer status;
    private Integer sort;
    private String remark;
    private String createTime;
    private String updateTime;
}
