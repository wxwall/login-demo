package com.frxs.marketing.api.user.request;

import lombok.Data;

import java.io.Serializable;

@Data
public class UpdateUserRequest implements Serializable {
    private String nickname;
    private String password;
}
