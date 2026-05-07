package com.frxs.marketing.infrastructure.user.repository;

import com.frxs.marketing.infrastructure.user.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUsername(String username);

    boolean existsByUsername(String username);

    @Query("SELECT u FROM UserEntity u WHERE (:keyword IS NULL OR u.username LIKE CONCAT('%',:keyword,'%') OR u.nickname LIKE CONCAT('%',:keyword,'%'))")
    Page<UserEntity> findByKeyword(@Param("keyword") String keyword, Pageable pageable);
}
