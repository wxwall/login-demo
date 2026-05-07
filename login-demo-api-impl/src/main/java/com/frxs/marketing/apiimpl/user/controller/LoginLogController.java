package com.frxs.marketing.apiimpl.user.controller;

import com.frxs.marketing.api.ApiResponse;
import com.frxs.marketing.api.user.LoginLogFacade;
import com.frxs.marketing.api.user.response.LoginLogPageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/users")
public class LoginLogController {

    @Autowired
    private LoginLogFacade loginLogFacade;

    @GetMapping("/login-logs")
    public ResponseEntity<ApiResponse<?>> pageQuery(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            HttpSession session) {
        try {
            Object sessionUser = session.getAttribute("user");
            if (sessionUser == null) {
                return ResponseEntity.ok(ApiResponse.error("Not logged in"));
            }
            LoginLogPageResponse data = loginLogFacade.pageQueryLoginLogs(page, size, username, status, startTime, endTime);
            return ResponseEntity.ok(ApiResponse.success(data));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @DeleteMapping("/login-log/{id}")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Long id, HttpSession session) {
        try {
            Object sessionUser = session.getAttribute("user");
            if (sessionUser == null) {
                return ResponseEntity.ok(ApiResponse.error("Not logged in"));
            }
            loginLogFacade.deleteLoginLog(id);
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @DeleteMapping("/login-logs")
    public ResponseEntity<ApiResponse<?>> clearAll(HttpSession session) {
        try {
            Object sessionUser = session.getAttribute("user");
            if (sessionUser == null) {
                return ResponseEntity.ok(ApiResponse.error("Not logged in"));
            }
            loginLogFacade.clearAllLoginLogs();
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
}
