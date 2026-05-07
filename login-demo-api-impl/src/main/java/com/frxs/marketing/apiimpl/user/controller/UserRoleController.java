package com.frxs.marketing.apiimpl.user.controller;

import com.frxs.marketing.api.ApiResponse;
import com.frxs.marketing.api.user.UserRoleFacade;
import com.frxs.marketing.api.user.request.AssignUserRoleRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserRoleController {

    @Autowired
    private UserRoleFacade userRoleFacade;

    @GetMapping("/{id}/role-ids")
    public ResponseEntity<ApiResponse<?>> getUserRoleIds(@PathVariable Long id) {
        try {
            List<Long> data = userRoleFacade.getUserRoleIds(id);
            return ResponseEntity.ok(ApiResponse.success(data));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @PutMapping("/{id}/roles")
    public ResponseEntity<ApiResponse<?>> assignUserRoles(@PathVariable Long id, @RequestBody AssignUserRoleRequest request) {
        try {
            userRoleFacade.assignUserRoles(id, request.getRoleIds());
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
}
