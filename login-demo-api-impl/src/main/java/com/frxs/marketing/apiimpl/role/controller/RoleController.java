package com.frxs.marketing.apiimpl.role.controller;

import com.frxs.marketing.api.ApiResponse;
import com.frxs.marketing.api.permission.request.AssignPermissionRequest;
import com.frxs.marketing.api.role.RoleFacade;
import com.frxs.marketing.api.role.request.CreateRoleRequest;
import com.frxs.marketing.api.role.request.UpdateRoleRequest;
import com.frxs.marketing.api.role.request.UpdateRoleStatusRequest;
import com.frxs.marketing.api.role.response.CreateRoleResponse;
import com.frxs.marketing.api.role.response.RoleItem;
import com.frxs.marketing.api.role.response.RoleListPageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    @Autowired
    private RoleFacade roleFacade;

    @GetMapping("/page")
    public ResponseEntity<ApiResponse<?>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        try {
            RoleListPageResponse data = roleFacade.page(pageNum, pageSize, name, status);
            return ResponseEntity.ok(ApiResponse.success(data));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> detail(@PathVariable Long id) {
        try {
            RoleItem data = roleFacade.getById(id);
            return ResponseEntity.ok(ApiResponse.success(data));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> create(@RequestBody CreateRoleRequest request) {
        try {
            CreateRoleResponse data = roleFacade.create(request);
            return ResponseEntity.ok(ApiResponse.success(data));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> update(@PathVariable Long id, @RequestBody UpdateRoleRequest request) {
        try {
            roleFacade.update(id, request);
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Long id) {
        try {
            roleFacade.delete(id);
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<?>> updateStatus(@PathVariable Long id, @RequestBody UpdateRoleStatusRequest request) {
        try {
            roleFacade.updateStatus(id, request);
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @GetMapping("/{id}/permission-ids")
    public ResponseEntity<ApiResponse<?>> getPermissionIds(@PathVariable Long id) {
        try {
            List<Long> data = roleFacade.getRolePermissionIds(id);
            return ResponseEntity.ok(ApiResponse.success(data));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @PutMapping("/{id}/permissions")
    public ResponseEntity<ApiResponse<?>> assignPermissions(@PathVariable Long id, @RequestBody AssignPermissionRequest request) {
        try {
            roleFacade.assignRolePermissions(id, request.getPermissionIds());
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
}
