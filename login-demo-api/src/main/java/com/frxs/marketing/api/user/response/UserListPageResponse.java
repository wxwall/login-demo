package com.frxs.marketing.api.user.response;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class UserListPageResponse implements Serializable {

    private List<UserItem> items;
    private Long total;
    private Integer page;
    private Integer size;
    private Integer totalPages;
}
