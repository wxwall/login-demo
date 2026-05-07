# 登录日志 - 任务跟踪

## 概述

实现登录日志的记录、查询和删除功能。用户在登录时（成功或失败），系统自动记录日志（用户名、IP、时间、结果），管理员可在"系统管理 -> 登录日志"页面查看日志列表，并支持删除单条日志或清空所有日志。

## 契约文档

- [API 契约](../api-contracts/login-log.md)

## 任务列表

### 任务 1：后端开发
- **负责人**：java-dev
- **状态**：`已完成`
- **说明**：
  1. **新建 Entity**：在 `login-demo-infrastructure` 的 `entity` 包（参考已有如 UserEntity 的模式，建议新建 `log` 子包）下新建 `LoginLogEntity`，字段包括：
     - `id` (Long, 自增主键)
     - `username` (String, 长度50)
     - `ip` (String, 长度45)
     - `status` (String, 长度20，SUCCESS/FAIL)
     - `reason` (String, 长度255，可为null)
     - `createTime` (Date)
     表名建议 `sys_login_log`
  2. **新建 Repository**：在 `login-demo-infrastructure` 的 `repository` 包下新建 `LoginLogRepository`，继承 `JpaRepository<LoginLogEntity, Long>`，添加分页查询方法（支持按 username、status、createTime 范围查询）
  3. **新建 DTO**：在 `login-demo-api` 中新建 `log` 子包，创建：
     - `LoginLogItem`（id, username, ip, status, reason, createTime）
     - `LoginLogPageResponse`（items, total, page, size, totalPages）
  4. **新建 Facade 接口**：在 `login-demo-api` 中新建 `LoginLogFacade`，包含方法：
     - `void recordLoginLog(String username, String ip, String status, String reason)`
     - `LoginLogPageResponse pageQueryLoginLogs(int page, int size, String username, String status, String startTime, String endTime)`
     - `void deleteLoginLog(Long id)`
     - `void clearAllLoginLogs()`
  5. **新建 FacadeImpl**：在 `login-demo-api-impl` 中新建对应的 `LoginLogFacadeImpl`，实现上述业务逻辑
  6. **修改 LoginController**：
     - 在 `login()` 方法中，成功时调用 `recordLoginLog(username, ip, "SUCCESS", null)`
     - 在 `login()` 方法 catch 块中，失败时调用 `recordLoginLog(username, ip, "FAIL", e.getMessage())`
     - IP 地址获取逻辑：优先取 `X-Forwarded-For` 请求头，取不到则 `request.getRemoteAddr()`
     - 注意：需要注入 `HttpServletRequest` 到 LoginController
  7. **新建 Controller**：在 `login-demo-api-impl` 中新建 `LoginLogController`，提供：
     - `GET /api/login-logs`（需校验登录态）
     - `DELETE /api/login-log/{id}`（需校验登录态）
     - `DELETE /api/login-logs`（需校验登录态）
  8. **编写测试用例**：使用 `java-junit` skill 为 Service/Manager 层编写测试用例

### 任务 2：前端开发
- **负责人**：vue-dev
- **状态**：`已完成`
- **说明**：
  1. **新增菜单配置**：在 `src/config/menu.js` 的"系统管理"菜单下，新增"登录日志"子菜单：
     - id: 24, name: '登录日志', icon: 'el-icon-document-copy', path: '/system/login-log', component: 'LoginLog'
  2. **新增 API 请求层**：在 store 或 API 请求模块中增加登录日志接口调用：
     - `fetchLoginLogs(page, size, username, status, startTime, endTime)` 调 `GET /api/login-logs`
     - `deleteLoginLog(id)` 调 `DELETE /api/login-log/{id}`
     - `clearAllLoginLogs()` 调 `DELETE /api/login-logs`
  3. **新建页面组件**：新建 `LoginLog.vue`，包含：
     - 搜索栏：用户名输入框、状态下拉选择（全部/成功/失败）、时间范围选择器、搜索/重置按钮
     - 日志列表表格：列包括 ID、用户名、IP 地址、登录结果（用 tag 展示：成功绿色/失败红色）、失败原因、登录时间
     - 表格顶部右侧"清空日志"按钮（危险操作，需要二次确认弹窗）
     - 表格每行操作列"删除"按钮（需要二次确认弹窗）
     - 底部分页组件（el-pagination）
  4. **新增路由**：在路由配置中新增 `/system/login-log` 路径指向 `LoginLog.vue`

### 任务 3：补充前端菜单入口
- **负责人**：vue-dev
- **状态**：`已完成`
- **说明**：
  前端页面（LoginLog.vue）和 API 请求层已存在，但侧边栏菜单中没有配置入口，导致用户无法导航到登录日志页面。

  需要完成以下操作：
  1. **检查菜单配置文件**：确认 `src/config/menu.js` 中是否已有 `id: 24` 的"登录日志"菜单项。如果没有，在"系统管理"（id=2）的 `children` 数组中新增；如果配置了但不生效，排查注册逻辑。
  2. **检查路由配置**：确认 `src/router` 中是否已配置 `/system/login-log` 路由指向 `LoginLog.vue`。如果没有，新增路由记录。
  3. **验证结果**：登录系统后，侧边栏"系统管理"下应能看到"登录日志"菜单项，点击后能正常加载页面并调接口获取数据。

  菜单结构：
  ```
  系统管理
  ├── 用户管理     → /system/user
  ├── 角色管理     → /system/role
  ├── 权限管理     → /system/permission
  └── 登录日志     → /system/login-log   ← 新增
  ```

  菜单项定义：
  | 属性 | 值 |
  |------|-----|
  | id | 24 |
  | name | 登录日志 |
  | icon | el-icon-document-copy |
  | path | /system/login-log |
  | component | LoginLog |
  | parentId | 2（系统管理） |

  完成后启动前端验证：`cd login-demo-web && npm run dev`

### 任务 4：启动时初始化示例数据
- **负责人**：java-dev
- **状态**：`待开始`
- **说明**：
  用户首次登录时，登录日志表中可能只有当前登录产生的 1 条记录，页面看起来几乎为空。需要在应用启动时自动插入一批示例登录日志数据，让页面打开时就有丰富的数据可看。

  具体要求：
  1. **新建 DataInitializer 类**：在 `login-demo-api-impl` 中（参考已有功能中最接近的初始化器模式），新建一个 `LoginLogDataInitializer`，实现 `CommandLineRunner` 或 `ApplicationRunner` 接口。
  2. **条件插入**：启动时查询登录日志表，如果记录数为 0，则插入 8~10 条示例数据。如果已有数据（说明非首次启动），则跳过，避免重复插入。
  3. **示例数据内容**：混合成功和失败的登录记录，包括：
     - 不同用户名（admin, zhangsan, lisi, test 等）
     - 不同 IP 地址（192.168.1.x, 10.0.0.x 等）
     - 不同时间范围（当前时间往前 7 天内，间隔数小时）
     - 失败记录需包含失败原因（"用户名或密码错误"、"账号已锁定"等）
     - 成功记录的 reason 为 null
  4. **模板参考**：找项目中已有的 `CommandLineRunner` 实现（如数据初始化类），复制文件后替换内容。
  5. **验证**：清空 H2 数据库后重启后端，调用 `GET /api/login-logs` 验证返回的列表中包含示例数据。

  完成后启动后端验证：`mvn -pl login-demo-api-impl spring-boot:run`

## 进度总览

- 后端功能开发：✅ 已完成
- 前端页面开发：✅ 已完成
- 前端菜单入口：⬜ 待开始
- 示例数据初始化：⬜ 待开始
