package com.frxs.marketing.apiimpl.role.converter;

import com.frxs.marketing.api.role.request.CreateRoleRequest;
import com.frxs.marketing.api.role.request.UpdateRoleRequest;
import com.frxs.marketing.api.role.response.RoleItem;
import com.frxs.marketing.service.domain.role.domain.RoleDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface RoleConverter {

    RoleConverter INSTANCE = Mappers.getMapper(RoleConverter.class);

    @Mapping(target = "createTime", source = "createTime", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Mapping(target = "updateTime", source = "updateTime", dateFormat = "yyyy-MM-dd HH:mm:ss")
    RoleItem toRoleItem(RoleDomain domain);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    RoleDomain toRoleDomain(CreateRoleRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "code", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    RoleDomain toRoleDomain(UpdateRoleRequest request);
}
