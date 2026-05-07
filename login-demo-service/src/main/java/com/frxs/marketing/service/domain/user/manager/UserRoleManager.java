package com.frxs.marketing.service.domain.user.manager;

import com.frxs.marketing.infrastructure.user.entity.UserRoleEntity;
import com.frxs.marketing.infrastructure.user.repository.UserRoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class UserRoleManager {

    @Autowired
    private UserRoleRepository userRoleRepository;

    public List<Long> getRoleIdsByUserId(Long userId) {
        return userRoleRepository.findRoleIdsByUserId(userId);
    }

    public List<String> getRoleCodesByUserId(Long userId) {
        return userRoleRepository.findRoleCodesByUserId(userId);
    }

    @Transactional
    public void assignRoles(Long userId, List<Long> roleIds) {
        userRoleRepository.deleteByUserId(userId);
        for (Long roleId : roleIds) {
            UserRoleEntity entity = new UserRoleEntity();
            entity.setUserId(userId);
            entity.setRoleId(roleId);
            userRoleRepository.save(entity);
        }
    }
}
