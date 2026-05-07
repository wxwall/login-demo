package com.frxs.marketing.apiimpl.user.controller;

import com.frxs.marketing.apiimpl.Application;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for LoginLogController.
 *
 * Tests 3 endpoints under /api/users/:
 *   - GET /api/users/login-logs (paginated query)
 *   - DELETE /api/users/login-log/{id} (delete single)
 *   - DELETE /api/users/login-logs (clear all)
 *
 * Authenticated tests use a session obtained by logging in via /api/user/login.
 * ApiResponse format: { code: 200/400, msg: "success"/error message, data: ... }
 */
@SpringBootTest(classes = Application.class)
@AutoConfigureMockMvc
class LoginLogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private MockHttpSession loggedInSession;

    @BeforeEach
    void setUp() throws Exception {
        // Login as admin and capture the session for authenticated requests
        loggedInSession = (MockHttpSession) mockMvc.perform(post("/api/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn().getRequest().getSession();
    }

    // ========== GET /api/users/login-logs ==========

    @Test
    void testPageQuery_shouldReturnLoginLogs_whenLoggedIn() throws Exception {
        mockMvc.perform(get("/api/users/login-logs")
                        .param("page", "1")
                        .param("size", "10")
                        .session(loggedInSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.items").isArray())
                .andExpect(jsonPath("$.data.total").isNumber())
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.size").value(10))
                .andExpect(jsonPath("$.data.totalPages").isNumber());
    }

    @Test
    void testPageQuery_shouldFilterByUsername() throws Exception {
        mockMvc.perform(get("/api/users/login-logs")
                        .param("page", "1")
                        .param("size", "10")
                        .param("username", "admin")
                        .session(loggedInSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.items").isArray());
    }

    @Test
    void testPageQuery_shouldReturnEmpty_whenUsernameNotFound() throws Exception {
        mockMvc.perform(get("/api/users/login-logs")
                        .param("page", "1")
                        .param("size", "10")
                        .param("username", "nonexistent_user_xyz")
                        .session(loggedInSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.items").isEmpty())
                .andExpect(jsonPath("$.data.total").value(0));
    }

    @Test
    void testPageQuery_shouldFilterByStatus() throws Exception {
        mockMvc.perform(get("/api/users/login-logs")
                        .param("page", "1")
                        .param("size", "10")
                        .param("status", "SUCCESS")
                        .session(loggedInSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.items").isArray());
    }

    @Test
    void testPageQuery_shouldReturnError_whenNotLoggedIn() throws Exception {
        mockMvc.perform(get("/api/users/login-logs")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("Not logged in"));
    }

    // ========== DELETE /api/users/login-log/{id} ==========

    @Test
    void testDelete_shouldSucceed_whenLogExists() throws Exception {
        mockMvc.perform(delete("/api/users/login-log/{id}", 1L)
                        .session(loggedInSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testDelete_shouldReturnError_whenLogNotExists() throws Exception {
        mockMvc.perform(delete("/api/users/login-log/{id}", 9999L)
                        .session(loggedInSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("Login log not found"));
    }

    @Test
    void testDelete_shouldReturnError_whenNotLoggedIn() throws Exception {
        mockMvc.perform(delete("/api/users/login-log/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("Not logged in"));
    }

    // ========== DELETE /api/users/login-logs ==========

    @Test
    void testClearAll_shouldSucceed_whenLoggedIn() throws Exception {
        mockMvc.perform(delete("/api/users/login-logs")
                        .session(loggedInSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testClearAll_shouldReturnError_whenNotLoggedIn() throws Exception {
        mockMvc.perform(delete("/api/users/login-logs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("Not logged in"));
    }
}
