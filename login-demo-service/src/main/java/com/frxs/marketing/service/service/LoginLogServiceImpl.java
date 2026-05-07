package com.frxs.marketing.service.service;

import com.frxs.marketing.infrastructure.user.entity.LoginLogEntity;
import com.frxs.marketing.infrastructure.user.repository.LoginLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class LoginLogServiceImpl implements LoginLogService {

    @Autowired
    private LoginLogRepository loginLogRepository;

    @Override
    public void recordLoginLog(String username, String ip, String status, String reason) {
        LoginLogEntity entity = new LoginLogEntity();
        entity.setUsername(username);
        entity.setIp(ip);
        entity.setStatus(status);
        entity.setReason(reason);
        entity.setCreateTime(new Date());
        loginLogRepository.save(entity);
    }

    @Override
    public Page<LoginLogEntity> pageQueryLoginLogs(int page, int size, String username, String status, String startTime, String endTime) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Date start = parseDate(startTime);
        Date end = parseDate(endTime);
        return loginLogRepository.pageQuery(
                StringUtils.hasText(username) ? username : null,
                StringUtils.hasText(status) ? status : null,
                start, end, pageable);
    }

    @Override
    public void deleteLoginLog(Long id) {
        if (!loginLogRepository.existsById(id)) {
            throw new RuntimeException("Login log not found");
        }
        loginLogRepository.deleteById(id);
    }

    @Override
    public void clearAllLoginLogs() {
        loginLogRepository.deleteAllInBatch();
    }

    private Date parseDate(String dateStr) {
        if (!StringUtils.hasText(dateStr)) return null;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return sdf.parse(dateStr);
        } catch (Exception e) {
            return null;
        }
    }
}
