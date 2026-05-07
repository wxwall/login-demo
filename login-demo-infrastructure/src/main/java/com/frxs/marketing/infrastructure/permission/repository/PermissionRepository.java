package com.frxs.marketing.infrastructure.permission.repository;

import com.frxs.marketing.infrastructure.permission.entity.PermissionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PermissionRepository extends JpaRepository<PermissionEntity, Long> {

    List<PermissionEntity> findAllByOrderBySortAsc();

    Optional<PermissionEntity> findByCode(String code);

    boolean existsByCode(String code);

    List<PermissionEntity> findByParentIdOrderBySortAsc(Long parentId);

    @Query("SELECT p.code FROM PermissionEntity p WHERE p.id IN :ids")
    List<String> findCodesByIds(@Param("ids") List<Long> ids);

    @Query("SELECT p FROM PermissionEntity p WHERE " +
            "(:name IS NULL OR p.name LIKE CONCAT('%',:name,'%')) AND " +
            "(:type IS NULL OR p.type = :type)")
    Page<PermissionEntity> findPage(@Param("name") String name,
                                    @Param("type") Integer type,
                                    Pageable pageable);
}
