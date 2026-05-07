package com.frxs.marketing.api.user;

import com.frxs.marketing.api.user.request.CreateUserRequest;
import com.frxs.marketing.api.user.request.LoginRequest;
import com.frxs.marketing.api.user.request.UpdateUserRequest;
import com.frxs.marketing.api.user.response.CreateUserResponse;
import com.frxs.marketing.api.user.response.LoginResponse;
import com.frxs.marketing.api.user.response.UserCurrentResponse;
import com.frxs.marketing.api.user.response.UserDetailResponse;
import com.frxs.marketing.api.user.response.UserListPageResponse;

public interface UserFacade {
    LoginResponse login(LoginRequest request);

    LoginResponse getCurrentUser(String username);

    UserCurrentResponse getCurrentUserDetail(String username);

    void logout();

    UserListPageResponse pageQueryUsers(int page, int size, String keyword);

    CreateUserResponse createUser(CreateUserRequest request);

    void updateUser(Long id, UpdateUserRequest request);

    UserDetailResponse getUserById(Long id);

    void deleteUser(Long id);
}
