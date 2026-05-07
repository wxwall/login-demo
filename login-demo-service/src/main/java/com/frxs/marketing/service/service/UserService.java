package com.frxs.marketing.service.service;

import com.frxs.marketing.service.domain.user.domain.UserDomain;
import org.springframework.data.domain.Page;

public interface UserService {
    UserDomain login(String username, String password);

    UserDomain getByUsername(String username);

    Page<UserDomain> pageQueryUsers(int page, int size, String keyword);

    UserDomain createUser(UserDomain userDomain);

    UserDomain updateUser(Long id, UserDomain userDomain);

    UserDomain getUserById(Long id);

    void deleteUser(Long id);
}
