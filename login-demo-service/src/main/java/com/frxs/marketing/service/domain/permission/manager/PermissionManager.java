package com.frxs.marketing.service.domain.permission.manager;

import com.frxs.marketing.infrastructure.permission.entity.PermissionEntity;
import com.frxs.marketing.infrastructure.permission.repository.PermissionRepository;
import com.frxs.marketing.infrastructure.permission.repository.RolePermissionRepository;
import com.frxs.marketing.service.domain.permission.converter.PermissionConverter;
import com.frxs.marketing.service.domain.permission.domain.PermissionDomain;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class PermissionManager {

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private RolePermissionRepository rolePermissionRepository;

    @Autowired
    private PermissionConverter permissionConverter;

    public Page<PermissionDomain> findPage(int pageNum, int pageSize, String name, Integer type) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.ASC, "sort"));
        Page<PermissionEntity> entityPage = permissionRepository.findPage(name, type, pageable);
        return entityPage.map(permissionConverter::toDomain);
    }

    public PermissionDomain findById(Long id) {
        PermissionEntity entity = permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("权限不存在"));
        return permissionConverter.toDomain(entity);
    }

    public PermissionDomain save(PermissionDomain domain) {
        PermissionEntity entity = permissionConverter.toEntity(domain);
        PermissionEntity saved = permissionRepository.save(entity);
        return permissionConverter.toDomain(saved);
    }

    public void deleteById(Long id) {
        permissionRepository.deleteById(id);
    }

    public boolean existsByCode(String code) {
        return permissionRepository.existsByCode(code);
    }

    public List<PermissionDomain> findByParentId(Long parentId) {
        List<PermissionEntity> entities = permissionRepository.findByParentIdOrderBySortAsc(parentId);
        return permissionConverter.toDomainList(entities);
    }

    public List<PermissionDomain> findAll() {
        List<PermissionEntity> entities = permissionRepository.findAllByOrderBySortAsc();
        return permissionConverter.toDomainList(entities);
    }

    public List<String> getAllPermissionCodes() {
        return permissionRepository.findAll().stream()
                .map(PermissionEntity::getCode)
                .collect(Collectors.toList());
    }

    public List<String> getPermissionCodesByRoleIds(List<Long> roleIds) {
        List<Long> permIds = rolePermissionRepository.findPermissionIdsByRoleIdIn(roleIds);
        if (permIds.isEmpty()) {
            return Collections.emptyList();
        }
        return permissionRepository.findCodesByIds(permIds).stream()
                .distinct()
                .collect(Collectors.toList());
    }

    public List<PermissionDomain> buildTree(List<PermissionDomain> domains) {
        Map<Long, PermissionDomain> nodeMap = new LinkedHashMap<>();
        List<PermissionDomain> roots = new ArrayList<>();

        for (PermissionDomain domain : domains) {
            PermissionDomain node = new PermissionDomain();
            copyProperties(node, domain);
            nodeMap.put(node.getId(), node);
        }

        for (PermissionDomain node : nodeMap.values()) {
            if (node.getParentId() == null || node.getParentId() == 0L) {
                roots.add(node);
            } else {
                PermissionDomain parent = nodeMap.get(node.getParentId());
                if (parent != null) {
                    parent.getChildren().add(node);
                }
            }
        }

        return roots;
    }

    public List<PermissionDomain> findMenuTreeByRoleIds(List<Long> roleIds) {
        List<Long> permIds = rolePermissionRepository.findPermissionIdsByRoleIdIn(roleIds);
        if (permIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<PermissionEntity> entities = permissionRepository.findAllById(permIds);
        List<PermissionDomain> domains = permissionConverter.toDomainList(entities);
        // Filter menu type (1=directory, 2=menu)
        domains = domains.stream()
                .filter(p -> p.getType() == 1 || p.getType() == 2)
                .collect(Collectors.toList());
        return buildTree(domains);
    }

    public List<PermissionDomain> findAllMenuTree() {
        List<PermissionEntity> entities = permissionRepository.findAllByOrderBySortAsc();
        List<PermissionDomain> domains = permissionConverter.toDomainList(entities);
        // Filter menu type (1=directory, 2=menu)
        domains = domains.stream()
                .filter(p -> p.getType() == 1 || p.getType() == 2)
                .collect(Collectors.toList());
        return buildTree(domains);
    }

    public List<PermissionDomain> findAllAsTree() {
        List<PermissionEntity> entities = permissionRepository.findAllByOrderBySortAsc();
        List<PermissionDomain> domains = permissionConverter.toDomainList(entities);
        return buildTree(domains);
    }

    private void copyProperties(PermissionDomain target, PermissionDomain source) {
        target.setId(source.getId());
        target.setName(source.getName());
        target.setCode(source.getCode());
        target.setType(source.getType());
        target.setParentId(source.getParentId());
        target.setPath(source.getPath());
        target.setIcon(source.getIcon());
        target.setSort(source.getSort());
        target.setStatus(source.getStatus());
        target.setCreateTime(source.getCreateTime());
        target.setUpdateTime(source.getUpdateTime());
    }
}
