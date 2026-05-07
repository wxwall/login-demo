package com.frxs.marketing.service.service;

import com.frxs.marketing.infrastructure.user.entity.LoginLogEntity;
import org.springframework.data.domain.Page;

public interface LoginLogService {

    void recordLoginLog(String username, String ip, String status, String reason);

    Page<LoginLogEntity> pageQueryLoginLogs(int page, int size, String username, String status, String startTime, String endTime);

    void deleteLoginLog(Long id);

    void clearAllLoginLogs();
}
