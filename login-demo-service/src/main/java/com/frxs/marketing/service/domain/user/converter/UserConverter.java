package com.frxs.marketing.service.domain.user.converter;

import com.frxs.marketing.infrastructure.user.entity.UserEntity;
import com.frxs.marketing.service.domain.user.domain.UserDomain;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserConverter {
    UserDomain toDomain(UserEntity entity);

    UserEntity toEntity(UserDomain domain);
}
