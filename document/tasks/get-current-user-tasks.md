# 查询当前登录用户信息 - 任务跟踪

## 概述

增强 `GET /api/user/current` 接口，返回完整的用户信息字段（id, username, nickname, createTime, updateTime），前端同步展示更多用户信息。

## 契约文档

- [API 契约](../api-contracts/get-current-user.md)

## 任务列表

### 任务 1：后端开发
- **负责人**：java-dev
- **状态**：`已完成`
- **说明**：
  1. 新增 `UserCurrentResponse` DTO，包含 id、username、nickname、createTime、updateTime 字段
  2. `UserFacade` 接口新增 `getCurrentUserDetail(String username)` 方法，返回 `UserCurrentResponse`
  3. `UserConverter`（MapStruct）新增 `toUserCurrentResponse(UserDomain)` 映射方法
  4. `UserFacadeImpl` 实现 `getCurrentUserDetail()` 方法
  5. 修改 `LoginController.current()` 方法：从 Session 获取用户名后，调用 Facade 从数据库查询完整用户信息返回

### 任务 2：前端开发
- **负责人**：vue-dev
- **状态**：`已完成`
- **说明**：
  1. 在 Home.vue 的用户信息卡片中增加 ID、创建时间、更新时间的展示
  2. 用户 store（user.js）中 `getCurrentUser` action 已对接接口，直接消费增强后的响应数据

## 进度总览

- 后端：✅ 已完成
- 前端：✅ 已完成
