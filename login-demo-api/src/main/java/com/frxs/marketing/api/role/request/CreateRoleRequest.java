package com.frxs.marketing.api.role.request;

import lombok.Data;

import java.io.Serializable;

@Data
public class CreateRoleRequest implements Serializable {

    private String name;
    private String code;
    private Integer status;
    private Integer sort;
    private String remark;
}
