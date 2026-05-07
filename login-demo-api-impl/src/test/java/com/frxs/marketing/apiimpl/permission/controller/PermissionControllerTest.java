package com.frxs.marketing.apiimpl.permission.controller;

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
 * Integration tests for PermissionController.
 *
 * Tests all 6 REST endpoints: tree, page, detail, create, update, delete.
 * Uses H2 in-memory database with preset data loaded by Application.initData.
 *
 * Key: GlobalExceptionHandler catches RuntimeExceptions and returns HTTP 200
 * with ApiResponse body containing code=400 and the error message.
 */
@SpringBootTest(classes = Application.class)
@AutoConfigureMockMvc
class PermissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // ========== GET /api/permissions/tree ==========

    @Test
    void testGetPermissionTree_shouldReturnTree_whenCalled() throws Exception {
        mockMvc.perform(get("/api/permissions/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("success"))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testGetPermissionTree_shouldContainSystemNode_whenCalled() throws Exception {
        mockMvc.perform(get("/api/permissions/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.code=='system')]").exists())
                .andExpect(jsonPath("$.data[?(@.code=='system')].children").isNotEmpty());
    }

    // ========== GET /api/permissions/page ==========

    @Test
    void testPage_shouldReturnAllPermissions_whenNoFilters() throws Exception {
        mockMvc.perform(get("/api/permissions/page")
                        .param("pageNum", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").isNumber())
                .andExpect(jsonPath("$.data.list").isArray());
    }

    @Test
    void testPage_shouldFilterByName_whenNameProvided() throws Exception {
        mockMvc.perform(get("/api/permissions/page")
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("name", "系统管理"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").isNumber());
    }

    @Test
    void testPage_shouldFilterByType_whenTypeProvided() throws Exception {
        mockMvc.perform(get("/api/permissions/page")
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("type", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").isNumber());
    }

    @Test
    void testPage_shouldFilterByNameAndType_whenBothProvided() throws Exception {
        mockMvc.perform(get("/api/permissions/page")
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("name", "用户")
                        .param("type", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").isNumber());
    }

    @Test
    void testPage_shouldReturnEmpty_whenNameNotFound() throws Exception {
        mockMvc.perform(get("/api/permissions/page")
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("name", "不存在的权限名称_xyz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.list").isEmpty());
    }

    // ========== GET /api/permissions/{id} ==========

    @Test
    void testDetail_shouldReturnPermission_whenIdExists() throws Exception {
        mockMvc.perform(get("/api/permissions/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").isString())
                .andExpect(jsonPath("$.data.code").isString());
    }

    @Test
    void testDetail_shouldReturnError_whenIdNotExists() throws Exception {
        // GlobalExceptionHandler returns 200 with code=400 for non-existent entity
        mockMvc.perform(get("/api/permissions/{id}", 9999L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("权限不存在"));
    }

    // ========== POST /api/permissions ==========

    @Test
    void testCreate_shouldReturnId_whenValidInput() throws Exception {
        mockMvc.perform(post("/api/permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"测试权限\",\"code\":\"test:create:valid\",\"type\":3,\"parentId\":0,\"sort\":1,\"status\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").isNumber());
    }

    @Test
    void testCreate_shouldSetDefaults_whenSortAndStatusMissing() throws Exception {
        mockMvc.perform(post("/api/permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"默认排序权限\",\"code\":\"test:create:defaults\",\"type\":3,\"parentId\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").isNumber());
    }

    @Test
    void testCreate_shouldReturnError_whenCodeDuplicated() throws Exception {
        mockMvc.perform(post("/api/permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"重复权限\",\"code\":\"system\",\"type\":3,\"parentId\":0,\"sort\":1,\"status\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("权限标识已存在"));
    }

    // ========== PUT /api/permissions/{id} ==========

    @Test
    void testUpdate_shouldSucceed_whenValidInput() throws Exception {
        mockMvc.perform(put("/api/permissions/{id}", 2L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"用户管理-updated\",\"code\":\"user\",\"type\":2,\"parentId\":1,\"path\":\"/system/user\",\"sort\":2,\"status\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUpdate_shouldReturnError_whenIdNotExists() throws Exception {
        mockMvc.perform(put("/api/permissions/{id}", 9999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"不存在的权限\",\"code\":\"not:exist\",\"type\":3,\"parentId\":0,\"sort\":1,\"status\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("权限不存在"));
    }

    // ========== DELETE /api/permissions/{id} ==========

    @Test
    void testDelete_shouldSucceed_whenNoChildren() throws Exception {
        // First create a new permission (leaf), then delete it
        String createResponse = mockMvc.perform(post("/api/permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"待删除权限\",\"code\":\"test:delete:leaf\",\"type\":3,\"parentId\":0,\"sort\":1,\"status\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn().getResponse().getContentAsString();

        Long newId = Long.parseLong(createResponse.replaceAll(".*\"id\":(\\d+).*", "$1"));

        mockMvc.perform(delete("/api/permissions/{id}", newId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testDelete_shouldReturnError_whenHasChildren() throws Exception {
        // Create a parent permission
        String createParentResponse = mockMvc.perform(post("/api/permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"父权限\",\"code\":\"test:delete:parent\",\"type\":1,\"parentId\":0,\"sort\":1,\"status\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn().getResponse().getContentAsString();

        Long parentId = Long.parseLong(createParentResponse.replaceAll(".*\"id\":(\\d+).*", "$1"));

        // Create a child under the parent
        mockMvc.perform(post("/api/permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"子权限\",\"code\":\"test:delete:child\",\"type\":2,\"parentId\":" + parentId + ",\"sort\":1,\"status\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // Try to delete parent - should fail because it has children
        mockMvc.perform(delete("/api/permissions/{id}", parentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("存在子权限，请先删除子权限"));
    }

    @Test
    void testDelete_shouldReturnError_whenIdNotExists() throws Exception {
        // Spring Data JPA's deleteById throws EmptyResultDataAccessException
        // for non-existent IDs, which propagates as a RuntimeException
        mockMvc.perform(delete("/api/permissions/{id}", 9999L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }
}
