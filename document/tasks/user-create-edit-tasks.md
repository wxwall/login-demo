# 新增/编辑用户 - 任务跟踪

## 概述

在已有的用户列表管理页面基础上，增加新增用户和编辑用户的功能。后端需要提供三个接口（新增用户、编辑用户、查询用户详情），前端需要在用户列表页面增加新增/编辑弹窗表单。

## 契约文档

- [API 契约](../api-contracts/user-create-edit.md)

## 任务列表

### 任务 1：后端开发
- **负责人**：java-dev
- **状态**：`已完成`
- **说明**：
  1. **新增 DTO**
     - `CreateUserRequest`：包含 username（必填）、password（必填）、nickname（选填）
     - `UpdateUserRequest`：包含 nickname（选填）、password（选填）
     - `CreateUserResponse`：包含 id（Long）
     - `UserDetailResponse`：包含 id、username、nickname、createTime
  2. **UserFacade 接口新增方法**
     - `Long createUser(CreateUserRequest request)` - 创建用户，返回用户 ID
     - `void updateUser(Long id, UpdateUserRequest request)` - 更新用户信息
     - `UserDetailResponse getUserById(Long id)` - 查询用户详情
  3. **UserConverter（MapStruct）新增映射方法**
     - `toUserDomain(CreateUserRequest request)` - 新增请求转为领域对象
     - 注意密码字段需在 Service 层加密处理后赋值
  4. **UserDomain / UserEntity**
     - 确保领域层和实体层已有 password 字段支持写入
  5. **UserRepository 新增方法**
     - `boolean existsByUsername(String username)` - 检查用户名是否已存在
     - `void save(UserEntity userEntity)` - 新增用户
     - `void updateById(Long id, UserEntity userEntity)` - 更新指定 ID 的用户
     - `Optional<UserEntity> findById(Long id)` - 按 ID 查询
  6. **UserFacadeImpl 实现业务逻辑**
     - `createUser`：校验用户名唯一性 → 密码加密（BCrypt）→ 设置创建时间和更新时间 → 保存 → 返回 ID
     - `updateUser`：校验用户存在 → 如果密码不为空则加密更新 → 更新昵称 → 设置更新时间 → 保存
     - `getUserById`：查询用户 → 转换为 UserDetailResponse 返回
  7. **UserManageController 新增**
     - 新增 Controller（或复用已有 Controller），提供三个接口
     - `POST /api/user` - 新增用户
     - `PUT /api/user/{id}` - 编辑用户
     - `GET /api/user/{id}` - 查询用户详情
     - 需要校验登录状态，未登录时统一返回 `{ result: "ERROR", message: "Not logged in", data: null }`

### 任务 2：前端开发
- **负责人**：vue-dev
- **状态**：`已完成`
- **说明**：
  1. **Vuex store 增强（user.js）**
     - 新增 `createUser(requestData)` action，调用 `POST /api/user`
     - 新增 `updateUser(id, requestData)` action，调用 `PUT /api/user/{id}`
     - 新增 `fetchUserDetail(id)` action，调用 `GET /api/user/{id}`
  2. **UserList.vue 页面增强**
     - **新增按钮**：在搜索区域右侧增加"新增用户"按钮（`el-button type="primary"`）
     - **操作列**：在表格列末尾增加"操作"列，每行显示"编辑"按钮（`el-button type="text" size="small"`）
     - **新增用户弹窗**：使用 `el-dialog` 实现，表单包含用户名（必填）、密码（必填）、昵称（选填），底部确定/取消按钮
     - **编辑用户弹窗**：使用 `el-dialog` 实现，表单包含用户名（只读显示）、昵称（选填）、新密码（选填），底部确定/取消按钮
     - 新增成功后自动刷新列表（调用 fetchUserList）
     - 编辑成功后自动刷新列表（调用 fetchUserList）
     - 表单校验：用户名 3-20 字符（字母/数字/下划线），密码 6-30 字符
  3. **无需新增路由和菜单**
     - 新增/编辑功能在现有 UserList.vue 页面内通过弹窗实现，不涉及新页面路由

## 进度总览

- 后端：已完成
- 前端：已完成
