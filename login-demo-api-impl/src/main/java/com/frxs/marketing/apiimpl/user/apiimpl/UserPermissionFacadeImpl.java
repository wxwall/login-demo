package com.frxs.marketing.apiimpl.user.apiimpl;

import com.frxs.marketing.api.permission.response.PermissionNode;
import com.frxs.marketing.api.user.UserPermissionFacade;
import com.frxs.marketing.apiimpl.permission.converter.PermissionConverter;
import com.frxs.marketing.service.domain.permission.domain.PermissionDomain;
import com.frxs.marketing.service.service.UserPermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class UserPermissionFacadeImpl implements UserPermissionFacade {

    @Autowired
    private UserPermissionService userPermissionService;

    @Override
    public List<String> getCurrentUserPermissions(String username) {
        return userPermissionService.getUserPermissionCodes(username);
    }

    @Override
    public List<PermissionNode> getCurrentUserMenus(String username) {
        List<PermissionDomain> domains = userPermissionService.getUserMenuTree(username);
        return convertTree(domains);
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
