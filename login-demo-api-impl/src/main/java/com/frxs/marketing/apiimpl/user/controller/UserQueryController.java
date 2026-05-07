package com.frxs.marketing.apiimpl.user.controller;

import com.frxs.marketing.api.ApiResponse;
import com.frxs.marketing.api.user.UserFacade;
import com.frxs.marketing.api.user.response.UserListPageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/api")
public class UserQueryController {

    @Autowired
    private UserFacade userFacade;

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<?>> listUsers(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            HttpSession session) {
        try {
            Object sessionUser = session.getAttribute("user");
            if (sessionUser == null) {
                return ResponseEntity.ok(ApiResponse.error("Not logged in"));
            }
            UserListPageResponse data = userFacade.pageQueryUsers(page, size, keyword);
            return ResponseEntity.ok(ApiResponse.success(data));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
}
