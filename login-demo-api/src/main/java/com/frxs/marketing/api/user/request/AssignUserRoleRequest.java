package com.frxs.marketing.api.user.request;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class AssignUserRoleRequest implements Serializable {

    private List<Long> roleIds;
}
