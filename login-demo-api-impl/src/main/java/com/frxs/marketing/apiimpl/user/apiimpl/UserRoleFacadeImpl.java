package com.frxs.marketing.apiimpl.user.apiimpl;

import com.frxs.marketing.api.user.UserRoleFacade;
import com.frxs.marketing.service.domain.user.manager.UserRoleManager;
import com.frxs.marketing.service.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserRoleFacadeImpl implements UserRoleFacade {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRoleManager userRoleManager;

    @Override
    public List<Long> getUserRoleIds(Long userId) {
        // Verify user exists
        userService.getUserById(userId);
        return userRoleManager.getRoleIdsByUserId(userId);
    }

    @Override
    public void assignUserRoles(Long userId, List<Long> roleIds) {
        // Verify user exists
        userService.getUserById(userId);
        userRoleManager.assignRoles(userId, roleIds);
    }
}
