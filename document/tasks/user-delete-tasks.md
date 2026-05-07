# 删除用户 - 任务跟踪

## 概述

在已有的用户列表管理功能基础上，增加删除用户功能。后端提供删除用户的 API，前端在用户列表表格每行操作列增加"删除"按钮，并实现二次确认和删除后列表刷新。

## 契约文档

- [API 契约](../api-contracts/user-delete.md)

## 任务列表

### 任务 1：后端开发
- **负责人**：java-dev
- **状态**：`已完成`
- **说明**：
  1. **UserFacade 接口新增方法**
     - `void deleteUser(Long id)` - 根据用户 ID 删除用户
  2. **UserRepository 新增方法**
     - `void deleteById(Long id)` - 按 ID 删除用户实体
     - `Optional<UserEntity> findById(Long id)` - 按 ID 查询用户（通常已有，确认是否存在）
  3. **UserFacadeImpl 实现业务逻辑**
     - `deleteUser`：校验用户是否存在（`findById(id).orElseThrow(...)`）→ 删除用户记录
     - 如果用户不存在，抛出自定义业务异常，由 GlobalExceptionHandler 返回 `{ result: "ERROR", message: "User not found", data: null }`
  4. **UserManageController 新增方法**
     - 在已有 Controller（如 `UserManageController`）中新增 `DELETE /api/user/{id}` 接口
     - 需要校验登录状态，未登录时统一返回 `{ result: "ERROR", message: "Not logged in", data: null }`
     - 成功后返回 `{ result: "SUCCESS", message: null, data: null }`

### 任务 2：前端开发
- **负责人**：vue-dev
- **状态**：`已完成`
- **说明**：
  1. **Vuex store 增强（user.js）**
     - 新增 `deleteUser(id)` action，调用 `DELETE /api/user/{id}`
  2. **UserList.vue 页面增强**
     - 在操作列的"编辑"按钮旁边增加"删除"按钮（`el-button type="text" size="small" style="color: #F56C6C"`）
     - 点击删除按钮时，先弹出 `el-message-box.confirm` 确认对话框，标题为"删除确认"，内容为"确定要删除用户 **{nickname}** 吗？此操作不可恢复。"
     - 用户确认后，调用 `deleteUser(id)` action
     - 删除成功后调用 `fetchUserList` 刷新当前页列表
     - 刷新时处理边界情况：如果当前页只有一条记录且删除后该页为空，则自动回退到上一页（`page - 1`）
     - 删除失败时，使用 `el-message.error` 显示错误提示
  3. **无需新增路由和菜单**
     - 删除功能在现有 UserList.vue 页面内通过操作列按钮实现，不涉及新页面或路由

## 进度总览

- 后端：已完成
- 前端：已完成
