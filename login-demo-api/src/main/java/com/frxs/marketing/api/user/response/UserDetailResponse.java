package com.frxs.marketing.api.user.response;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserDetailResponse implements Serializable {
    private Long id;
    private String username;
    private String nickname;
    private String createTime;
}
