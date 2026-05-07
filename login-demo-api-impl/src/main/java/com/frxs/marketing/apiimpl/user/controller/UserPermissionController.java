package com.frxs.marketing.apiimpl.user.controller;

import com.frxs.marketing.api.ApiResponse;
import com.frxs.marketing.api.permission.response.PermissionNode;
import com.frxs.marketing.api.user.UserPermissionFacade;
import com.frxs.marketing.api.user.response.LoginResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserPermissionController {

    @Autowired
    private UserPermissionFacade userPermissionFacade;

    @GetMapping("/permissions")
    public ResponseEntity<ApiResponse<?>> getPermissions(HttpSession session) {
        try {
            LoginResponse sessionUser = (LoginResponse) session.getAttribute("user");
            if (sessionUser == null) {
                return ResponseEntity.ok(ApiResponse.error("Not logged in"));
            }
            List<String> data = userPermissionFacade.getCurrentUserPermissions(sessionUser.getUsername());
            return ResponseEntity.ok(ApiResponse.success(data));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @GetMapping("/menus")
    public ResponseEntity<ApiResponse<?>> getMenus(HttpSession session) {
        try {
            LoginResponse sessionUser = (LoginResponse) session.getAttribute("user");
            if (sessionUser == null) {
                return ResponseEntity.ok(ApiResponse.error("Not logged in"));
            }
            List<PermissionNode> data = userPermissionFacade.getCurrentUserMenus(sessionUser.getUsername());
            return ResponseEntity.ok(ApiResponse.success(data));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
}
