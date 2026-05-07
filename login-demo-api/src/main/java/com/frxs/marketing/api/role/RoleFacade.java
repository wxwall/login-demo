package com.frxs.marketing.api.role;

import com.frxs.marketing.api.role.request.CreateRoleRequest;
import com.frxs.marketing.api.role.request.UpdateRoleRequest;
import com.frxs.marketing.api.role.request.UpdateRoleStatusRequest;
import com.frxs.marketing.api.role.response.CreateRoleResponse;
import com.frxs.marketing.api.role.response.RoleItem;
import com.frxs.marketing.api.role.response.RoleListPageResponse;

import java.util.List;

public interface RoleFacade {

    RoleListPageResponse page(int pageNum, int pageSize, String name, Integer status);

    RoleItem getById(Long id);

    CreateRoleResponse create(CreateRoleRequest request);

    void update(Long id, UpdateRoleRequest request);

    void delete(Long id);

    void updateStatus(Long id, UpdateRoleStatusRequest request);

    List<Long> getRolePermissionIds(Long roleId);

    void assignRolePermissions(Long roleId, List<Long> permissionIds);
}
