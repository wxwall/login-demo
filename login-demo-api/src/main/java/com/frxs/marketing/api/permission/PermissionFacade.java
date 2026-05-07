package com.frxs.marketing.api.permission;

import com.frxs.marketing.api.permission.request.CreatePermissionRequest;
import com.frxs.marketing.api.permission.request.UpdatePermissionRequest;
import com.frxs.marketing.api.permission.response.CreatePermissionResponse;
import com.frxs.marketing.api.permission.response.PermissionListPageResponse;
import com.frxs.marketing.api.permission.response.PermissionNode;
import com.frxs.marketing.api.permission.response.PermissionVO;

import java.util.List;

public interface PermissionFacade {

    List<PermissionNode> getPermissionTree();

    PermissionListPageResponse page(int pageNum, int pageSize, String name, Integer type);

    PermissionVO getById(Long id);

    CreatePermissionResponse create(CreatePermissionRequest request);

    void update(Long id, UpdatePermissionRequest request);

    void delete(Long id);
}
