package com.frxs.marketing.apiimpl.role.apiimpl;

import com.frxs.marketing.api.role.RoleFacade;
import com.frxs.marketing.api.role.request.CreateRoleRequest;
import com.frxs.marketing.api.role.request.UpdateRoleRequest;
import com.frxs.marketing.api.role.request.UpdateRoleStatusRequest;
import com.frxs.marketing.api.role.response.CreateRoleResponse;
import com.frxs.marketing.api.role.response.RoleItem;
import com.frxs.marketing.api.role.response.RoleListPageResponse;
import com.frxs.marketing.apiimpl.role.converter.RoleConverter;
import com.frxs.marketing.service.domain.role.domain.RoleDomain;
import com.frxs.marketing.service.service.PermissionService;
import com.frxs.marketing.service.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class RoleFacadeImpl implements RoleFacade {

    @Autowired
    private RoleService roleService;

    @Autowired
    private PermissionService permissionService;

    @Override
    public RoleListPageResponse page(int pageNum, int pageSize, String name, Integer status) {
        Page<RoleDomain> rolePage = roleService.page(pageNum, pageSize, name, status);
        List<RoleItem> items = rolePage.getContent().stream()
                .map(RoleConverter.INSTANCE::toRoleItem)
                .collect(Collectors.toList());
        RoleListPageResponse response = new RoleListPageResponse();
        response.setTotal(rolePage.getTotalElements());
        response.setList(items);
        return response;
    }

    @Override
    public RoleItem getById(Long id) {
        RoleDomain domain = roleService.getById(id);
        return RoleConverter.INSTANCE.toRoleItem(domain);
    }

    @Override
    public CreateRoleResponse create(CreateRoleRequest request) {
        RoleDomain domain = RoleConverter.INSTANCE.toRoleDomain(request);
        RoleDomain saved = roleService.create(domain);
        return new CreateRoleResponse(saved.getId());
    }

    @Override
    public void update(Long id, UpdateRoleRequest request) {
        RoleDomain domain = RoleConverter.INSTANCE.toRoleDomain(request);
        roleService.update(id, domain);
    }

    @Override
    public void delete(Long id) {
        roleService.delete(id);
    }

    @Override
    public void updateStatus(Long id, UpdateRoleStatusRequest request) {
        roleService.updateStatus(id, request.getStatus());
    }

    @Override
    public List<Long> getRolePermissionIds(Long roleId) {
        return permissionService.getRolePermissionIds(roleId);
    }

    @Override
    public void assignRolePermissions(Long roleId, List<Long> permissionIds) {
        permissionService.assignRolePermissions(roleId, permissionIds);
    }
}
