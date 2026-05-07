package com.frxs.marketing.api.user.response;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 当前登录用户信息响应 DTO
 * 包含 UserEntity 中除密码外的所有字段
 */
@Data
public class UserCurrentResponse implements Serializable {

    private Long id;
    private String username;
    private String nickname;
    private Date createTime;
    private Date updateTime;
}
