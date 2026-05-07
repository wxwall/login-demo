# 用户权限功能 - API 契约

## 概述

基于 RBAC（Role-Based Access Control）模型实现用户权限管理，支持**角色管理**、**权限管理**、**角色-权限分配**、**用户-角色分配**、**前端权限验证**五大功能模块。

### RBAC 数据模型

```
用户 (User) ──── 用户角色关联 ──── 角色 (Role) ──── 角色权限关联 ──── 权限 (Permission)
```

### 预置角色

| 角色 | 编码 | 说明 |
|------|------|------|
| 超级管理员 | ROLE_SUPER_ADMIN | 拥有所有权限，不可删除 |
| 管理员 | ROLE_ADMIN | 拥有大部分管理权限 |
| 普通用户 | ROLE_USER | 仅有基础查看权限 |

---

## 接口列表

### 1. 角色分页列表

**路径**：`GET /api/roles/page`
**说明**：分页查询角色列表，支持名称模糊搜索

#### 请求参数（Query）

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| pageNum | Integer | 否 | 页码，默认 1 |
| pageSize | Integer | 否 | 每页条数，默认 10 |
| name | String | 否 | 角色名称（模糊搜索） |
| status | Integer | 否 | 状态筛选（0=禁用，1=启用） |

#### 响应参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| code | Integer | 是 | 状态码，200 成功 |
| msg | String | 是 | 描述信息 |
| data | Object | 是 | 响应数据 |
| data.total | Long | 是 | 总记录数 |
| data.list | Role[] | 是 | 角色列表 |

**Role 数据结构**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 角色 ID |
| name | String | 是 | 角色名称 |
| code | String | 是 | 角色编码，如 ROLE_ADMIN |
| status | Integer | 是 | 状态：0=禁用，1=启用 |
| sort | Integer | 是 | 排序号 |
| remark | String | 否 | 备注 |
| createTime | String | 是 | 创建时间 (yyyy-MM-dd HH:mm:ss) |
| updateTime | String | 是 | 更新时间 |

**响应示例**：
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "total": 3,
    "list": [
      {
        "id": 1,
        "name": "超级管理员",
        "code": "ROLE_SUPER_ADMIN",
        "status": 1,
        "sort": 1,
        "remark": "拥有所有权限",
        "createTime": "2026-05-01 10:00:00",
        "updateTime": "2026-05-01 10:00:00"
      }
    ]
  }
}
```

---

### 2. 角色详情

**路径**：`GET /api/roles/{id}`
**说明**：获取单个角色详细信息

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 角色 ID |

#### 响应参数

同 Role 数据结构。

---

### 3. 创建角色

**路径**：`POST /api/roles`
**说明**：新增角色

#### 请求参数（Body JSON）

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| name | String | 是 | 角色名称，1-20 字符 |
| code | String | 是 | 角色编码，格式 `ROLE_` + 大写英文，唯一 |
| status | Integer | 是 | 状态：0=禁用，1=启用 |
| sort | Integer | 否 | 排序号，默认 0 |
| remark | String | 否 | 备注，最多 200 字符 |

**请求示例**：
```json
{
  "name": "审计员",
  "code": "ROLE_AUDITOR",
  "status": 1,
  "sort": 4,
  "remark": "审计角色，仅拥有查看权限"
}
```

**响应示例**：
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "id": 5
  }
}
```

---

### 4. 更新角色

**路径**：`PUT /api/roles/{id}`
**说明**：修改角色信息

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 角色 ID |

#### 请求参数（Body JSON）

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| name | String | 是 | 角色名称 |
| status | Integer | 是 | 状态 |
| sort | Integer | 否 | 排序号 |
| remark | String | 否 | 备注 |

> **注意**：角色编码 `code` 创建后不可修改。

---

### 5. 删除角色

**路径**：`DELETE /api/roles/{id}`
**说明**：删除角色（预置角色不可删除）

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 角色 ID |

#### 错误响应

```json
{
  "code": 400,
  "msg": "预置角色不可删除"
}
```

---

### 6. 修改角色状态

**路径**：`PUT /api/roles/{id}/status`
**说明**：启用或禁用角色（预置角色「超级管理员」不可禁用）

#### 请求参数（Body JSON）

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| status | Integer | 是 | 0=禁用，1=启用 |

---

### 7. 获取权限树

**路径**：`GET /api/permissions/tree`
**说明**：获取所有权限列表，以树形结构返回（按 sort 排序）

#### 响应参数

**PermissionNode 数据结构**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 权限 ID |
| name | String | 是 | 权限显示名称 |
| code | String | 是 | 权限标识，如 `user:create` |
| type | Integer | 是 | 权限类型：1=目录，2=菜单，3=按钮 |
| parentId | Long | 是 | 父级 ID，顶级为 0 |
| path | String | 否 | 路由路径（菜单类型时必填） |
| icon | String | 否 | 图标（目录/菜单类型） |
| sort | Integer | 是 | 排序号 |
| status | Integer | 是 | 状态：0=禁用，1=启用 |
| children | PermissionNode[] | 是 | 子权限列表 |

**响应示例**：
```json
{
  "code": 200,
  "msg": "success",
  "data": [
    {
      "id": 1,
      "name": "系统管理",
      "code": "system",
      "type": 1,
      "parentId": 0,
      "path": "/system",
      "icon": "el-icon-setting",
      "sort": 1,
      "status": 1,
      "children": [
        {
          "id": 11,
          "name": "用户管理",
          "code": "user",
          "type": 2,
          "parentId": 1,
          "path": "/system/user",
          "icon": "el-icon-user",
          "sort": 1,
          "status": 1,
          "children": [
            {
              "id": 111,
              "name": "用户新增",
              "code": "user:create",
              "type": 3,
              "parentId": 11,
              "path": null,
              "icon": null,
              "sort": 1,
              "status": 1,
              "children": []
            },
            {
              "id": 112,
              "name": "用户编辑",
              "code": "user:edit",
              "type": 3,
              "parentId": 11,
              "path": null,
              "icon": null,
              "sort": 2,
              "status": 1,
              "children": []
            },
            {
              "id": 113,
              "name": "用户删除",
              "code": "user:delete",
              "type": 3,
              "parentId": 11,
              "path": null,
              "icon": null,
              "sort": 3,
              "status": 1,
              "children": []
            },
            {
              "id": 114,
              "name": "用户查询",
              "code": "user:view",
              "type": 3,
              "parentId": 11,
              "path": null,
              "icon": null,
              "sort": 4,
              "status": 1,
              "children": []
            }
          ]
        },
        {
          "id": 12,
          "name": "角色管理",
          "code": "role",
          "type": 2,
          "parentId": 1,
          "path": "/system/role",
          "icon": "el-icon-s-custom",
          "sort": 2,
          "status": 1,
          "children": [
            {
              "id": 121,
              "name": "角色新增",
              "code": "role:create",
              "type": 3,
              "parentId": 12,
              "sort": 1,
              "status": 1,
              "children": []
            },
            {
              "id": 122,
              "name": "角色编辑",
              "code": "role:edit",
              "type": 3,
              "parentId": 12,
              "sort": 2,
              "status": 1,
              "children": []
            },
            {
              "id": 123,
              "name": "角色删除",
              "code": "role:delete",
              "type": 3,
              "parentId": 12,
              "sort": 3,
              "status": 1,
              "children": []
            },
            {
              "id": 124,
              "name": "权限分配",
              "code": "role:assign-permission",
              "type": 3,
              "parentId": 12,
              "sort": 4,
              "status": 1,
              "children": []
            }
          ]
        },
        {
          "id": 23,
          "name": "权限管理",
          "code": "permission",
          "type": 2,
          "parentId": 1,
          "path": "/system/permission",
          "icon": "el-icon-lock",
          "sort": 3,
          "status": 1,
          "children": [
            {
              "id": 231,
              "name": "权限查询",
              "code": "permission:view",
              "type": 3,
              "parentId": 23,
              "sort": 1,
              "status": 1,
              "children": []
            },
            {
              "id": 232,
              "name": "权限新增",
              "code": "permission:create",
              "type": 3,
              "parentId": 23,
              "sort": 2,
              "status": 1,
              "children": []
            },
            {
              "id": 233,
              "name": "权限编辑",
              "code": "permission:edit",
              "type": 3,
              "parentId": 23,
              "sort": 3,
              "status": 1,
              "children": []
            },
            {
              "id": 234,
              "name": "权限删除",
              "code": "permission:delete",
              "type": 3,
              "parentId": 23,
              "sort": 4,
              "status": 1,
              "children": []
            }
          ]
        }
      ]
    }
  ]
}
```

---

### 8. 获取角色的权限 ID 列表

**路径**：`GET /api/roles/{id}/permission-ids`
**说明**：获取指定角色已关联的权限 ID 集合

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 角色 ID |

**响应示例**：
```json
{
  "code": 200,
  "msg": "success",
  "data": [1, 11, 111, 112, 114, 12]
}
```

---

### 9. 分配角色权限

**路径**：`PUT /api/roles/{id}/permissions`
**说明**：为角色分配权限（全量覆盖，前端传完整的权限 ID 数组）

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 角色 ID |

#### 请求参数（Body JSON）

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| permissionIds | Long[] | 是 | 权限 ID 数组 |

**请求示例**：
```json
{
  "permissionIds": [1, 11, 111, 112, 114, 12, 124]
}
```

---

### 10. 获取用户的角色 ID 列表

**路径**：`GET /api/users/{id}/role-ids`
**说明**：获取指定用户已关联的角色 ID 集合

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 用户 ID |

**响应示例**：
```json
{
  "code": 200,
  "msg": "success",
  "data": [1, 2]
}
```

---

### 11. 分配用户角色

**路径**：`PUT /api/users/{id}/roles`
**说明**：为用户分配角色（全量覆盖）

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 用户 ID |

#### 请求参数（Body JSON）

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| roleIds | Long[] | 是 | 角色 ID 数组 |

**请求示例**：
```json
{
  "roleIds": [2, 3]
}
```

---

### 12. 获取当前用户权限标识

**路径**：`GET /api/user/permissions`
**说明**：获取当前登录用户拥有的所有权限标识（code）列表，前端用于按钮级权限控制

#### 响应参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| code | Integer | 是 | 状态码 |
| msg | String | 是 | 描述信息 |
| data | String[] | 是 | 权限标识数组 |

**响应示例**：
```json
{
  "code": 200,
  "msg": "success",
  "data": ["user:view", "user:create", "user:edit", "role:view"]
}
```

---

### 13. 获取当前用户可见菜单

**路径**：`GET /api/user/menus`
**说明**：根据当前用户的权限，返回可见的菜单树（仅包含 type=1 目录 和 type=2 菜单 的节点，不含按钮）。前端渲染侧边栏时，以此接口返回数据为准。

#### 响应参数

返回树形结构，数据结构同 PermissionNode（仅 type=1 和 type=2 的节点）。

**响应示例**：
```json
{
  "code": 200,
  "msg": "success",
  "data": [
    {
      "id": 1,
      "name": "系统管理",
      "code": "system",
      "type": 1,
      "parentId": 0,
      "path": "/system",
      "icon": "el-icon-setting",
      "sort": 1,
      "status": 1,
      "children": [
        {
          "id": 11,
          "name": "用户管理",
          "code": "user",
          "type": 2,
          "parentId": 1,
          "path": "/system/user",
          "icon": "el-icon-user",
          "sort": 1,
          "status": 1,
          "children": []
        },
        {
          "id": 12,
          "name": "角色管理",
          "code": "role",
          "type": 2,
          "parentId": 1,
          "path": "/system/role",
          "icon": "el-icon-s-custom",
          "sort": 2,
          "status": 1,
          "children": []
        },
        {
          "id": 23,
          "name": "权限管理",
          "code": "permission",
          "type": 2,
          "parentId": 1,
          "path": "/system/permission",
          "icon": "el-icon-lock",
          "sort": 3,
          "status": 1,
          "children": []
        }
      ]
    }
  ]
}
```

---

## 权限数据预置

系统启动时需预置以下权限数据：

### 权限标识定义

| 模块 | 权限标识 | 类型 | 说明 |
|------|----------|------|------|
| 用户管理 | user | 菜单 | 用户管理菜单 |
| 用户查询 | user:view | 按钮 | 查看用户列表/详情 |
| 用户新增 | user:create | 按钮 | 创建用户 |
| 用户编辑 | user:edit | 按钮 | 编辑用户 |
| 用户删除 | user:delete | 按钮 | 删除用户 |
| 角色管理 | role | 菜单 | 角色管理菜单 |
| 角色查询 | role:view | 按钮 | 查看角色列表/详情 |
| 角色新增 | role:create | 按钮 | 创建角色 |
| 角色编辑 | role:edit | 按钮 | 编辑角色 |
| 角色删除 | role:delete | 按钮 | 删除角色 |
| 权限分配 | role:assign-permission | 按钮 | 为角色分配权限 |
| 权限管理 | permission | 菜单 | 权限管理菜单 |
| 权限查询 | permission:view | 按钮 | 查看权限列表/详情 |
| 权限新增 | permission:create | 按钮 | 创建权限 |
| 权限编辑 | permission:edit | 按钮 | 编辑权限 |
| 权限删除 | permission:delete | 按钮 | 删除权限 |

### 预置角色-权限关联

| 角色 | 关联权限 |
|------|----------|
| 超级管理员 | 所有权限 |
| 管理员 | 所有权限除「角色删除」|
| 普通用户 | user:view, role:view |

---

## 前端菜单入口调整

基于已有侧边栏契约（`sidebar-menu.md`），**无需新增菜单项**，现有菜单结构已覆盖：

```text
系统管理（/system）
├── 用户管理（/system/user）          ← 已有，增加角色分配功能
├── 角色管理（/system/role）          ← 已有，实现角色 CRUD + 权限分配
└── 权限管理（/system/permission）    ← 新增，实现权限 CRUD
```

### 改动点

1. **侧边栏数据源变更**：原方案为前端硬编码（方案A），现改为从 `GET /api/user/menus` 接口动态获取。前端根据返回的菜单树动态渲染侧边栏。
2. **用户编辑页增强**：在已有用户创建/编辑页面中，增加「分配角色」的复选框或多选组件。
3. **角色管理页面**：实现角色 CRUD 表格 + 「分配权限」的树形权限选择对话框。
4. **新增权限管理页面**：在系统管理下新增「权限管理」菜单，实现权限的增删改查功能。原有「菜单管理」占位替换为此功能，详情见 `permission-crud.md`。
