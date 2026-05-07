package com.frxs.marketing.api.user;

import java.util.List;

public interface UserRoleFacade {

    List<Long> getUserRoleIds(Long userId);

    void assignUserRoles(Long userId, List<Long> roleIds);
}
