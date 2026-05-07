package com.frxs.marketing.apiimpl.user.controller;

import com.frxs.marketing.api.ApiResponse;
import com.frxs.marketing.api.user.UserFacade;
import com.frxs.marketing.api.user.request.CreateUserRequest;
import com.frxs.marketing.api.user.request.UpdateUserRequest;
import com.frxs.marketing.api.user.response.CreateUserResponse;
import com.frxs.marketing.api.user.response.UserDetailResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/user")
public class UserManageController {

    @Autowired
    private UserFacade userFacade;

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createUser(@RequestBody CreateUserRequest request, HttpSession session) {
        try {
            Object sessionUser = session.getAttribute("user");
            if (sessionUser == null) {
                return ResponseEntity.ok(ApiResponse.error("Not logged in"));
            }
            CreateUserResponse data = userFacade.createUser(request);
            return ResponseEntity.ok(ApiResponse.success(data));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateUser(@PathVariable Long id, @RequestBody UpdateUserRequest request, HttpSession session) {
        try {
            Object sessionUser = session.getAttribute("user");
            if (sessionUser == null) {
                return ResponseEntity.ok(ApiResponse.error("Not logged in"));
            }
            userFacade.updateUser(id, request);
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getUserById(@PathVariable Long id, HttpSession session) {
        try {
            Object sessionUser = session.getAttribute("user");
            if (sessionUser == null) {
                return ResponseEntity.ok(ApiResponse.error("Not logged in"));
            }
            UserDetailResponse data = userFacade.getUserById(id);
            return ResponseEntity.ok(ApiResponse.success(data));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteUser(@PathVariable Long id, HttpSession session) {
        try {
            Object sessionUser = session.getAttribute("user");
            if (sessionUser == null) {
                return ResponseEntity.ok(ApiResponse.error("Not logged in"));
            }
            userFacade.deleteUser(id);
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
}
