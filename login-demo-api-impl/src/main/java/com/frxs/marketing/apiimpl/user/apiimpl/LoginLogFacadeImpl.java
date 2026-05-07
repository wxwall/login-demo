package com.frxs.marketing.apiimpl.user.apiimpl;

import com.frxs.marketing.api.user.LoginLogFacade;
import com.frxs.marketing.api.user.response.LoginLogItem;
import com.frxs.marketing.api.user.response.LoginLogPageResponse;
import com.frxs.marketing.infrastructure.user.entity.LoginLogEntity;
import com.frxs.marketing.service.service.LoginLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class LoginLogFacadeImpl implements LoginLogFacade {

    @Autowired
    private LoginLogService loginLogService;

    @Override
    public void recordLoginLog(String username, String ip, String status, String reason) {
        loginLogService.recordLoginLog(username, ip, status, reason);
    }

    @Override
    public LoginLogPageResponse pageQueryLoginLogs(int page, int size, String username, String status, String startTime, String endTime) {
        Page<LoginLogEntity> logPage = loginLogService.pageQueryLoginLogs(page, size, username, status, startTime, endTime);

        List<LoginLogItem> items = logPage.getContent().stream().map(e -> {
            LoginLogItem item = new LoginLogItem();
            item.setId(e.getId());
            item.setUsername(e.getUsername());
            item.setIp(e.getIp());
            item.setStatus(e.getStatus());
            item.setReason(e.getReason());
            item.setCreateTime(formatDate(e.getCreateTime()));
            return item;
        }).collect(Collectors.toList());

        LoginLogPageResponse response = new LoginLogPageResponse();
        response.setItems(items);
        response.setTotal(logPage.getTotalElements());
        response.setPage(page);
        response.setSize(size);
        response.setTotalPages(logPage.getTotalPages());
        return response;
    }

    @Override
    public void deleteLoginLog(Long id) {
        loginLogService.deleteLoginLog(id);
    }

    @Override
    public void clearAllLoginLogs() {
        loginLogService.clearAllLoginLogs();
    }

    private String formatDate(Date date) {
        if (date == null) return null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(date);
    }
}
