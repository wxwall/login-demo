package com.frxs.marketing.apiimpl.permission.converter;

import com.frxs.marketing.api.permission.request.CreatePermissionRequest;
import com.frxs.marketing.api.permission.request.UpdatePermissionRequest;
import com.frxs.marketing.api.permission.response.PermissionNode;
import com.frxs.marketing.api.permission.response.PermissionVO;
import com.frxs.marketing.service.domain.permission.domain.PermissionDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface PermissionConverter {

    PermissionConverter INSTANCE = Mappers.getMapper(PermissionConverter.class);

    PermissionNode toPermissionNode(PermissionDomain domain);

    @Mapping(target = "createTime", source = "createTime", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Mapping(target = "updateTime", source = "updateTime", dateFormat = "yyyy-MM-dd HH:mm:ss")
    PermissionVO toPermissionVO(PermissionDomain domain);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    PermissionDomain toDomain(CreatePermissionRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    PermissionDomain toDomain(UpdatePermissionRequest request);
}
