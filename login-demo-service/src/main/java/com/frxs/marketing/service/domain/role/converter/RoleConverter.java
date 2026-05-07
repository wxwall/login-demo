package com.frxs.marketing.service.domain.role.converter;

import com.frxs.marketing.infrastructure.role.entity.RoleEntity;
import com.frxs.marketing.service.domain.role.domain.RoleDomain;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RoleConverter {

    RoleDomain toDomain(RoleEntity entity);

    RoleEntity toEntity(RoleDomain domain);
}
