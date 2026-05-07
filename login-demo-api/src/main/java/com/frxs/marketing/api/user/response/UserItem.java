package com.frxs.marketing.api.user.response;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserItem implements Serializable {

    private Long id;
    private String username;
    private String nickname;
    private String createTime;
    private String updateTime;
}
