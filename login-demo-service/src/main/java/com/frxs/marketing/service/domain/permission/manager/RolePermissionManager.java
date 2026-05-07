package com.frxs.marketing.service.domain.permission.manager;

import com.frxs.marketing.infrastructure.permission.entity.RolePermissionEntity;
import com.frxs.marketing.infrastructure.permission.repository.RolePermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class RolePermissionManager {

    @Autowired
    private RolePermissionRepository rolePermissionRepository;

    public List<Long> getPermissionIdsByRoleId(Long roleId) {
        return rolePermissionRepository.findPermissionIdsByRoleId(roleId);
    }

    @Transactional
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        rolePermissionRepository.deleteByRoleId(roleId);
        rolePermissionRepository.flush();
        for (Long permId : permissionIds) {
            RolePermissionEntity entity = new RolePermissionEntity();
            entity.setRoleId(roleId);
            entity.setPermissionId(permId);
            rolePermissionRepository.save(entity);
        }
    }
}
