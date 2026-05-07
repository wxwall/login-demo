package com.frxs.marketing.service.service;

import com.frxs.marketing.service.domain.role.domain.RoleDomain;
import org.springframework.data.domain.Page;

public interface RoleService {

    Page<RoleDomain> page(int pageNum, int pageSize, String name, Integer status);

    RoleDomain getById(Long id);

    RoleDomain create(RoleDomain roleDomain);

    RoleDomain update(Long id, RoleDomain roleDomain);

    void delete(Long id);

    void updateStatus(Long id, Integer status);
}
