package com.frxs.marketing.api.user.request;

import lombok.Data;

import java.io.Serializable;

@Data
public class CreateUserRequest implements Serializable {
    private String username;
    private String password;
    private String nickname;
}
