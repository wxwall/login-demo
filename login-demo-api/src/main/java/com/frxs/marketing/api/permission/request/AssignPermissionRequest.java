package com.frxs.marketing.api.permission.request;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class AssignPermissionRequest implements Serializable {

    private List<Long> permissionIds;
}
