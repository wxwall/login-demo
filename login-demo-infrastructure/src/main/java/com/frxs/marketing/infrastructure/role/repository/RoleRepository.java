package com.frxs.marketing.infrastructure.role.repository;

import com.frxs.marketing.infrastructure.role.entity.RoleEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<RoleEntity, Long> {

    Optional<RoleEntity> findByCode(String code);

    boolean existsByCode(String code);

    @Query("SELECT r FROM RoleEntity r WHERE " +
            "(:name IS NULL OR r.name LIKE CONCAT('%',:name,'%')) AND " +
            "(:status IS NULL OR r.status = :status)")
    Page<RoleEntity> findPage(@Param("name") String name,
                              @Param("status") Integer status,
                              Pageable pageable);
}
