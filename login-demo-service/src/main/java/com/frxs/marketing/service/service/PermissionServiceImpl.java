package com.frxs.marketing.service.service;

import com.frxs.marketing.service.domain.permission.domain.PermissionDomain;
import com.frxs.marketing.service.domain.permission.manager.PermissionManager;
import com.frxs.marketing.service.domain.permission.manager.RolePermissionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class PermissionServiceImpl implements PermissionService {

    @Autowired
    private PermissionManager permissionManager;

    @Autowired
    private RolePermissionManager rolePermissionManager;

    @Override
    public List<PermissionDomain> getPermissionTree() {
        return permissionManager.findAllAsTree();
    }

    @Override
    public List<Long> getRolePermissionIds(Long roleId) {
        return rolePermissionManager.getPermissionIdsByRoleId(roleId);
    }

    @Override
    @Transactional
    public void assignRolePermissions(Long roleId, List<Long> permissionIds) {
        rolePermissionManager.assignPermissions(roleId, permissionIds);
    }

    @Override
    public Page<PermissionDomain> page(int pageNum, int pageSize, String name, Integer type) {
        return permissionManager.findPage(pageNum, pageSize, name, type);
    }

    @Override
    public PermissionDomain getById(Long id) {
        return permissionManager.findById(id);
    }

    @Override
    @Transactional
    public PermissionDomain create(PermissionDomain domain) {
        if (permissionManager.existsByCode(domain.getCode())) {
            throw new RuntimeException("权限标识已存在");
        }
        Date now = new Date();
        domain.setCreateTime(now);
        domain.setUpdateTime(now);
        if (domain.getSort() == null) {
            domain.setSort(0);
        }
        if (domain.getStatus() == null) {
            domain.setStatus(1);
        }
        return permissionManager.save(domain);
    }

    @Override
    @Transactional
    public PermissionDomain update(Long id, PermissionDomain domain) {
        PermissionDomain existing = permissionManager.findById(id);
        existing.setName(domain.getName());
        existing.setCode(domain.getCode());
        existing.setType(domain.getType());
        existing.setParentId(domain.getParentId());
        existing.setPath(domain.getPath());
        existing.setIcon(domain.getIcon());
        existing.setSort(domain.getSort());
        existing.setStatus(domain.getStatus());
        existing.setUpdateTime(new Date());
        return permissionManager.save(existing);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        List<PermissionDomain> children = permissionManager.findByParentId(id);
        if (!children.isEmpty()) {
            throw new RuntimeException("存在子权限，请先删除子权限");
        }
        permissionManager.deleteById(id);
    }
}
