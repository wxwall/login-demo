package com.frxs.marketing.apiimpl.permission.apiimpl;

import com.frxs.marketing.api.permission.PermissionFacade;
import com.frxs.marketing.api.permission.request.CreatePermissionRequest;
import com.frxs.marketing.api.permission.request.UpdatePermissionRequest;
import com.frxs.marketing.api.permission.response.CreatePermissionResponse;
import com.frxs.marketing.api.permission.response.PermissionListPageResponse;
import com.frxs.marketing.api.permission.response.PermissionNode;
import com.frxs.marketing.api.permission.response.PermissionVO;
import com.frxs.marketing.apiimpl.permission.converter.PermissionConverter;
import com.frxs.marketing.service.domain.permission.domain.PermissionDomain;
import com.frxs.marketing.service.domain.permission.manager.PermissionManager;
import com.frxs.marketing.service.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PermissionFacadeImpl implements PermissionFacade {

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private PermissionManager permissionManager;

    @Override
    public List<PermissionNode> getPermissionTree() {
        List<PermissionDomain> domains = permissionService.getPermissionTree();
        return convertTree(domains);
    }

    @Override
    public PermissionListPageResponse page(int pageNum, int pageSize, String name, Integer type) {
        Page<PermissionDomain> permPage = permissionService.page(pageNum, pageSize, name, type);
        List<PermissionVO> items = permPage.getContent().stream()
                .map(domain -> {
                    PermissionVO vo = PermissionConverter.INSTANCE.toPermissionVO(domain);
                    // Look up parent name
                    if (domain.getParentId() != null && domain.getParentId() != 0L) {
                        try {
                            PermissionDomain parent = permissionManager.findById(domain.getParentId());
                            vo.setParentName(parent.getName());
                        } catch (Exception e) {
                            vo.setParentName(null);
                        }
                    }
                    return vo;
                })
                .collect(Collectors.toList());
        PermissionListPageResponse response = new PermissionListPageResponse();
        response.setTotal(permPage.getTotalElements());
        response.setList(items);
        return response;
    }

    @Override
    public PermissionVO getById(Long id) {
        PermissionDomain domain = permissionService.getById(id);
        return PermissionConverter.INSTANCE.toPermissionVO(domain);
    }

    @Override
    public CreatePermissionResponse create(CreatePermissionRequest request) {
        PermissionDomain domain = PermissionConverter.INSTANCE.toDomain(request);
        PermissionDomain saved = permissionService.create(domain);
        return new CreatePermissionResponse(saved.getId());
    }

    @Override
    public void update(Long id, UpdatePermissionRequest request) {
        PermissionDomain domain = PermissionConverter.INSTANCE.toDomain(request);
        permissionService.update(id, domain);
    }

    @Override
    public void delete(Long id) {
        permissionService.delete(id);
    }

    private List<PermissionNode> convertTree(List<PermissionDomain> domains) {
        List<PermissionNode> nodes = new ArrayList<>();
        for (PermissionDomain domain : domains) {
            nodes.add(convertNode(domain));
        }
        return nodes;
    }

    private PermissionNode convertNode(PermissionDomain domain) {
        return PermissionConverter.INSTANCE.toPermissionNode(domain);
    }
}
