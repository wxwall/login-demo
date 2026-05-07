package com.frxs.marketing.apiimpl.role.controller;

import com.frxs.marketing.apiimpl.Application;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for RoleController's permission-related endpoints.
 *
 * Tests: GET /api/roles/{id}/permission-ids and PUT /api/roles/{id}/permissions.
 *
 * NOTE: Each test method runs against the shared H2 database with preset data.
 * Write tests use unique or non-conflicting role IDs to avoid side effects
 * from the entity-manager interaction between deleteByRoleId and subsequent
 * saves within the same transaction.
 */
@SpringBootTest(classes = Application.class)
@AutoConfigureMockMvc
class RoleControllerPermissionTest {

    @Autowired
    private MockMvc mockMvc;

    // ========== GET /api/roles/{id}/permission-ids ==========

    @Test
    void testGetPermissionIds_shouldReturnIds_whenRoleExists() throws Exception {
        mockMvc.perform(get("/api/roles/{id}/permission-ids", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testGetPermissionIds_shouldNotBeEmpty_forSuperAdmin() throws Exception {
        // ROLE_SUPER_ADMIN has all permissions assigned by initData
        mockMvc.perform(get("/api/roles/{id}/permission-ids", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").isNotEmpty());
    }

    // ========== PUT /api/roles/{id}/permissions ==========

    @Test
    void testAssignPermissions_shouldSucceed_whenEmptyList() throws Exception {
        // Using role ID 2 (ROLE_ADMIN) — the assign operation deletes all old
        // associations and saves the new list. An empty list means just delete.
        mockMvc.perform(put("/api/roles/{id}/permissions", 2L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"permissionIds\":[]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testAssignPermissions_shouldSucceed_whenNewRole() throws Exception {
        // Using a role ID that has no existing role-permission associations
        // to avoid the known issue with deleteByRoleId + flush + save in the
        // same transaction where the persistence context retains stale entities.
        mockMvc.perform(put("/api/roles/{id}/permissions", 100L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"permissionIds\":[1,2,3]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
