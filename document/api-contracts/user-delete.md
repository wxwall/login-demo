# 删除用户 - API 契约

## 概述

在已有用户列表管理功能的基础上，增加删除用户的能力。管理员可以通过用户列表表格每行的"删除"按钮，二次确认后删除指定用户。需要登录后才可操作。

## 设计决策

| 项目 | 决策 |
|------|------|
| 接口路径 | `DELETE /api/user/{id}`，遵循 RESTful 风格 |
| 请求方式 | HTTP DELETE，路径参数传递用户 ID |
| 删除方式 | **物理删除**（直接从数据库删除记录） |
| 鉴权要求 | 需要登录态，未登录返回 `result: "ERROR"`, `message: "Not logged in"` |
| 用户不存在 | 返回 `result: "ERROR"`, `message: "User not found"` |
| 二次确认 | 前端使用 Element UI `el-message-box.confirm` 弹窗，提示"确定要删除用户 xxx 吗？此操作不可恢复。" |
| 删除后行为 | 刷新当前页用户列表（如果删除后当前页为空，自动回退到上一页） |
| 触发入口 | 在用户列表表格每行操作列的"编辑"按钮旁增加"删除"按钮 |

## 接口列表

### 1. 删除用户

**路径**：`DELETE /api/user/{id}`
**说明**：根据用户 ID 删除指定用户。需要登录后才可调用。

#### 请求参数

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 要删除的用户 ID |

#### 响应参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| result | String | 是 | 业务状态码：`SUCCESS` 或 `ERROR` |
| message | String | 否 | 错误时的提示信息 |
| data | Object | 否 | 固定为 `null` |

**响应示例 - 删除成功**：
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

## 前端交互说明

### 触发入口

在用户列表表格每行操作列"编辑"按钮旁边，增加"删除"按钮（`el-button type="text" size="small"`，文字颜色为红色）。

### 交互流程

1. 用户点击表格某行的"删除"按钮
2. 弹出 Element UI 二次确认对话框（`el-message-box.confirm`），标题为"删除确认"，内容为"确定要删除用户 **{nickname}** 吗？此操作不可恢复。"
3. 用户点击"确定" → 调用 `DELETE /api/user/{id}` 接口
4. 删除成功后，调用用户列表刷新（`fetchUserList`）
5. 刷新时注意处理边界情况：如果当前页只有一条记录且删除后该页为空，则自动回退到上一页
6. 删除失败时，显示错误提示消息（`el-message.error`）
