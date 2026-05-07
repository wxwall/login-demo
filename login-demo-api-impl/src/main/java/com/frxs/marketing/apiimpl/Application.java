package com.frxs.marketing.apiimpl;

import com.frxs.marketing.infrastructure.permission.entity.PermissionEntity;
import com.frxs.marketing.infrastructure.permission.entity.RolePermissionEntity;
import com.frxs.marketing.infrastructure.permission.repository.PermissionRepository;
import com.frxs.marketing.infrastructure.permission.repository.RolePermissionRepository;
import com.frxs.marketing.infrastructure.role.entity.RoleEntity;
import com.frxs.marketing.infrastructure.role.repository.RoleRepository;
import com.frxs.marketing.infrastructure.user.entity.UserEntity;
import com.frxs.marketing.infrastructure.user.entity.UserRoleEntity;
import com.frxs.marketing.infrastructure.user.repository.UserRepository;
import com.frxs.marketing.infrastructure.user.repository.UserRoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@SpringBootApplication(scanBasePackages = "com.frxs.marketing")
@EntityScan(basePackages = "com.frxs.marketing.infrastructure")
@EnableJpaRepositories(basePackages = "com.frxs.marketing.infrastructure")
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, PasswordEncoder passwordEncoder,
                                      RoleRepository roleRepository, PermissionRepository permissionRepository,
                                      RolePermissionRepository rolePermissionRepository,
                                      UserRoleRepository userRoleRepository) {
        return args -> {
            // Initialize default admin user
            UserEntity adminUser = null;
            if (!userRepository.findByUsername("admin").isPresent()) {
                UserEntity admin = new UserEntity();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("123456"));
                admin.setNickname("Administrator");
                admin.setCreateTime(new Date());
                admin.setUpdateTime(new Date());
                adminUser = userRepository.save(admin);
                System.out.println("Initialized admin user: admin/123456");
            } else {
                adminUser = userRepository.findByUsername("admin").get();
            }

            // Initialize preset roles
            RoleEntity superAdminRole = null;
            RoleEntity adminRole = null;
            RoleEntity userRole = null;

            if (!roleRepository.findByCode("ROLE_SUPER_ADMIN").isPresent()) {
                superAdminRole = createRole(roleRepository, "超级管理员", "ROLE_SUPER_ADMIN", 1, 1, "拥有所有权限");
                adminRole = createRole(roleRepository, "管理员", "ROLE_ADMIN", 2, 1, "拥有大部分管理权限");
                userRole = createRole(roleRepository, "普通用户", "ROLE_USER", 3, 1, "仅有基础查看权限");
                System.out.println("Initialized preset roles");
            } else {
                superAdminRole = roleRepository.findByCode("ROLE_SUPER_ADMIN").get();
                adminRole = roleRepository.findByCode("ROLE_ADMIN").get();
                userRole = roleRepository.findByCode("ROLE_USER").get();
            }

            // Initialize preset permissions (idempotent — guarded by code)
            Map<String, PermissionEntity> permCodeMap = new HashMap<>();
            for (PermissionEntity p : permissionRepository.findAll()) {
                permCodeMap.put(p.getCode(), p);
            }

            Date now = new Date();
            boolean hasNewPermission = false;

            // Directory: 系统管理
            if (!permCodeMap.containsKey("system")) {
                permCodeMap.put("system", createPermission(permissionRepository, "系统管理", "system", 1, 0L,
                        "/system", "el-icon-setting", 1, 1, now));
                hasNewPermission = true;
            }

            // Menu: 用户管理
            if (!permCodeMap.containsKey("user")) {
                permCodeMap.put("user", createPermission(permissionRepository, "用户管理", "user", 2, permCodeMap.get("system").getId(),
                        "/system/user", "el-icon-user", 1, 1, now));
                hasNewPermission = true;
            }

            // Menu: 角色管理
            if (!permCodeMap.containsKey("role")) {
                permCodeMap.put("role", createPermission(permissionRepository, "角色管理", "role", 2, permCodeMap.get("system").getId(),
                        "/system/role", "el-icon-s-custom", 2, 1, now));
                hasNewPermission = true;
            }

            // Button: 用户管理下
            if (!permCodeMap.containsKey("user:view")) {
                createPermission(permissionRepository, "用户查询", "user:view", 3, permCodeMap.get("user").getId(),
                        null, null, 1, 1, now);
                hasNewPermission = true;
            }
            if (!permCodeMap.containsKey("user:create")) {
                createPermission(permissionRepository, "用户新增", "user:create", 3, permCodeMap.get("user").getId(),
                        null, null, 2, 1, now);
                hasNewPermission = true;
            }
            if (!permCodeMap.containsKey("user:edit")) {
                createPermission(permissionRepository, "用户编辑", "user:edit", 3, permCodeMap.get("user").getId(),
                        null, null, 3, 1, now);
                hasNewPermission = true;
            }
            if (!permCodeMap.containsKey("user:delete")) {
                createPermission(permissionRepository, "用户删除", "user:delete", 3, permCodeMap.get("user").getId(),
                        null, null, 4, 1, now);
                hasNewPermission = true;
            }

            // Button: 角色管理下
            if (!permCodeMap.containsKey("role:view")) {
                createPermission(permissionRepository, "角色查询", "role:view", 3, permCodeMap.get("role").getId(),
                        null, null, 1, 1, now);
                hasNewPermission = true;
            }
            if (!permCodeMap.containsKey("role:create")) {
                createPermission(permissionRepository, "角色新增", "role:create", 3, permCodeMap.get("role").getId(),
                        null, null, 2, 1, now);
                hasNewPermission = true;
            }
            if (!permCodeMap.containsKey("role:edit")) {
                createPermission(permissionRepository, "角色编辑", "role:edit", 3, permCodeMap.get("role").getId(),
                        null, null, 3, 1, now);
                hasNewPermission = true;
            }
            if (!permCodeMap.containsKey("role:delete")) {
                createPermission(permissionRepository, "角色删除", "role:delete", 3, permCodeMap.get("role").getId(),
                        null, null, 4, 1, now);
                hasNewPermission = true;
            }
            if (!permCodeMap.containsKey("role:assign-permission")) {
                createPermission(permissionRepository, "权限分配", "role:assign-permission", 3, permCodeMap.get("role").getId(),
                        null, null, 5, 1, now);
                hasNewPermission = true;
            }

            // Menu: 权限管理
            if (!permCodeMap.containsKey("permission")) {
                permCodeMap.put("permission", createPermission(permissionRepository, "权限管理", "permission", 2, permCodeMap.get("system").getId(),
                        "/system/permission", "el-icon-lock", 3, 1, now));
                hasNewPermission = true;
            }

            // Button: 权限管理下
            if (!permCodeMap.containsKey("permission:view")) {
                createPermission(permissionRepository, "权限查询", "permission:view", 3, permCodeMap.get("permission").getId(),
                        null, null, 1, 1, now);
                hasNewPermission = true;
            }
            if (!permCodeMap.containsKey("permission:create")) {
                createPermission(permissionRepository, "权限新增", "permission:create", 3, permCodeMap.get("permission").getId(),
                        null, null, 2, 1, now);
                hasNewPermission = true;
            }
            if (!permCodeMap.containsKey("permission:edit")) {
                createPermission(permissionRepository, "权限编辑", "permission:edit", 3, permCodeMap.get("permission").getId(),
                        null, null, 3, 1, now);
                hasNewPermission = true;
            }
            if (!permCodeMap.containsKey("permission:delete")) {
                createPermission(permissionRepository, "权限删除", "permission:delete", 3, permCodeMap.get("permission").getId(),
                        null, null, 4, 1, now);
                hasNewPermission = true;
            }

            // Button: 登录日志（在用户管理页面下）
            if (!permCodeMap.containsKey("user:login-log")) {
                createPermission(permissionRepository, "登录日志", "user:login-log", 3, permCodeMap.get("user").getId(),
                        "/system/login-log", null, 5, 1, now);
                hasNewPermission = true;
            }

            if (hasNewPermission) {
                System.out.println("Initialized preset permissions");
            }

            // Assign role-permission associations (idempotent — skipped if already assigned)
            if (rolePermissionRepository.findPermissionIdsByRoleId(superAdminRole.getId()).isEmpty()) {
                // Collect all permission code→id mapping
                Map<String, Long> permCodeIdMap = new HashMap<>();
                for (PermissionEntity p : permissionRepository.findAll()) {
                    permCodeIdMap.put(p.getCode(), p.getId());
                }

                // Super admin: all permissions
                for (PermissionEntity p : permissionRepository.findAll()) {
                    RolePermissionEntity rp = new RolePermissionEntity();
                    rp.setRoleId(superAdminRole.getId());
                    rp.setPermissionId(p.getId());
                    rolePermissionRepository.save(rp);
                }

                // Admin: all permissions except role:delete
                for (PermissionEntity p : permissionRepository.findAll()) {
                    if (!"role:delete".equals(p.getCode())) {
                        RolePermissionEntity rp = new RolePermissionEntity();
                        rp.setRoleId(adminRole.getId());
                        rp.setPermissionId(p.getId());
                        rolePermissionRepository.save(rp);
                    }
                }

                // Normal user: user:view, role:view only
                RolePermissionEntity rp1 = new RolePermissionEntity();
                rp1.setRoleId(userRole.getId());
                rp1.setPermissionId(permCodeIdMap.get("user:view"));
                rolePermissionRepository.save(rp1);

                RolePermissionEntity rp2 = new RolePermissionEntity();
                rp2.setRoleId(userRole.getId());
                rp2.setPermissionId(permCodeIdMap.get("role:view"));
                rolePermissionRepository.save(rp2);

                System.out.println("Initialized role-permission associations");
            }

            // Assign admin user to ROLE_SUPER_ADMIN (idempotent)
            if (userRoleRepository.findByUserId(adminUser.getId()).isEmpty()) {
                UserRoleEntity ur = new UserRoleEntity();
                ur.setUserId(adminUser.getId());
                ur.setRoleId(superAdminRole.getId());
                userRoleRepository.save(ur);
                System.out.println("Assigned admin user to ROLE_SUPER_ADMIN");
            }
        };
    }

    private RoleEntity createRole(RoleRepository roleRepository, String name, String code,
                                   Integer sort, Integer status, String remark) {
        RoleEntity role = new RoleEntity();
        role.setName(name);
        role.setCode(code);
        role.setSort(sort);
        role.setStatus(status);
        role.setRemark(remark);
        Date now = new Date();
        role.setCreateTime(now);
        role.setUpdateTime(now);
        return roleRepository.save(role);
    }

    private PermissionEntity createPermission(PermissionRepository permissionRepository, String name, String code,
                                                Integer type, Long parentId, String path, String icon,
                                                Integer sort, Integer status, Date now) {
        PermissionEntity perm = new PermissionEntity();
        perm.setName(name);
        perm.setCode(code);
        perm.setType(type);
        perm.setParentId(parentId);
        perm.setPath(path);
        perm.setIcon(icon);
        perm.setSort(sort);
        perm.setStatus(status);
        perm.setCreateTime(now);
        perm.setUpdateTime(now);
        return permissionRepository.save(perm);
    }
}
