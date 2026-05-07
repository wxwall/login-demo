package com.frxs.marketing.apiimpl.user.converter;

import com.frxs.marketing.api.user.request.CreateUserRequest;
import com.frxs.marketing.api.user.response.LoginResponse;
import com.frxs.marketing.api.user.response.UserCurrentResponse;
import com.frxs.marketing.api.user.response.UserDetailResponse;
import com.frxs.marketing.api.user.response.UserItem;
import com.frxs.marketing.service.domain.user.domain.UserDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface UserConverter {
    UserConverter INSTANCE = Mappers.getMapper(UserConverter.class);

    LoginResponse toLoginResponse(UserDomain userDomain);

    UserCurrentResponse toUserCurrentResponse(UserDomain userDomain);

    @Mapping(target = "createTime", source = "createTime", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Mapping(target = "updateTime", source = "updateTime", dateFormat = "yyyy-MM-dd HH:mm:ss")
    UserItem toUserItem(UserDomain userDomain);

    @Mapping(target = "createTime", source = "createTime", dateFormat = "yyyy-MM-dd HH:mm:ss")
    UserDetailResponse toUserDetailResponse(UserDomain userDomain);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    UserDomain toUserDomain(CreateUserRequest request);
}
