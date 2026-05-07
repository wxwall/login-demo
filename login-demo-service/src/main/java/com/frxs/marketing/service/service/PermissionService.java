package com.frxs.marketing.service.service;

import com.frxs.marketing.service.domain.permission.domain.PermissionDomain;
import org.springframework.data.domain.Page;

import java.util.List;

public interface PermissionService {

    List<PermissionDomain> getPermissionTree();

    List<Long> getRolePermissionIds(Long roleId);

    void assignRolePermissions(Long roleId, List<Long> permissionIds);

    Page<PermissionDomain> page(int pageNum, int pageSize, String name, Integer type);

    PermissionDomain getById(Long id);

    PermissionDomain create(PermissionDomain domain);

    PermissionDomain update(Long id, PermissionDomain domain);

    void delete(Long id);
}
