# 权限管理 - 任务跟踪

## 概述

实现权限管理模块的增删改查功能。在系统管理下新增「权限管理」菜单，提供权限的分页列表、详情查看、创建、编辑、删除功能。替换原有的「菜单管理」占位。

## 相关契约文档

- [权限 CRUD API 契约](../api-contracts/permission-crud.md)
- [用户权限功能（已有）](../api-contracts/user-permission.md) — 补充了预置权限数据
- [侧边栏菜单结构](../api-contracts/sidebar-menu.md) — 已替换为「权限管理」

## 任务列表

### 任务 1：后端开发 - 权限 CRUD 接口

- **负责人**：java-dev
- **状态**：`已完成`
- **说明**：
  - 实现 `permission-crud.md` 中定义的 5 个接口：
    1. `GET /api/permissions/page` — 分页列表（平铺展示，含 parentName 字段）
    2. `GET /api/permissions/{id}` — 权限详情
    3. `POST /api/permissions` — 创建权限
    4. `PUT /api/permissions/{id}` — 更新权限
    5. `DELETE /api/permissions/{id}` — 删除权限（有子节点时拒绝）
  - 参考 Role CRUD 的代码模式，照猫画虎
  - 在预置数据初始化器中补充 5 条权限管理相关的权限记录（permission 菜单 + 4 个按钮）
  - 无需修改基础设施代码（pom.xml、Application.java、WebMvcConfig 等）

### 任务 2：前端开发 - 权限管理页面

- **负责人**：vue-dev
- **状态**：`已完成`
- **说明**：
  - 创建 `SystemPermission.vue` 页面组件，包含：
    - 搜索区：按权限名称、类型筛选
    - 表格区：分页展示权限列表（平铺），显示父级名称
    - 操作列：编辑、删除按钮（受权限控制）
    - 新增/编辑对话框：表单包含 name, code, type(select), parentId(树形选择), path, icon, sort, status
    - 删除确认提示
  - 对接 `permission-crud.md` 中的 5 个接口
  - 路由配置：`/system/permission` -> `SystemPermission`
  - 菜单配置：在系统管理下添加「权限管理」菜单路径 `/system/permission`
  - 替换 sidebar-menu.md 中原来「菜单管理」的配置

### 任务 3：预置权限数据更新

- **负责人**：java-dev
- **状态**：`已完成`
- **说明**：
  - 在系统启动的数据初始化器中，新增 5 条权限记录：
    - `permission`（菜单类型, parentId=系统管理）
    - `permission:view`（按钮类型, parentId=权限管理）
    - `permission:create`（按钮类型, parentId=权限管理）
    - `permission:edit`（按钮类型, parentId=权限管理）
    - `permission:delete`（按钮类型, parentId=权限管理）
  - 超级管理员（ROLE_SUPER_ADMIN）默认关联所有权限，无需额外处理

### 任务 4：动态菜单接口更新

- **负责人**：java-dev
- **状态**：`已完成`
- **说明**：
  - 确保 `GET /api/user/menus` 接口返回的菜单树中包含「权限管理」菜单节点
  - 即在系统管理（id=1）的子节点中新增 id=23, name="权限管理", code="permission", type=2, path="/system/permission", icon="el-icon-lock", sort=3 的菜单项

## 进度总览

- 后端（任务 1 + 任务 3 + 任务 4）：✅ 已完成
- 前端（任务 2）：✅ 已完成

## 开发顺序建议

1. 先由 java-dev 完成后端接口（任务 1）+ 预置数据更新（任务 3）+ 动态菜单接口更新（任务 4）
2. 再由 vue-dev 完成前端页面（任务 2）
