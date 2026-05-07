package com.frxs.marketing.service.domain.role.manager;

import com.frxs.marketing.infrastructure.role.entity.RoleEntity;
import com.frxs.marketing.infrastructure.role.repository.RoleRepository;
import com.frxs.marketing.service.domain.role.converter.RoleConverter;
import com.frxs.marketing.service.domain.role.domain.RoleDomain;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class RoleManager {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private RoleConverter roleConverter;

    public Page<RoleDomain> page(int pageNum, int pageSize, String name, Integer status) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.ASC, "sort"));
        Page<RoleEntity> entityPage = roleRepository.findPage(name, status, pageable);
        return entityPage.map(roleConverter::toDomain);
    }

    public RoleDomain findById(Long id) {
        RoleEntity entity = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("角色不存在"));
        return roleConverter.toDomain(entity);
    }

    public RoleDomain save(RoleDomain roleDomain) {
        RoleEntity entity = roleConverter.toEntity(roleDomain);
        RoleEntity saved = roleRepository.save(entity);
        return roleConverter.toDomain(saved);
    }

    public void deleteById(Long id) {
        roleRepository.deleteById(id);
    }

    public boolean existsByCode(String code) {
        return roleRepository.existsByCode(code);
    }
}
