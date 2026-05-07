package com.frxs.marketing.service.service;

import com.frxs.marketing.service.domain.permission.domain.PermissionDomain;
import com.frxs.marketing.service.domain.permission.manager.PermissionManager;
import com.frxs.marketing.service.domain.user.domain.UserDomain;
import com.frxs.marketing.service.domain.user.manager.UserManager;
import com.frxs.marketing.service.domain.user.manager.UserRoleManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class UserPermissionServiceImpl implements UserPermissionService {

    @Autowired
    private UserManager userManager;

    @Autowired
    private UserRoleManager userRoleManager;

    @Autowired
    private PermissionManager permissionManager;

    @Override
    public List<String> getUserPermissionCodes(String username) {
        UserDomain user = userManager.findByUsername(username);
        List<String> roleCodes = userRoleManager.getRoleCodesByUserId(user.getId());

        // Super admin has all permissions
        if (roleCodes.contains("ROLE_SUPER_ADMIN")) {
            return permissionManager.getAllPermissionCodes();
        }

        List<Long> roleIds = userRoleManager.getRoleIdsByUserId(user.getId());
        if (roleIds.isEmpty()) {
            return Collections.emptyList();
        }
        return permissionManager.getPermissionCodesByRoleIds(roleIds);
    }

    @Override
    public List<PermissionDomain> getUserMenuTree(String username) {
        UserDomain user = userManager.findByUsername(username);
        List<String> roleCodes = userRoleManager.getRoleCodesByUserId(user.getId());

        // Super admin has all menus
        if (roleCodes.contains("ROLE_SUPER_ADMIN")) {
            return permissionManager.findAllMenuTree();
        }

        List<Long> roleIds = userRoleManager.getRoleIdsByUserId(user.getId());
        if (roleIds.isEmpty()) {
            return Collections.emptyList();
        }
        return permissionManager.findMenuTreeByRoleIds(roleIds);
    }

    @Override
    public boolean hasPermission(String username, String permissionCode) {
        return getUserPermissionCodes(username).contains(permissionCode);
    }
}
