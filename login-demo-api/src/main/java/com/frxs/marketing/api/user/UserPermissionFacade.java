package com.frxs.marketing.api.user;

import com.frxs.marketing.api.permission.response.PermissionNode;

import java.util.List;

public interface UserPermissionFacade {

    List<String> getCurrentUserPermissions(String username);

    List<PermissionNode> getCurrentUserMenus(String username);
}
