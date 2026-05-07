package com.frxs.marketing.api.user.response;

import lombok.Data;

import java.io.Serializable;

@Data
public class LoginLogItem implements Serializable {

    private Long id;
    private String username;
    private String ip;
    private String status;
    private String reason;
    private String createTime;
}
