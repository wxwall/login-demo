package com.frxs.marketing.service.domain.user.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class UserDomain implements Serializable {
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private Date createTime;
    private Date updateTime;

    public boolean verifyPassword(String rawPassword) {
        return this.password != null && this.password.equals(rawPassword);
    }
}
