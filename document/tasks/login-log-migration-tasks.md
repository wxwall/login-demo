# 登录日志领域迁入 - 任务跟踪

## 概述

将登录日志功能从独立的 `log` 模块重构到 **用户领域（user domain）** 中。重构范围包括后端所有模块（api、api-impl、service、infrastructure）以及前端的 API 对接层。功能逻辑和页面表现不变，仅涉及代码组织结构的调整。

## 变更摘要

| 项目 | 变更前 | 变更后 |
|------|--------|--------|
| API 路径 | `/api/login-logs` | `/api/users/login-logs` |
| API 路径（删除单条） | `/api/login-log/{id}` | `/api/users/login-log/{id}` |
| 后端包结构 | `com.frxs.marketing.api.log.*` | `com.frxs.marketing.api.user.*` |
| | `com.frxs.marketing.apiimpl.log.*` | `com.frxs.marketing.apiimpl.user.*` |
| | `com.frxs.marketing.service.log.*` | `com.frxs.marketing.service.user.*` |
| | `com.frxs.marketing.infrastructure.log.*` | `com.frxs.marketing.infrastructure.user.*` |
| 前端菜单 | 不变（/system/login-log） | 不变 |
| 前端 API 调用 | `GET /api/login-logs` | `GET /api/users/login-logs` |

## 契约文档

- [API 契约](../api-contracts/login-log.md)

## 任务列表

### 任务 1：后端迁移 - 登录日志移至 user 领域

- **负责人**：java-dev
- **状态**：`已完成`
- **skill**：@java-dev
- **说明**：
  **重要**：这是一次重构任务，涉及"新增文件、修改引用、删除旧文件"。以下为详细步骤：

  #### 1.1 infrastructure 模块 — 移动 Entity 和 Repository
  - **参考模板**：已有 `user` 包下的 Entity/Repository（如 `UserEntity.java`、`UserRepository.java`）
  - **实体表名**：`sys_login_log`（不变）
  - **操作**：
    1. 新建 `LoginLogEntity.java` 到 `login-demo-infrastructure/src/main/java/com/frxs/marketing/infrastructure/user/entity/`，参考已有 UserEntity，字段包括：`id`（Long, 自增主键）、`username`（String, 长度50）、`ip`（String, 长度45）、`status`（String, 长度20）、`reason`（String, 长度255, 可为null）、`createTime`（Date）
    2. 新建 `LoginLogRepository.java` 到 `login-demo-infrastructure/src/main/java/com/frxs/marketing/infrastructure/user/repository/`，参考已有 UserRepository，继承 `JpaRepository<LoginLogEntity, Long>`，按契约定义分页查询方法（支持 username、status、createTime 范围查询）
    3. **删除旧文件**：删除 `login-demo-infrastructure` 中 `log` 包下的全部文件和目录

  #### 1.2 service 模块 — 移动 Service
  - **参考模板**：已有 `user` 包下的 Service 接口和 Impl
  - **操作**：
    1. 在 `login-demo-service` 的 `user` 领域下新建登录日志相关的 Service 接口和 Impl，包含方法：
       - `pageQuery(int page, int size, String username, String status, String startTime, String endTime)` → 返回分页结果
       - `deleteById(Long id)`
       - `clearAll()`
       - `record(String username, String ip, String status, String reason)`
    2. **删除旧文件**：删除 `login-demo-service` 中 `log` 包下的全部文件和目录

  #### 1.3 api 模块 — 移动 Facade 和 DTO
  - **参考模板**：已有 `user` 包下的 Facade 和 DTO
  - **操作**：
    1. 新建 `LoginLogFacade.java` 到 `login-demo-api/src/main/java/com/frxs/marketing/api/user/`，包含方法：
       - `LoginLogPageResponse pageQueryLoginLogs(int page, int size, String username, String status, String startTime, String endTime)`
       - `void deleteLoginLog(Long id)`
       - `void clearAllLoginLogs()`
       - `void recordLoginLog(String username, String ip, String status, String reason)`
    2. 新建 `LoginLogItem.java` DTO 到 `login-demo-api/src/main/java/com/frxs/marketing/api/user/response/`（字段同契约定义）
    3. 新建 `LoginLogPageResponse.java` DTO 到 `login-demo-api/src/main/java/com/frxs/marketing/api/user/response/`（items, total, page, size, totalPages）
    4. **删除旧文件**：删除 `login-demo-api` 中 `log` 包下的全部文件和目录

  #### 1.4 api-impl 模块 — 移动 Controller 和 FacadeImpl
  - **参考模板**：已有 `user` 包下的 Controller（如 UserController）和 converter
  - **Controller 路由**：`@RequestMapping("/api/users")`
  - **操作**：
    1. 新建 `LoginLogController.java` 到 `login-demo-api-impl/src/main/java/com/frxs/marketing/apiimpl/user/controller/`，提供：
       - `GET /login-logs`（类路径 `/api/users` + 方法路径 `/login-logs`，分页查询，需登录态）
       - `DELETE /login-log/{id}`（删除单条，需登录态）
       - `DELETE /login-logs`（清空所有，需登录态）
    2. 新建 `LoginLogFacadeImpl.java` 到 `login-demo-api-impl/src/main/java/com/frxs/marketing/apiimpl/user/`，实现 LoginLogFacade，调用 Service 层
    3. 新建 converter（如 `LoginLogConverter.java`）到 `login-demo-api-impl/src/main/java/com/frxs/marketing/apiimpl/user/converter/`，负责 Entity 与 DTO 的转换（使用 MapStruct 或手动转换，参考已有 converter 模式）
    4. **修改 LoginController**：在 `login-demo-api-impl` 中找到 LoginController 的 `login()` 方法，修改其引用的登录日志记录服务路径（从旧的 `log` 包改为新的 `user` 包路径），成功时和失败时均需记录
    5. **删除旧文件**：删除 `login-demo-api-impl` 中 `log` 包下的全部文件和目录

  #### 1.5 清理旧资源
  - 确保所有模块中不再存在 `log` 包及其内容
  - 确保所有 import 引用已从 `log` 包更新到 `user` 包
  - **不修改**：pom.xml、Application.java（用户已在其中插入权限记录）、WebMvcConfig、ApiResponse、全局异常处理等基础设施代码

  #### 1.6 验证
  - 启动应用：`mvn -pl login-demo-api-impl spring-boot:run`
  - 检查启动日志无报错
  - 调用 `GET /api/users/login-logs` 验证返回正常

### 任务 2：前端迁移 - 更新 API 请求路径

- **负责人**：vue-dev
- **状态**：`已完成`
- **skill**：@vue-dev
- **说明**：
  **操作**（带具体步骤和参考文件）：
  1. **更新 API 请求层**：在 `login-demo-web/src/api/loginLog.js` 中，将所有 API 路径从 `/api/login-logs` 更新为 `/api/users/login-logs`，将 `DELETE /api/login-log/{id}` 更新为 `DELETE /api/users/login-log/{id}`
  2. **页面组件不变**：`login-demo-web/src/views/LoginLog.vue` 无需修改（页面结构、搜索条件、表格列、按钮逻辑等均不变）
  3. **路由不变**：`login-demo-web/src/router/index.js` 中的 `/system/login-log` 路由配置保持不变
  4. **菜单配置不变**：`src/config/menu.js` 中的"登录日志"菜单项保持不变
  5. **验证**：启动前端 `cd login-demo-web && npm run dev`，登录后访问登录日志页面，确认数据正常加载

### 任务 3：测试用例编写

- **负责人**：qa-test
- **状态**：`已完成`
- **skill**：@qa-test
- **说明**：
  1. **Controller 集成测试**：参照已有 user Controller 的测试模式，为 `LoginLogController` 编写集成测试（使用 `java-junit` skill）：
     - 测试分页查询接口 `GET /api/users/login-logs`
       - 正常查询（有数据返回）
       - 按用户名筛选
       - 按状态筛选（SUCCESS/FAIL）
       - 按时间范围筛选
       - 未登录时返回 ERROR
       - 参数边界（page<1, size>100 等）
     - 测试删除单条接口 `DELETE /api/users/login-log/{id}`
       - 删除存在的记录
       - 删除不存在的记录返回 ERROR
       - 未登录时返回 ERROR
     - 测试清空接口 `DELETE /api/users/login-logs`
       - 清空后查询为空
       - 未登录时返回 ERROR
  2. **Service 单元测试**：为 Service 层编写单元测试，覆盖 CRUD 核心逻辑
  3. **测试文件位置**：对应模块的 `src/test/` 目录下，不修改 `src/main/` 的任何代码
  4. **验证**：运行 `mvn test` 确保全部测试通过

## 进度总览

- 后端迁移（java-dev）：✅ 已完成
- 前端迁移（vue-dev）：✅ 已完成
- 测试用例（qa-test）：✅ 已完成
