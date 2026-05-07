# 权限管理 - API 契约

## 概述

提供对权限（Permission）实体的增删改查功能。权限是 RBAC 模型中的核心资源，包括目录、菜单、按钮三种类型。本模块与 `user-permission.md` 中定义的权限树（`GET /api/permissions/tree`）配合使用，形成完整的权限管理能力。

**注意**：本功能新增的前端菜单入口「权限管理」将替换 `sidebar-menu.md` 中原有的「菜单管理」占位。详见下文「前端菜单入口设计」章节。

---

## 接口列表

### 1. 权限分页列表

**路径**：`GET /api/permissions/page`
**说明**：分页查询权限列表，以平铺表格形式展示，支持按权限名称和类型筛选

#### 请求参数（Query）

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| pageNum | Integer | 否 | 页码，默认 1 |
| pageSize | Integer | 否 | 每页条数，默认 10 |
| name | String | 否 | 权限名称（模糊搜索） |
| type | Integer | 否 | 权限类型筛选：1=目录，2=菜单，3=按钮 |

#### 响应参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| code | Integer | 是 | 状态码，200 成功 |
| msg | String | 是 | 描述信息 |
| data | Object | 是 | 响应数据 |
| data.total | Long | 是 | 总记录数 |
| data.list | PermissionVO[] | 是 | 权限列表（平铺，非树形） |

**PermissionVO 数据结构**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 权限 ID |
| name | String | 是 | 权限显示名称 |
| code | String | 是 | 权限标识，如 `permission:create` |
| type | Integer | 是 | 权限类型：1=目录，2=菜单，3=按钮 |
| parentId | Long | 是 | 父级 ID，顶级为 0 |
| path | String | 否 | 路由路径（菜单类型时必填） |
| icon | String | 否 | 图标（目录/菜单类型） |
| sort | Integer | 是 | 排序号 |
| status | Integer | 是 | 状态：0=禁用，1=启用 |
| parentName | String | 否 | 父级权限名称（列表展示用） |
| createTime | String | 是 | 创建时间 (yyyy-MM-dd HH:mm:ss) |
| updateTime | String | 是 | 更新时间 |

> 注：`parentName` 字段仅在分页列表的响应中返回，用于前端表格展示父级名称。

**响应示例**：
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "total": 20,
    "list": [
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
        "parentName": null,
        "createTime": "2026-05-01 10:00:00",
        "updateTime": "2026-05-01 10:00:00"
      },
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
        "parentName": "系统管理",
        "createTime": "2026-05-01 10:00:00",
        "updateTime": "2026-05-01 10:00:00"
      }
    ]
  }
}
```

---

### 2. 权限详情

**路径**：`GET /api/permissions/{id}`
**说明**：获取单个权限的详细信息

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 权限 ID |

#### 响应参数

同 PermissionVO 数据结构（不含 `parentName`）。

**响应示例**：
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "id": 111,
    "name": "用户新增",
    "code": "user:create",
    "type": 3,
    "parentId": 11,
    "path": null,
    "icon": null,
    "sort": 1,
    "status": 1,
    "createTime": "2026-05-01 10:00:00",
    "updateTime": "2026-05-01 10:00:00"
  }
}
```

---

### 3. 创建权限

**路径**：`POST /api/permissions`
**说明**：新增权限节点

#### 请求参数（Body JSON）

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| name | String | 是 | 权限名称，1-20 字符 |
| code | String | 是 | 权限标识，如 `permission:create`，全局唯一 |
| type | Integer | 是 | 权限类型：1=目录，2=菜单，3=按钮 |
| parentId | Long | 是 | 父级 ID，顶级为 0 |
| path | String | 否 | 路由路径（type=2 菜单类型时必填） |
| icon | String | 否 | 图标（type=1 或 type=2 时建议填写） |
| sort | Integer | 否 | 排序号，默认 0 |
| status | Integer | 否 | 状态：0=禁用，1=启用，默认 1 |

**请求示例**：
```json
{
  "name": "权限管理",
  "code": "permission",
  "type": 2,
  "parentId": 1,
  "path": "/system/permission",
  "icon": "el-icon-lock",
  "sort": 4,
  "status": 1
}
```

#### 响应参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| code | Integer | 是 | 状态码 |
| msg | String | 是 | 描述信息 |
| data | Object | 是 | 响应数据 |
| data.id | Long | 是 | 创建后的权限 ID |

**响应示例**：
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "id": 25
  }
}
```

---

### 4. 更新权限

**路径**：`PUT /api/permissions/{id}`
**说明**：修改权限信息

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 权限 ID |

#### 请求参数（Body JSON）

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| name | String | 是 | 权限名称 |
| code | String | 是 | 权限标识 |
| type | Integer | 是 | 权限类型 |
| parentId | Long | 是 | 父级 ID |
| path | String | 否 | 路由路径 |
| icon | String | 否 | 图标 |
| sort | Integer | 否 | 排序号 |
| status | Integer | 否 | 状态 |

**请求示例**：
```json
{
  "name": "权限管理",
  "code": "permission",
  "type": 2,
  "parentId": 1,
  "path": "/system/permission",
  "icon": "el-icon-lock",
  "sort": 4,
  "status": 1
}
```

**响应示例**：
```json
{
  "code": 200,
  "msg": "success"
}
```

---

### 5. 删除权限

**路径**：`DELETE /api/permissions/{id}`
**说明**：删除权限节点。如果该权限下有子节点（children 不为空），则不允许删除，需先删除子节点。

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 权限 ID |

**错误响应（有子节点时）**：
```json
{
  "code": 400,
  "msg": "存在子权限，请先删除子权限"
}
```

**成功响应**：
```json
{
  "code": 200,
  "msg": "success"
}
```

---

## 前端菜单入口设计

### 菜单变更：菜单管理 -> 权限管理

将 `sidebar-menu.md` 中原有的「菜单管理」（id: 23）占位替换为「权限管理」：

| 变更项 | 变更前 | 变更后 |
|--------|--------|--------|
| 菜单名称 | 菜单管理 | 权限管理 |
| 路由路径 | `/system/menu` | `/system/permission` |
| 视图组件 | `SystemMenu` | `SystemPermission` |
| 图标 | `el-icon-menu` | `el-icon-lock` |
| 位置 | 系统管理下，排序 3 | 系统管理下，排序 4（放在角色管理之后） |

更新后的系统管理菜单结构：
```
系统管理（/system）
├── 用户管理（/system/user）      ← 已有
├── 角色管理（/system/role）      ← 已有
├── 菜单管理（/system/menu）      ← 替换为 权限管理（/system/permission）
```

### 更新说明

需同步修改以下位置：

1. **`sidebar-menu.md` 静态菜单配置**：将 id:23 的配置项从「菜单管理」改为「权限管理」
2. **`GET /api/user/menus` 动态菜单接口返回数据**：在系统管理下新增「权限管理」菜单节点
3. **前端路由配置**：新增 `/system/permission` 路由，关联 `SystemPermission` 组件

---

## 数据变更：预置权限数据

### 新增权限标识

在 `user-permission.md` 的「权限数据预置」章节中，新增以下权限记录：

| 模块 | 权限标识 | 类型 | 说明 |
|------|----------|------|------|
| 权限管理 | permission | 菜单 (2) | 权限管理菜单 |
| 权限查询 | permission:view | 按钮 (3) | 查看权限列表/详情 |
| 权限新增 | permission:create | 按钮 (3) | 创建权限 |
| 权限编辑 | permission:edit | 按钮 (3) | 编辑权限 |
| 权限删除 | permission:delete | 按钮 (3) | 删除权限 |

### 超级管理员权限

超级管理员（ROLE_SUPER_ADMIN）默认拥有上述所有权限。
