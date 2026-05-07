package com.frxs.marketing.infrastructure.permission.repository;

import com.frxs.marketing.infrastructure.permission.entity.RolePermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermissionEntity, Long> {

    List<RolePermissionEntity> findByRoleId(Long roleId);

    List<RolePermissionEntity> findByRoleIdIn(List<Long> roleIds);

    void deleteByRoleId(Long roleId);

    @Query("SELECT rp.permissionId FROM RolePermissionEntity rp WHERE rp.roleId = :roleId")
    List<Long> findPermissionIdsByRoleId(@Param("roleId") Long roleId);

    @Query("SELECT rp.permissionId FROM RolePermissionEntity rp WHERE rp.roleId IN :roleIds")
    List<Long> findPermissionIdsByRoleIdIn(@Param("roleIds") List<Long> roleIds);
}
