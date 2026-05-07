import request from './request';

/**
 * 权限分页列表
 * GET /api/permissions/page
 */
export function fetchPermissionPage(params) {
  return request({
    url: '/api/permissions/page',
    method: 'get',
    params,
  });
}

/**
 * 权限详情
 * GET /api/permissions/{id}
 */
export function fetchPermissionDetail(id) {
  return request({
    url: `/api/permissions/${id}`,
    method: 'get',
  });
}

/**
 * 创建权限
 * POST /api/permissions
 */
export function createPermission(data) {
  return request({
    url: '/api/permissions',
    method: 'post',
    data,
  });
}

/**
 * 更新权限
 * PUT /api/permissions/{id}
 */
export function updatePermission(id, data) {
  return request({
    url: `/api/permissions/${id}`,
    method: 'put',
    data,
  });
}

/**
 * 删除权限
 * DELETE /api/permissions/{id}
 */
export function deletePermission(id) {
  return request({
    url: `/api/permissions/${id}`,
    method: 'delete',
  });
}

/**
 * 获取权限树
 * GET /api/permissions/tree
 */
export function fetchPermissionTree() {
  return request({
    url: '/api/permissions/tree',
    method: 'get',
  });
}

/**
 * 获取角色已关联的权限 ID 列表
 * GET /api/roles/{id}/permission-ids
 */
export function fetchRolePermissionIds(roleId) {
  return request({
    url: `/api/roles/${roleId}/permission-ids`,
    method: 'get',
  });
}

/**
 * 分配角色权限（全量覆盖）
 * PUT /api/roles/{id}/permissions
 */
export function assignRolePermissions(roleId, permissionIds) {
  return request({
    url: `/api/roles/${roleId}/permissions`,
    method: 'put',
    data: { permissionIds },
  });
}

/**
 * 获取用户的角色 ID 列表
 * GET /api/users/{id}/role-ids
 */
export function fetchUserRoleIds(userId) {
  return request({
    url: `/api/users/${userId}/role-ids`,
    method: 'get',
  });
}

/**
 * 分配用户角色（全量覆盖）
 * PUT /api/users/{id}/roles
 */
export function assignUserRoles(userId, roleIds) {
  return request({
    url: `/api/users/${userId}/roles`,
    method: 'put',
    data: { roleIds },
  });
}

/**
 * 获取当前用户可见菜单
 * GET /api/user/menus
 */
export function fetchUserMenus() {
  return request({
    url: '/api/user/menus',
    method: 'get',
  });
}

/**
 * 获取当前用户权限标识列表
 * GET /api/user/permissions
 */
export function fetchUserPermissions() {
  return request({
    url: '/api/user/permissions',
    method: 'get',
  });
}
