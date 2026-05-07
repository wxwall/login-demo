package com.frxs.marketing.service.domain.permission.converter;

import com.frxs.marketing.infrastructure.permission.entity.PermissionEntity;
import com.frxs.marketing.service.domain.permission.domain.PermissionDomain;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PermissionConverter {

    PermissionDomain toDomain(PermissionEntity entity);

    List<PermissionDomain> toDomainList(List<PermissionEntity> entities);

    PermissionEntity toEntity(PermissionDomain domain);
}
