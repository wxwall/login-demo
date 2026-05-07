package com.frxs.marketing.apiimpl.user.controller;

import com.frxs.marketing.api.ApiResponse;
import com.frxs.marketing.api.user.LoginLogFacade;
import com.frxs.marketing.api.user.UserFacade;
import com.frxs.marketing.api.user.request.LoginRequest;
import com.frxs.marketing.api.user.response.LoginResponse;
import com.frxs.marketing.api.user.response.UserCurrentResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/user")
public class LoginController {

    @Autowired
    private UserFacade userFacade;

    @Autowired
    private LoginLogFacade loginLogFacade;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@RequestBody LoginRequest request, HttpSession session, HttpServletRequest httpRequest) {
        String ip = getClientIp(httpRequest);
        try {
            LoginResponse response = userFacade.login(request);
            session.setAttribute("user", response);
            loginLogFacade.recordLoginLog(request.getUsername(), ip, "SUCCESS", null);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            loginLogFacade.recordLoginLog(request.getUsername(), ip, "FAIL", e.getMessage());
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    @GetMapping("/current")
    public ResponseEntity<ApiResponse<?>> current(HttpSession session) {
        try {
            LoginResponse sessionUser = (LoginResponse) session.getAttribute("user");
            if (sessionUser == null) {
                return ResponseEntity.ok(ApiResponse.error("Not logged in"));
            }
            UserCurrentResponse userDetail = userFacade.getCurrentUserDetail(sessionUser.getUsername());
            return ResponseEntity.ok(ApiResponse.success(userDetail));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<?>> logout(HttpSession session) {
        try {
            session.invalidate();
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
}
