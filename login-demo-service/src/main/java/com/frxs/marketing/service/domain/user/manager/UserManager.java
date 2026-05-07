package com.frxs.marketing.service.domain.user.manager;

import com.frxs.marketing.infrastructure.user.entity.UserEntity;
import com.frxs.marketing.infrastructure.user.repository.UserRepository;
import com.frxs.marketing.service.domain.user.converter.UserConverter;
import com.frxs.marketing.service.domain.user.domain.UserDomain;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
public class UserManager {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserConverter userConverter;

    public UserDomain findByUsername(String username) {
        UserEntity entity = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        return userConverter.toDomain(entity);
    }

    public Page<UserDomain> pageQueryUsers(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<UserEntity> entityPage = userRepository.findByKeyword(keyword, pageable);
        return entityPage.map(userConverter::toDomain);
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public UserDomain save(UserDomain userDomain) {
        UserEntity entity = userConverter.toEntity(userDomain);
        UserEntity savedEntity = userRepository.save(entity);
        return userConverter.toDomain(savedEntity);
    }

    public UserDomain findById(Long id) {
        UserEntity entity = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return userConverter.toDomain(entity);
    }

    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }
}
