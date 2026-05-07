package com.frxs.marketing.service.service;

import com.frxs.marketing.infrastructure.user.entity.LoginLogEntity;
import com.frxs.marketing.infrastructure.user.repository.LoginLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for LoginLogServiceImpl.
 * All dependencies (LoginLogRepository) are mocked.
 */
@ExtendWith(MockitoExtension.class)
class LoginLogServiceImplTest {

    @Mock
    private LoginLogRepository loginLogRepository;

    @InjectMocks
    private LoginLogServiceImpl loginLogService;

    private LoginLogEntity testEntity;

    @BeforeEach
    void setUp() {
        testEntity = new LoginLogEntity();
        testEntity.setId(1L);
        testEntity.setUsername("admin");
        testEntity.setIp("192.168.1.100");
        testEntity.setStatus("SUCCESS");
        testEntity.setReason(null);
        testEntity.setCreateTime(new Date());
    }

    // ========== recordLoginLog() ==========

    @Test
    void testRecordLoginLog_shouldSaveEntity_whenCalled() {
        when(loginLogRepository.save(any(LoginLogEntity.class))).thenReturn(testEntity);

        loginLogService.recordLoginLog("admin", "192.168.1.100", "SUCCESS", null);

        verify(loginLogRepository).save(argThat(entity ->
                "admin".equals(entity.getUsername()) &&
                "192.168.1.100".equals(entity.getIp()) &&
                "SUCCESS".equals(entity.getStatus()) &&
                entity.getReason() == null &&
                entity.getCreateTime() != null
        ));
    }

    @Test
    void testRecordLoginLog_shouldSaveWithReason_whenFailed() {
        when(loginLogRepository.save(any(LoginLogEntity.class))).thenReturn(testEntity);

        loginLogService.recordLoginLog("unknown", "10.0.0.5", "FAIL", "用户名或密码错误");

        verify(loginLogRepository).save(argThat(entity ->
                "unknown".equals(entity.getUsername()) &&
                "FAIL".equals(entity.getStatus()) &&
                "用户名或密码错误".equals(entity.getReason())
        ));
    }

    // ========== pageQueryLoginLogs() ==========

    @Test
    void testPageQueryLoginLogs_shouldReturnPage_whenNoFilters() {
        Page<LoginLogEntity> page = new PageImpl<>(Collections.singletonList(testEntity));
        when(loginLogRepository.pageQuery(isNull(), isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(page);

        Page<LoginLogEntity> result = loginLogService.pageQueryLoginLogs(1, 10, null, null, null, null);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getUsername()).isEqualTo("admin");
        verify(loginLogRepository).pageQuery(isNull(), isNull(), isNull(), isNull(), any(Pageable.class));
    }

    @Test
    void testPageQueryLoginLogs_shouldFilterByUsername() {
        Page<LoginLogEntity> page = new PageImpl<>(Collections.singletonList(testEntity));
        when(loginLogRepository.pageQuery(eq("admin"), isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(page);

        Page<LoginLogEntity> result = loginLogService.pageQueryLoginLogs(1, 10, "admin", null, null, null);

        assertThat(result.getContent()).hasSize(1);
        verify(loginLogRepository).pageQuery(eq("admin"), isNull(), isNull(), isNull(), any(Pageable.class));
    }

    @Test
    void testPageQueryLoginLogs_shouldFilterByStatus() {
        Page<LoginLogEntity> page = new PageImpl<>(Collections.singletonList(testEntity));
        when(loginLogRepository.pageQuery(isNull(), eq("SUCCESS"), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(page);

        Page<LoginLogEntity> result = loginLogService.pageQueryLoginLogs(1, 10, null, "SUCCESS", null, null);

        assertThat(result.getContent()).hasSize(1);
        verify(loginLogRepository).pageQuery(isNull(), eq("SUCCESS"), isNull(), isNull(), any(Pageable.class));
    }

    @Test
    void testPageQueryLoginLogs_shouldReturnEmpty_whenNoMatchingRecords() {
        Page<LoginLogEntity> emptyPage = new PageImpl<>(Collections.emptyList());
        when(loginLogRepository.pageQuery(eq("nonexistent"), isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(emptyPage);

        Page<LoginLogEntity> result = loginLogService.pageQueryLoginLogs(1, 10, "nonexistent", null, null, null);

        assertThat(result.getContent()).isEmpty();
        verify(loginLogRepository).pageQuery(eq("nonexistent"), isNull(), isNull(), isNull(), any(Pageable.class));
    }

    // ========== deleteLoginLog() ==========

    @Test
    void testDeleteLoginLog_shouldDelete_whenExists() {
        when(loginLogRepository.existsById(1L)).thenReturn(true);
        doNothing().when(loginLogRepository).deleteById(1L);

        loginLogService.deleteLoginLog(1L);

        verify(loginLogRepository).existsById(1L);
        verify(loginLogRepository).deleteById(1L);
    }

    @Test
    void testDeleteLoginLog_shouldThrowException_whenNotFound() {
        when(loginLogRepository.existsById(9999L)).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> loginLogService.deleteLoginLog(9999L));
        assertThat(exception.getMessage()).isEqualTo("Login log not found");
        verify(loginLogRepository).existsById(9999L);
        verify(loginLogRepository, never()).deleteById(anyLong());
    }

    // ========== clearAllLoginLogs() ==========

    @Test
    void testClearAllLoginLogs_shouldDeleteAllInBatch() {
        doNothing().when(loginLogRepository).deleteAllInBatch();

        loginLogService.clearAllLoginLogs();

        verify(loginLogRepository).deleteAllInBatch();
    }
}
