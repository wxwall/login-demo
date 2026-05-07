package com.frxs.marketing.api.role.response;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class RoleListPageResponse implements Serializable {

    private Long total;
    private List<RoleItem> list;
}
