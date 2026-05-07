package com.frxs.marketing.infrastructure.user.repository;

import com.frxs.marketing.infrastructure.user.entity.UserRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRoleEntity, Long> {

    List<UserRoleEntity> findByUserId(Long userId);

    void deleteByUserId(Long userId);

    @Query("SELECT ur.roleId FROM UserRoleEntity ur WHERE ur.userId = :userId")
    List<Long> findRoleIdsByUserId(@Param("userId") Long userId);

    @Query("SELECT r.code FROM UserRoleEntity ur, RoleEntity r WHERE ur.roleId = r.id AND ur.userId = :userId")
    List<String> findRoleCodesByUserId(@Param("userId") Long userId);
}
