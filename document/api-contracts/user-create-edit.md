# 新增/编辑用户 - API 契约

## 概述

在已有用户列表管理功能的基础上，提供新增用户和编辑用户信息的能力。管理员可以通过表单创建新用户或修改已有用户的昵称、密码等信息。需要登录后才可操作。

## 设计决策

| 项目 | 决策 |
|------|------|
| 新增表单字段 | `username`（必填）、`password`（必填）、`nickname`（选填） |
| 编辑可修改字段 | `nickname`（选填）、`password`（选填，不传则不修改密码） |
| `username` 是否可编辑 | **不可编辑**，用户名作为用户唯一标识，创建后不允许修改 |
| 密码处理 | 新增时必填，编辑时选填（留空则不更新） |
| 接口鉴权 | 所有接口需要登录态，未登录返回 `result: "ERROR"`, `message: "Not logged in"` |
| 前端交互方式 | 使用 Element UI `el-dialog` 弹窗组件，在用户列表页面上方新增"新增用户"按钮，表格每行新增"编辑"操作按钮 |

## 接口列表

### 1. 新增用户

**路径**：`POST /api/user`
**说明**：创建一个新的系统用户。需要登录后才可调用。

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名，长度 3-20 个字符，只能包含字母、数字和下划线 |
| password | String | 是 | 登录密码，长度 6-30 个字符 |
| nickname | String | 否 | 用户昵称，为空时默认使用 `username` 的值，最大 50 个字符 |

**请求示例**：
```json
{
  "username": "newuser",
  "password": "password123",
  "nickname": "新用户"
}
```

#### 响应参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| result | String | 是 | 业务状态码：`SUCCESS` 或 `ERROR` |
| message | String | 否 | 错误时的提示信息 |
| data | CreateUserResponse | 否 | 创建成功后返回的用户 ID（未登录或失败时为 null） |

**data 字段说明（CreateUserResponse）**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 新建用户的 ID |

**响应示例 - 成功**：
```json
{
  "result": "SUCCESS",
  "message": null,
  "data": {
    "id": 3
  }
}
```

**响应示例 - 用户名已存在**：
```json
{
  "result": "ERROR",
  "message": "Username already exists",
  "data": null
}
```

**响应示例 - 未登录**：
```json
{
  "result": "ERROR",
  "message": "Not logged in",
  "data": null
}
```

**响应示例 - 参数校验失败**：
```json
{
  "result": "ERROR",
  "message": "Username must be 3-20 characters",
  "data": null
}
```

### 2. 编辑用户

**路径**：`PUT /api/user/{id}`
**说明**：修改已有用户的信息（昵称、密码）。需要登录后才可调用。

#### 请求参数

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 要修改的用户 ID |

**请求体**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| nickname | String | 否 | 新的用户昵称，为空时保持原值不变，最大 50 个字符 |
| password | String | 否 | 新的登录密码，为空或 null 时不修改密码，长度 6-30 个字符 |

> 注意：`username` 不可修改。

**请求示例 - 仅修改昵称**：
```json
{
  "nickname": "新昵称",
  "password": null
}
```

**请求示例 - 同时修改昵称和密码**：
```json
{
  "nickname": "新昵称",
  "password": "newpassword123"
}
```

#### 响应参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| result | String | 是 | 业务状态码：`SUCCESS` 或 `ERROR` |
| message | String | 否 | 错误时的提示信息 |
| data | Object | 否 | 固定为 `null` |

**响应示例 - 成功**：
```json
{
  "result": "SUCCESS",
  "message": null,
  "data": null
}
```

**响应示例 - 用户不存在**：
```json
{
  "result": "ERROR",
  "message": "User not found",
  "data": null
}
```

**响应示例 - 未登录**：
```json
{
  "result": "ERROR",
  "message": "Not logged in",
  "data": null
}
```

### 3. 查询用户详情

**路径**：`GET /api/user/{id}`
**说明**：根据用户 ID 查询用户详情信息。需要登录后才可调用。

#### 请求参数

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 用户 ID |

#### 响应参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| result | String | 是 | 业务状态码：`SUCCESS` 或 `ERROR` |
| message | String | 否 | 错误时的提示信息 |
| data | UserDetailResponse | 否 | 用户详情（未登录或不存在时为 null） |

**data 字段说明（UserDetailResponse）**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 用户 ID |
| username | String | 是 | 用户名 |
| nickname | String | 否 | 用户昵称 |
| createTime | String | 是 | 注册时间，格式 `yyyy-MM-dd HH:mm:ss` |

> 注意：`password` 和 `updateTime` 不在此接口返回。

**响应示例 - 成功**：
```json
{
  "result": "SUCCESS",
  "message": null,
  "data": {
    "id": 2,
    "username": "zhangsan",
    "nickname": "张三",
    "createTime": "2024-02-01 09:00:00"
  }
}
```

**响应示例 - 用户不存在**：
```json
{
  "result": "ERROR",
  "message": "User not found",
  "data": null
}
```

## 前端交互说明

### 触发入口

1. **新增用户**：在用户列表页面上方、搜索区域附近增加"新增用户"按钮（`el-button type="primary"`），点击后弹出新增对话框
2. **编辑用户**：在用户列表表格每行末尾"操作"列增加"编辑"按钮（`el-button type="text"`），点击后弹出编辑对话框，表单预填当前行数据

### 新增用户弹窗

| 表单字段 | 组件类型 | 必填 | 说明 |
|----------|----------|------|------|
| 用户名 | el-input | 是 | 3-20 个字符，字母/数字/下划线 |
| 密码 | el-input type="password" | 是 | 6-30 个字符 |
| 昵称 | el-input | 否 | 最大 50 个字符，不填则默认为用户名 |

- 底部有"确定"/"取消"按钮
- 确定后调用 `POST /api/user`，成功后刷新列表并关闭弹窗

### 编辑用户弹窗

| 表单字段 | 组件类型 | 必填 | 说明 |
|----------|----------|------|------|
| 用户名 | el-input disabled | 是 | 只读显示，不可编辑 |
| 昵称 | el-input | 否 | 最大 50 个字符，留空保持原值 |
| 新密码 | el-input type="password" | 否 | 留空表示不修改密码 |

- 底部有"确定"/"取消"按钮
- 确定后调用 `PUT /api/user/{id}`，成功后刷新列表并关闭弹窗
