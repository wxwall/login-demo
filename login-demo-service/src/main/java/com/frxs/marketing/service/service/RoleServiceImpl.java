package com.frxs.marketing.service.service;

import com.frxs.marketing.service.domain.role.domain.RoleDomain;
import com.frxs.marketing.service.domain.role.manager.RoleManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleManager roleManager;

    @Override
    public Page<RoleDomain> page(int pageNum, int pageSize, String name, Integer status) {
        return roleManager.page(pageNum, pageSize, name, status);
    }

    @Override
    public RoleDomain getById(Long id) {
        return roleManager.findById(id);
    }

    @Override
    @Transactional
    public RoleDomain create(RoleDomain roleDomain) {
        if (roleManager.existsByCode(roleDomain.getCode())) {
            throw new RuntimeException("角色编码已存在");
        }
        Date now = new Date();
        roleDomain.setCreateTime(now);
        roleDomain.setUpdateTime(now);
        return roleManager.save(roleDomain);
    }

    @Override
    @Transactional
    public RoleDomain update(Long id, RoleDomain roleDomain) {
        RoleDomain existing = roleManager.findById(id);
        existing.setName(roleDomain.getName());
        existing.setStatus(roleDomain.getStatus());
        existing.setSort(roleDomain.getSort());
        existing.setRemark(roleDomain.getRemark());
        existing.setUpdateTime(new Date());
        return roleManager.save(existing);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        RoleDomain role = roleManager.findById(id);
        if (role.isPreset()) {
            throw new RuntimeException("预置角色不可删除");
        }
        roleManager.deleteById(id);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        RoleDomain role = roleManager.findById(id);
        if ("ROLE_SUPER_ADMIN".equals(role.getCode()) && status == 0) {
            throw new RuntimeException("超级管理员不可禁用");
        }
        role.setStatus(status);
        role.setUpdateTime(new Date());
        roleManager.save(role);
    }
}
