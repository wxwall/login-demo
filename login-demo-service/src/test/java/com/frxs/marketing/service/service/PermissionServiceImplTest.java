package com.frxs.marketing.service.service;

import com.frxs.marketing.service.domain.permission.domain.PermissionDomain;
import com.frxs.marketing.service.domain.permission.manager.PermissionManager;
import com.frxs.marketing.service.domain.permission.manager.RolePermissionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PermissionServiceImpl.
 * All dependencies (PermissionManager, RolePermissionManager) are mocked.
 */
@ExtendWith(MockitoExtension.class)
class PermissionServiceImplTest {

    @Mock
    private PermissionManager permissionManager;

    @Mock
    private RolePermissionManager rolePermissionManager;

    @InjectMocks
    private PermissionServiceImpl permissionService;

    private PermissionDomain testDomain;

    @BeforeEach
    void setUp() {
        testDomain = new PermissionDomain();
        testDomain.setId(1L);
        testDomain.setName("测试权限");
        testDomain.setCode("test:perm");
        testDomain.setType(3);
        testDomain.setParentId(0L);
        testDomain.setSort(1);
        testDomain.setStatus(1);
        testDomain.setCreateTime(new Date());
        testDomain.setUpdateTime(new Date());
    }

    // ========== getPermissionTree() ==========

    @Test
    void testGetPermissionTree_shouldReturnTreeFromManager() {
        List<PermissionDomain> expectedList = Collections.singletonList(testDomain);
        when(permissionManager.findAllAsTree()).thenReturn(expectedList);

        List<PermissionDomain> result = permissionService.getPermissionTree();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCode()).isEqualTo("test:perm");
        verify(permissionManager).findAllAsTree();
    }

    @Test
    void testGetPermissionTree_shouldReturnEmptyList_whenNoPermissions() {
        when(permissionManager.findAllAsTree()).thenReturn(Collections.emptyList());

        List<PermissionDomain> result = permissionService.getPermissionTree();

        assertThat(result).isEmpty();
        verify(permissionManager).findAllAsTree();
    }

    // ========== getRolePermissionIds() ==========

    @Test
    void testGetRolePermissionIds_shouldReturnIds_whenRoleExists() {
        List<Long> expectedIds = Arrays.asList(1L, 2L, 3L);
        when(rolePermissionManager.getPermissionIdsByRoleId(1L)).thenReturn(expectedIds);

        List<Long> result = permissionService.getRolePermissionIds(1L);

        assertThat(result).containsExactly(1L, 2L, 3L);
        verify(rolePermissionManager).getPermissionIdsByRoleId(1L);
    }

    @Test
    void testGetRolePermissionIds_shouldReturnEmpty_whenRoleHasNoPermissions() {
        when(rolePermissionManager.getPermissionIdsByRoleId(1L)).thenReturn(Collections.emptyList());

        List<Long> result = permissionService.getRolePermissionIds(1L);

        assertThat(result).isEmpty();
        verify(rolePermissionManager).getPermissionIdsByRoleId(1L);
    }

    // ========== assignRolePermissions() ==========

    @Test
    void testAssignRolePermissions_shouldDelegateToManager() {
        List<Long> permissionIds = Arrays.asList(1L, 2L, 3L);

        permissionService.assignRolePermissions(1L, permissionIds);

        verify(rolePermissionManager).assignPermissions(1L, permissionIds);
    }

    // ========== page() ==========

    @Test
    void testPage_shouldReturnPageFromManager() {
        Page<PermissionDomain> page = new PageImpl<>(Collections.singletonList(testDomain));
        when(permissionManager.findPage(1, 10, "test", 3)).thenReturn(page);

        Page<PermissionDomain> result = permissionService.page(1, 10, "test", 3);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getCode()).isEqualTo("test:perm");
        verify(permissionManager).findPage(1, 10, "test", 3);
    }

    @Test
    void testPage_shouldPassDefaultParamsCorrectly() {
        Page<PermissionDomain> emptyPage = new PageImpl<>(Collections.emptyList());
        when(permissionManager.findPage(anyInt(), anyInt(), isNull(), isNull())).thenReturn(emptyPage);

        permissionService.page(1, 10, null, null);

        verify(permissionManager).findPage(1, 10, null, null);
    }

    // ========== getById() ==========

    @Test
    void testGetById_shouldReturnDomain_whenFound() {
        when(permissionManager.findById(1L)).thenReturn(testDomain);

        PermissionDomain result = permissionService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("测试权限");
        verify(permissionManager).findById(1L);
    }

    @Test
    void testGetById_shouldThrowException_whenNotFound() {
        when(permissionManager.findById(9999L)).thenThrow(new RuntimeException("权限不存在"));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> permissionService.getById(9999L));
        assertThat(exception.getMessage()).isEqualTo("权限不存在");
        verify(permissionManager).findById(9999L);
    }

    // ========== create() ==========

    @Test
    void testCreate_shouldSucceed_whenCodeIsUnique() {
        PermissionDomain input = new PermissionDomain();
        input.setName("新建权限");
        input.setCode("new:perm");
        input.setType(3);
        input.setParentId(0L);

        PermissionDomain saved = new PermissionDomain();
        saved.setId(100L);
        saved.setName("新建权限");
        saved.setCode("new:perm");
        saved.setType(3);
        saved.setParentId(0L);
        saved.setSort(0);
        saved.setStatus(1);

        when(permissionManager.existsByCode("new:perm")).thenReturn(false);
        when(permissionManager.save(any(PermissionDomain.class))).thenReturn(saved);

        PermissionDomain result = permissionService.create(input);

        assertThat(result.getId()).isEqualTo(100L);
        assertThat(result.getSort()).isEqualTo(0);
        assertThat(result.getStatus()).isEqualTo(1);
        verify(permissionManager).existsByCode("new:perm");
        verify(permissionManager).save(any(PermissionDomain.class));
    }

    @Test
    void testCreate_shouldKeepSortAndStatus_whenProvided() {
        PermissionDomain input = new PermissionDomain();
        input.setName("带排序权限");
        input.setCode("ordered:perm");
        input.setType(3);
        input.setParentId(0L);
        input.setSort(5);
        input.setStatus(0);

        PermissionDomain saved = new PermissionDomain();
        saved.setId(101L);
        saved.setName("带排序权限");
        saved.setCode("ordered:perm");
        saved.setType(3);
        saved.setParentId(0L);
        saved.setSort(5);
        saved.setStatus(0);

        when(permissionManager.existsByCode("ordered:perm")).thenReturn(false);
        when(permissionManager.save(any(PermissionDomain.class))).thenReturn(saved);

        PermissionDomain result = permissionService.create(input);

        assertThat(result.getSort()).isEqualTo(5);
        assertThat(result.getStatus()).isEqualTo(0);
        verify(permissionManager).existsByCode("ordered:perm");
    }

    @Test
    void testCreate_shouldThrowException_whenCodeDuplicated() {
        PermissionDomain input = new PermissionDomain();
        input.setCode("system");
        input.setName("重复标识");

        when(permissionManager.existsByCode("system")).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> permissionService.create(input));
        assertThat(exception.getMessage()).isEqualTo("权限标识已存在");
        verify(permissionManager).existsByCode("system");
        verify(permissionManager, never()).save(any());
    }

    // ========== update() ==========

    @Test
    void testUpdate_shouldModifyAndSaveExisting_whenValidInput() {
        PermissionDomain existing = new PermissionDomain();
        existing.setId(1L);
        existing.setName("old-name");
        existing.setCode("old:code");
        existing.setType(1);
        existing.setParentId(0L);
        existing.setPath("/old");
        existing.setIcon("old-icon");
        existing.setSort(1);
        existing.setStatus(1);

        PermissionDomain update = new PermissionDomain();
        update.setName("new-name");
        update.setCode("new:code");
        update.setType(2);
        update.setParentId(1L);
        update.setPath("/new");
        update.setIcon("new-icon");
        update.setSort(2);
        update.setStatus(0);

        when(permissionManager.findById(1L)).thenReturn(existing);
        when(permissionManager.save(any(PermissionDomain.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PermissionDomain result = permissionService.update(1L, update);

        assertThat(result.getName()).isEqualTo("new-name");
        assertThat(result.getCode()).isEqualTo("new:code");
        assertThat(result.getType()).isEqualTo(2);
        assertThat(result.getParentId()).isEqualTo(1L);
        assertThat(result.getPath()).isEqualTo("/new");
        assertThat(result.getIcon()).isEqualTo("new-icon");
        assertThat(result.getSort()).isEqualTo(2);
        assertThat(result.getStatus()).isEqualTo(0);
        verify(permissionManager).findById(1L);
        verify(permissionManager).save(existing);
    }

    @Test
    void testUpdate_shouldThrowException_whenIdNotExists() {
        PermissionDomain update = new PermissionDomain();
        update.setName("不存在");

        when(permissionManager.findById(9999L)).thenThrow(new RuntimeException("权限不存在"));

        assertThrows(RuntimeException.class, () -> permissionService.update(9999L, update));
        verify(permissionManager).findById(9999L);
        verify(permissionManager, never()).save(any());
    }

    // ========== delete() ==========

    @Test
    void testDelete_shouldSucceed_whenNoChildren() {
        when(permissionManager.findByParentId(1L)).thenReturn(Collections.emptyList());
        doNothing().when(permissionManager).deleteById(1L);

        permissionService.delete(1L);

        verify(permissionManager).findByParentId(1L);
        verify(permissionManager).deleteById(1L);
    }

    @Test
    void testDelete_shouldThrowException_whenHasChildren() {
        PermissionDomain child = new PermissionDomain();
        child.setId(2L);
        child.setName("子权限");
        child.setParentId(1L);

        when(permissionManager.findByParentId(1L)).thenReturn(Collections.singletonList(child));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> permissionService.delete(1L));
        assertThat(exception.getMessage()).isEqualTo("存在子权限，请先删除子权限");
        verify(permissionManager).findByParentId(1L);
        verify(permissionManager, never()).deleteById(anyLong());
    }

    @Test
    void testDelete_shouldThrowException_whenIdNotExists() {
        when(permissionManager.findByParentId(9999L)).thenReturn(Collections.emptyList());
        doThrow(new RuntimeException("权限不存在")).when(permissionManager).deleteById(9999L);

        assertThrows(RuntimeException.class, () -> permissionService.delete(9999L));
        verify(permissionManager).findByParentId(9999L);
        verify(permissionManager).deleteById(9999L);
    }
}
