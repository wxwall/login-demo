package com.frxs.marketing.service.service;

import com.frxs.marketing.service.domain.permission.domain.PermissionDomain;

import java.util.List;

public interface UserPermissionService {

    List<String> getUserPermissionCodes(String username);

    List<PermissionDomain> getUserMenuTree(String username);

    boolean hasPermission(String username, String permissionCode);
}
