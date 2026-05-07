package com.frxs.marketing.api.user.response;

import lombok.Data;

import java.io.Serializable;

@Data
public class LoginResponse implements Serializable {
    private String username;
    private String nickname;
}
