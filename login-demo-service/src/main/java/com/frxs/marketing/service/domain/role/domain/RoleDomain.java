package com.frxs.marketing.service.domain.role.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Data
public class RoleDomain implements Serializable {

    private static final List<String> PRESET_CODES = Arrays.asList("ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_USER");

    private Long id;
    private String name;
    private String code;
    private Integer status;
    private Integer sort;
    private String remark;
    private Date createTime;
    private Date updateTime;

    public boolean isPreset() {
        return PRESET_CODES.contains(code);
    }
}
