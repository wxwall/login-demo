package com.frxs.marketing.api.role.request;

import lombok.Data;

import java.io.Serializable;

@Data
public class UpdateRoleStatusRequest implements Serializable {

    private Integer status;
}
