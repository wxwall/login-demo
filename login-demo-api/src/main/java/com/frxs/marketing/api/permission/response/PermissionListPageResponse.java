package com.frxs.marketing.api.permission.response;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class PermissionListPageResponse implements Serializable {

    private Long total;
    private List<PermissionVO> list;
}
