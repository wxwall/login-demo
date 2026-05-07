# 用户列表查询 - 任务跟踪

## 概述

实现分页查询已注册用户列表的接口 `GET /api/users`，支持按用户名/昵称模糊搜索，并配套前端管理页面展示用户列表。

## 契约文档

- [API 契约](../api-contracts/user-list.md)

## 任务列表

### 任务 1：后端开发
- **负责人**：java-dev
- **状态**：`已完成`
- **说明**：
  1. 新增 `UserItem` DTO，包含 id、username、nickname、createTime、updateTime 字段
  2. 新增 `UserListPageResponse` DTO，包含 items、total、page、size、totalPages 字段
  3. `UserFacade` 接口新增 `pageQueryUsers(int page, int size, String keyword)` 方法，返回 `UserListPageResponse`
  4. `UserConverter`（MapStruct）新增 `toUserItem(UserDomain)` 映射方法
  5. `UserRepository` 新增分页查询方法，支持关键字模糊搜索
  6. `UserFacadeImpl` 实现 `pageQueryUsers()` 分页查询逻辑
  7. 新增 `UserQueryController`（或复用 `LoginController`），提供 `GET /api/users` 接口，请求参数 `page`、`size`、`keyword`（可选）
  8. 接口需校验登录状态，未登录时返回 `result: "ERROR"`、`message: "Not logged in"`、`data: null`

### 任务 2：前端开发
- **负责人**：vue-dev
- **状态**：`已完成`
- **说明**：
  1. 新建用户列表管理页面 `UserList.vue`，展示用户信息表格
  2. 表格列：用户 ID、用户名、昵称、注册时间、更新时间
  3. 页面上方提供关键字搜索输入框和搜索按钮
  4. 表格底部使用 Element UI 分页组件（el-pagination）实现翻页
  5. 用户 store（user.js）中新增 `fetchUserList(page, size, keyword)` action，调用 `GET /api/users` 接口
  6. 在路由配置中新增 `/users` 路径指向 `UserList.vue`

### 修复记录

**2026-04-29 —— 表格不显示数据 Bug 修复**
- **问题**：Vuex store 中 `userList` 初始值为 `null`，Element UI 的 `<el-table>` 组件无法正确处理 `null` 数据，导致数据加载后表格仍不显示。
- **修复**：将 `src/store/modules/user.js` 中 `userList: null` 改为 `userList: []`，确保 `el-table` 始终接收数组类型的数据。

## 进度总览

- 后端：🟢 已完成
- 前端：✅ 已完成
