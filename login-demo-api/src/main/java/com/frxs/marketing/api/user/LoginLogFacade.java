package com.frxs.marketing.api.user;

import com.frxs.marketing.api.user.response.LoginLogPageResponse;

public interface LoginLogFacade {

    void recordLoginLog(String username, String ip, String status, String reason);

    LoginLogPageResponse pageQueryLoginLogs(int page, int size, String username, String status, String startTime, String endTime);

    void deleteLoginLog(Long id);

    void clearAllLoginLogs();
}
