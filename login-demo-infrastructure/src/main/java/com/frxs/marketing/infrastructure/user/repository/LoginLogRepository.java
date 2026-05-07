package com.frxs.marketing.infrastructure.user.repository;

import com.frxs.marketing.infrastructure.user.entity.LoginLogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public interface LoginLogRepository extends JpaRepository<LoginLogEntity, Long> {

    @Query("SELECT l FROM LoginLogEntity l WHERE " +
           "(:username IS NULL OR l.username = :username) AND " +
           "(:status IS NULL OR l.status = :status) AND " +
           "(:startTime IS NULL OR l.createTime >= :startTime) AND " +
           "(:endTime IS NULL OR l.createTime <= :endTime) " +
           "ORDER BY l.createTime DESC")
    Page<LoginLogEntity> pageQuery(@Param("username") String username,
                                   @Param("status") String status,
                                   @Param("startTime") Date startTime,
                                   @Param("endTime") Date endTime,
                                   Pageable pageable);
}
