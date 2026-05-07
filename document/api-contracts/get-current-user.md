# 查询当前登录用户信息 - API 契约

## 概述

增强现有 `GET /api/user/current` 接口，在原有返回 `username`、`nickname` 的基础上，补充返回用户 ID、创建时间、更新时间等完整用户信息字段，使前端可以展示更丰富的用户数据。

## 接口列表

### 1. 查询当前登录用户信息

**路径**：`GET /api/user/current`
**说明**：获取当前登录用户的完整信息（需先登录，基于 Session 会话识别用户身份）

#### 请求参数

无。用户身份通过 Session 会话标识，无需额外请求参数。

#### 响应参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| result | String | 是 | 业务状态码：`SUCCESS` 或 `ERROR` |
| message | String | 否 | 错误时的提示信息 |
| data | UserCurrentResponse | 否 | 用户信息数据（未登录时为 null） |

**data 字段说明（UserCurrentResponse）**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 用户 ID |
| username | String | 是 | 用户名 |
| nickname | String | 否 | 用户昵称 |
| createTime | String | 是 | 创建时间，格式 `yyyy-MM-dd HH:mm:ss` |
| updateTime | String | 是 | 更新时间，格式 `yyyy-MM-dd HH:mm:ss` |

> 注意：出于安全考虑，密码字段 `password` 不在响应中返回。

**响应示例 - 已登录**：
```json
{
  "result": "SUCCESS",
  "message": null,
  "data": {
    "id": 1,
    "username": "admin",
    "nickname": "管理员",
    "createTime": "2024-01-01 12:00:00",
    "updateTime": "2024-01-15 14:30:00"
  }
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
