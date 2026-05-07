package com.frxs.marketing.apiimpl.config;

import com.frxs.marketing.api.user.response.LoginResponse;
import com.frxs.marketing.service.service.UserPermissionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@Component
public class PermissionInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(PermissionInterceptor.class);

    @Autowired
    private UserPermissionService userPermissionService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequiresPermission annotation = handlerMethod.getMethodAnnotation(RequiresPermission.class);

        if (annotation == null) {
            return true;
        }

        String requiredPermission = annotation.value();

        HttpSession session = request.getSession(false);
        if (session == null) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(401);
            response.getWriter().write("{\"code\":401,\"msg\":\"Not logged in\",\"data\":null}");
            return false;
        }

        LoginResponse loginUser = (LoginResponse) session.getAttribute("user");
        if (loginUser == null) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(401);
            response.getWriter().write("{\"code\":401,\"msg\":\"Not logged in\",\"data\":null}");
            return false;
        }

        boolean hasPermission = userPermissionService.hasPermission(loginUser.getUsername(), requiredPermission);
        if (!hasPermission) {
            log.warn("User {} lacks permission: {}", loginUser.getUsername(), requiredPermission);
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(403);
            response.getWriter().write("{\"code\":403,\"msg\":\"无权限访问\",\"data\":null}");
            return false;
        }

        return true;
    }
}
