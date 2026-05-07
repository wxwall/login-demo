# 用户列表查询 - API 契约

## 概述

提供分页查询已注册用户列表的接口，支持按用户名或昵称进行关键字模糊搜索。适用于后台管理场景，方便管理员查看和管理用户。

## 接口列表

### 1. 分页查询用户列表

**路径**：`GET /api/users`
**说明**：分页查询已注册的用户列表，支持关键字模糊搜索。需要登录后才可调用。

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | Integer | 是 | 页码，从 1 开始 |
| size | Integer | 是 | 每页条数，范围 1-100 |
| keyword | String | 否 | 搜索关键字，按用户名或昵称模糊匹配 |

**请求示例**：
```
GET /api/users?page=1&size=10&keyword=admin
```

#### 响应参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| result | String | 是 | 业务状态码：`SUCCESS` 或 `ERROR` |
| message | String | 否 | 错误时的提示信息 |
| data | UserListPageResponse | 否 | 分页数据（未登录时为 null） |

**data 字段说明（UserListPageResponse）**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| items | Array\<UserItem\> | 是 | 当前页的用户列表 |
| total | Long | 是 | 总记录数 |
| page | Integer | 是 | 当前页码 |
| size | Integer | 是 | 每页条数 |
| totalPages | Integer | 是 | 总页数 |

**UserItem 字段说明**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 用户 ID |
| username | String | 是 | 用户名 |
| nickname | String | 否 | 用户昵称 |
| createTime | String | 是 | 注册时间，格式 `yyyy-MM-dd HH:mm:ss` |
| updateTime | String | 是 | 信息更新时间，格式 `yyyy-MM-dd HH:mm:ss` |

> 注意：出于安全考虑，密码字段 `password` 不在响应中返回。

**响应示例 - 成功**：
```json
{
  "result": "SUCCESS",
  "message": null,
  "data": {
    "items": [
      {
        "id": 1,
        "username": "admin",
        "nickname": "管理员",
        "createTime": "2024-01-01 12:00:00",
        "updateTime": "2024-01-15 14:30:00"
      },
      {
        "id": 2,
        "username": "zhangsan",
        "nickname": "张三",
        "createTime": "2024-02-01 09:00:00",
        "updateTime": "2024-02-10 11:20:00"
      }
    ],
    "total": 25,
    "page": 1,
    "size": 10,
    "totalPages": 3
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

**响应示例 - 参数校验失败（页码超出范围等）**：
```json
{
  "result": "ERROR",
  "message": "Page number must be greater than 0",
  "data": null
}
```
