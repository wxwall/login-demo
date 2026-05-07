# 登录日志 - API 契约

## 概述

记录所有用户登录系统的尝试行为（包括成功和失败），方便管理员审计和排查问题。日志记录登录的用户名、IP 地址、登录时间和失败原因。

本功能归属于 **用户领域（user domain）**。

## 设计决策

| 项目 | 决策 |
|------|------|
| 记录时机 | 登录接口被调用时自动记录，在 LoginController 的 `/api/user/login` 中埋点 |
| 记录范围 | 成功和失败均记录，失败时记录失败原因 |
| IP 获取 | 优先取请求头 `X-Forwarded-For`，该值为空时回退到 `request.getRemoteAddr()` |
| 保留策略 | 不自动清理，提供手动删除接口供管理员维护 |
| 鉴权要求 | 查询/删除接口需要登录态，未登录返回 `result: "ERROR"`, `message: "Not logged in"` |
| 领域归属 | 用户领域（user domain），所有 API 路径以 `/api/users/login-logs` 开头 |

## 接口列表

### 1. 分页查询登录日志

**路径**：`GET /api/users/login-logs`
**说明**：分页查询登录日志列表，支持按用户名、状态和时间范围筛选。需要登录后才可调用。

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | Integer | 是 | 页码，从 1 开始 |
| size | Integer | 是 | 每页条数，范围 1-100 |
| username | String | 否 | 按登录用户名精确匹配 |
| status | String | 否 | 按状态筛选：`SUCCESS` 或 `FAIL` |
| startTime | String | 否 | 开始时间，格式 `yyyy-MM-dd HH:mm:ss` |
| endTime | String | 否 | 结束时间，格式 `yyyy-MM-dd HH:mm:ss` |

**请求示例**：
```
GET /api/users/login-logs?page=1&size=10&username=admin
```

#### 响应参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| code | Integer | 是 | 状态码：`200` 成功，`400` 业务错误 |
| msg | String | 否 | 错误时的提示信息；成功时为 `"success"` |
| data | LoginLogPageResponse | 否 | 分页数据（未登录时为 null） |

**data 字段说明（LoginLogPageResponse）**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| items | Array\<LoginLogItem\> | 是 | 当前页的日志列表 |
| total | Long | 是 | 总记录数 |
| page | Integer | 是 | 当前页码 |
| size | Integer | 是 | 每页条数 |
| totalPages | Integer | 是 | 总页数 |

**LoginLogItem 字段说明**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 日志 ID |
| username | String | 是 | 登录时使用的用户名 |
| ip | String | 是 | 客户端 IP 地址 |
| status | String | 是 | 登录结果：`SUCCESS` 或 `FAIL` |
| reason | String | 否 | 失败原因描述（登录成功时为 null） |
| createTime | String | 是 | 登录时间，格式 `yyyy-MM-dd HH:mm:ss` |

**响应示例 - 成功**：
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "items": [
      {
        "id": 1,
        "username": "admin",
        "ip": "192.168.1.100",
        "status": "SUCCESS",
        "reason": null,
        "createTime": "2026-05-06 09:15:30"
      },
      {
        "id": 2,
        "username": "unknown",
        "ip": "10.0.0.5",
        "status": "FAIL",
        "reason": "用户名或密码错误",
        "createTime": "2026-05-06 09:10:00"
      }
    ],
    "total": 50,
    "page": 1,
    "size": 10,
    "totalPages": 5
  }
}
```

**响应示例 - 未登录**：
```json
{
  "code": 400,
  "msg": "Not logged in",
  "data": null
}
```

### 2. 删除单条登录日志

**路径**：`DELETE /api/users/login-log/{id}`
**说明**：根据日志 ID 删除单条登录日志。需要登录后才可调用。

#### 请求参数

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 要删除的日志 ID |

#### 响应参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| code | Integer | 是 | 状态码：`200` 成功，`400` 业务错误 |
| msg | String | 否 | 错误时的提示信息；成功时为 `"success"` |
| data | Object | 否 | 固定为 `null` |

**响应示例 - 删除成功**：
```json
{
  "code": 200,
  "msg": "success",
  "data": null
}
```

**响应示例 - 日志不存在**：
```json
{
  "code": 400,
  "msg": "Login log not found",
  "data": null
}
```

### 3. 清空所有登录日志

**路径**：`DELETE /api/users/login-logs`
**说明**：清空所有登录日志记录，谨慎操作，不可恢复。需要登录后才可调用。

#### 请求参数

无。

#### 响应参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| code | Integer | 是 | 状态码：`200` 成功，`400` 业务错误 |
| msg | String | 否 | 错误时的提示信息；成功时为 `"success"` |
| data | Object | 否 | 固定为 `null` |

**响应示例 - 清空成功**：
```json
{
  "code": 200,
  "msg": "success",
  "data": null
}
```

**响应示例 - 未登录**：
```json
{
  "code": 400,
  "msg": "Not logged in",
  "data": null
}
```

## 菜单入口

本功能已有前端菜单入口保持不变：

| 项目 | 说明 |
|------|------|
| 父级菜单 | 系统管理（/system） |
| 菜单名称 | 登录日志 |
| 路由路径 | /system/login-log |
| 视图组件 | LoginLog |
| 菜单 ID | 24 |

菜单结构：
```
系统管理
├── 用户管理     → /system/user
├── 角色管理     → /system/role
├── 权限管理     → /system/permission
└── 登录日志     → /system/login-log
```

## 权限设计

登录日志功能使用以下权限标识进行访问控制（已在 Application.java 中由用户预置）：

| 权限标识 | 说明 |
|----------|------|
| login-log:view | 查看登录日志列表 |
| login-log:delete | 删除登录日志 |
