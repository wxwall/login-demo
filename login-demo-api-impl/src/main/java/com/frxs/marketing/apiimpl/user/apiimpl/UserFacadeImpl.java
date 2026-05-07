package com.frxs.marketing.apiimpl.user.apiimpl;

import com.frxs.marketing.api.user.UserFacade;
import com.frxs.marketing.api.user.request.CreateUserRequest;
import com.frxs.marketing.api.user.request.LoginRequest;
import com.frxs.marketing.api.user.request.UpdateUserRequest;
import com.frxs.marketing.api.user.response.CreateUserResponse;
import com.frxs.marketing.api.user.response.LoginResponse;
import com.frxs.marketing.api.user.response.UserCurrentResponse;
import com.frxs.marketing.api.user.response.UserDetailResponse;
import com.frxs.marketing.api.user.response.UserItem;
import com.frxs.marketing.api.user.response.UserListPageResponse;
import com.frxs.marketing.apiimpl.user.converter.UserConverter;
import com.frxs.marketing.service.domain.user.domain.UserDomain;
import com.frxs.marketing.service.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class UserFacadeImpl implements UserFacade {

    @Autowired
    private UserService userService;

    @Override
    public LoginResponse login(LoginRequest request) {
        UserDomain userDomain = userService.login(request.getUsername(), request.getPassword());
        return UserConverter.INSTANCE.toLoginResponse(userDomain);
    }

    @Override
    public LoginResponse getCurrentUser(String username) {
        UserDomain userDomain = userService.getByUsername(username);
        return UserConverter.INSTANCE.toLoginResponse(userDomain);
    }

    @Override
    public UserCurrentResponse getCurrentUserDetail(String username) {
        UserDomain userDomain = userService.getByUsername(username);
        return UserConverter.INSTANCE.toUserCurrentResponse(userDomain);
    }

    @Override
    public void logout() {
        // Session invalidation is handled by the controller
    }

    @Override
    public UserListPageResponse pageQueryUsers(int page, int size, String keyword) {
        Page<UserDomain> userPage = userService.pageQueryUsers(page, size, keyword);
        List<UserItem> items = userPage.getContent().stream()
                .map(UserConverter.INSTANCE::toUserItem)
                .collect(Collectors.toList());
        UserListPageResponse response = new UserListPageResponse();
        response.setItems(items);
        response.setTotal(userPage.getTotalElements());
        response.setPage(page);
        response.setSize(size);
        response.setTotalPages(userPage.getTotalPages());
        return response;
    }

    @Override
    public CreateUserResponse createUser(CreateUserRequest request) {
        UserDomain userDomain = UserConverter.INSTANCE.toUserDomain(request);
        UserDomain saved = userService.createUser(userDomain);
        return new CreateUserResponse(saved.getId());
    }

    @Override
    public void updateUser(Long id, UpdateUserRequest request) {
        UserDomain userDomain = new UserDomain();
        userDomain.setNickname(request.getNickname());
        userDomain.setPassword(request.getPassword());
        userService.updateUser(id, userDomain);
    }

    @Override
    public UserDetailResponse getUserById(Long id) {
        UserDomain userDomain = userService.getUserById(id);
        return UserConverter.INSTANCE.toUserDetailResponse(userDomain);
    }

    @Override
    public void deleteUser(Long id) {
        userService.deleteUser(id);
    }
}
