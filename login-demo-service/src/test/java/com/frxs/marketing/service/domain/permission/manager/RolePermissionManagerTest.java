package com.frxs.marketing.service.domain.permission.manager;

import com.frxs.marketing.infrastructure.permission.entity.RolePermissionEntity;
import com.frxs.marketing.infrastructure.permission.repository.RolePermissionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Unit tests for RolePermissionManager.
 * All dependencies (RolePermissionRepository) are mocked.
 */
@ExtendWith(MockitoExtension.class)
class RolePermissionManagerTest {

    @Mock
    private RolePermissionRepository rolePermissionRepository;

    @InjectMocks
    private RolePermissionManager rolePermissionManager;

    @Captor
    private ArgumentCaptor<RolePermissionEntity> entityCaptor;

    // ========== getPermissionIdsByRoleId() ==========

    @Test
    void testGetPermissionIdsByRoleId_shouldReturnIds_whenRoleExists() {
        Long roleId = 1L;
        List<Long> expectedIds = Arrays.asList(10L, 20L, 30L);
        when(rolePermissionRepository.findPermissionIdsByRoleId(roleId)).thenReturn(expectedIds);

        List<Long> result = rolePermissionManager.getPermissionIdsByRoleId(roleId);

        assertThat(result).containsExactly(10L, 20L, 30L);
        verify(rolePermissionRepository).findPermissionIdsByRoleId(roleId);
    }

    @Test
    void testGetPermissionIdsByRoleId_shouldReturnEmpty_whenRoleHasNoPermissions() {
        Long roleId = 1L;
        when(rolePermissionRepository.findPermissionIdsByRoleId(roleId)).thenReturn(Collections.emptyList());

        List<Long> result = rolePermissionManager.getPermissionIdsByRoleId(roleId);

        assertThat(result).isEmpty();
        verify(rolePermissionRepository).findPermissionIdsByRoleId(roleId);
    }

    // ========== assignPermissions() ==========

    @Test
    void testAssignPermissions_shouldDeleteOldAndSaveNew() {
        Long roleId = 1L;
        List<Long> permissionIds = Arrays.asList(100L, 200L, 300L);

        rolePermissionManager.assignPermissions(roleId, permissionIds);

        // Verify delete and flush
        verify(rolePermissionRepository).deleteByRoleId(roleId);
        verify(rolePermissionRepository).flush();

        // Verify 3 save calls with correct roleId and permissionId
        verify(rolePermissionRepository, times(3)).save(entityCaptor.capture());

        List<RolePermissionEntity> savedEntities = entityCaptor.getAllValues();
        assertThat(savedEntities).hasSize(3);
        assertThat(savedEntities.get(0).getRoleId()).isEqualTo(roleId);
        assertThat(savedEntities.get(0).getPermissionId()).isEqualTo(100L);
        assertThat(savedEntities.get(1).getPermissionId()).isEqualTo(200L);
        assertThat(savedEntities.get(2).getPermissionId()).isEqualTo(300L);
    }

    @Test
    void testAssignPermissions_shouldDeleteButNotSave_whenPermissionIdsEmpty() {
        Long roleId = 1L;
        List<Long> permissionIds = Collections.emptyList();

        rolePermissionManager.assignPermissions(roleId, permissionIds);

        verify(rolePermissionRepository).deleteByRoleId(roleId);
        verify(rolePermissionRepository).flush();
        verify(rolePermissionRepository, never()).save(any(RolePermissionEntity.class));
    }

    @Test
    void testAssignPermissions_shouldDeleteAndSaveSingle_whenOnePermission() {
        Long roleId = 1L;
        List<Long> permissionIds = Collections.singletonList(99L);

        rolePermissionManager.assignPermissions(roleId, permissionIds);

        verify(rolePermissionRepository).deleteByRoleId(roleId);
        verify(rolePermissionRepository).flush();
        verify(rolePermissionRepository, times(1)).save(entityCaptor.capture());

        RolePermissionEntity saved = entityCaptor.getValue();
        assertThat(saved.getRoleId()).isEqualTo(1L);
        assertThat(saved.getPermissionId()).isEqualTo(99L);
    }
}
