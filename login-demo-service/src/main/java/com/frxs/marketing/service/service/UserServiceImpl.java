package com.frxs.marketing.service.service;

import com.frxs.marketing.service.domain.user.domain.UserDomain;
import com.frxs.marketing.service.domain.user.manager.UserManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserManager userManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDomain login(String username, String password) {
        UserDomain user = userManager.findByUsername(username);
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }
        return user;
    }

    @Override
    public UserDomain getByUsername(String username) {
        return userManager.findByUsername(username);
    }

    @Override
    public Page<UserDomain> pageQueryUsers(int page, int size, String keyword) {
        return userManager.pageQueryUsers(page, size, keyword);
    }

    @Override
    @Transactional
    public UserDomain createUser(UserDomain userDomain) {
        if (userManager.existsByUsername(userDomain.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        // Validate username: 3-20 characters, alphanumeric and underscore only
        if (userDomain.getUsername() == null || !userDomain.getUsername().matches("^[a-zA-Z0-9_]{3,20}$")) {
            throw new RuntimeException("Username must be 3-20 characters");
        }

        // Validate password: 6-30 characters
        if (userDomain.getPassword() == null || userDomain.getPassword().length() < 6 || userDomain.getPassword().length() > 30) {
            throw new RuntimeException("Password must be 6-30 characters");
        }

        // Default nickname to username if not provided
        if (userDomain.getNickname() == null || userDomain.getNickname().trim().isEmpty()) {
            userDomain.setNickname(userDomain.getUsername());
        }

        // Encode password
        userDomain.setPassword(passwordEncoder.encode(userDomain.getPassword()));

        // Set timestamps
        Date now = new Date();
        userDomain.setCreateTime(now);
        userDomain.setUpdateTime(now);

        return userManager.save(userDomain);
    }

    @Override
    @Transactional
    public UserDomain updateUser(Long id, UserDomain userDomain) {
        UserDomain existing = userManager.findById(id);

        // Update nickname if provided
        if (userDomain.getNickname() != null) {
            existing.setNickname(userDomain.getNickname());
        }

        // Update password if provided
        if (userDomain.getPassword() != null && !userDomain.getPassword().trim().isEmpty()) {
            existing.setPassword(passwordEncoder.encode(userDomain.getPassword()));
        }

        existing.setUpdateTime(new Date());

        return userManager.save(existing);
    }

    @Override
    public UserDomain getUserById(Long id) {
        return userManager.findById(id);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        // Verify user exists before deleting
        userManager.findById(id);
        userManager.deleteById(id);
    }
}
