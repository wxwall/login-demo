package com.frxs.marketing.apiimpl.permission.controller;

import com.frxs.marketing.api.ApiResponse;
import com.frxs.marketing.api.permission.PermissionFacade;
import com.frxs.marketing.api.permission.request.CreatePermissionRequest;
import com.frxs.marketing.api.permission.request.UpdatePermissionRequest;
import com.frxs.marketing.api.permission.response.CreatePermissionResponse;
import com.frxs.marketing.api.permission.response.PermissionListPageResponse;
import com.frxs.marketing.api.permission.response.PermissionNode;
import com.frxs.marketing.api.permission.response.PermissionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permissions")
public class PermissionController {

    @Autowired
    private PermissionFacade permissionFacade;

    @GetMapping("/tree")
    public ResponseEntity<ApiResponse<?>> getPermissionTree() {
        try {
            List<PermissionNode> data = permissionFacade.getPermissionTree();
            return ResponseEntity.ok(ApiResponse.success(data));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @GetMapping("/page")
    public ResponseEntity<ApiResponse<?>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer type) {
        try {
            PermissionListPageResponse data = permissionFacade.page(pageNum, pageSize, name, type);
            return ResponseEntity.ok(ApiResponse.success(data));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> detail(@PathVariable Long id) {
        try {
            PermissionVO data = permissionFacade.getById(id);
            return ResponseEntity.ok(ApiResponse.success(data));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> create(@RequestBody CreatePermissionRequest request) {
        try {
            CreatePermissionResponse data = permissionFacade.create(request);
            return ResponseEntity.ok(ApiResponse.success(data));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> update(@PathVariable Long id, @RequestBody UpdatePermissionRequest request) {
        try {
            permissionFacade.update(id, request);
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Long id) {
        try {
            permissionFacade.delete(id);
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
}
