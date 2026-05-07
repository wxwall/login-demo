import request from './request';

/**
 * 角色分页列表
 * GET /api/roles/page
 */
export function fetchRolePage(params) {
  return request({
    url: '/api/roles/page',
    method: 'get',
    params,
  });
}

/**
 * 角色详情
 * GET /api/roles/{id}
 */
export function fetchRoleDetail(id) {
  return request({
    url: `/api/roles/${id}`,
    method: 'get',
  });
}

/**
 * 创建角色
 * POST /api/roles
 */
export function createRole(data) {
  return request({
    url: '/api/roles',
    method: 'post',
    data,
  });
}

/**
 * 更新角色
 * PUT /api/roles/{id}
 */
export function updateRole(id, data) {
  return request({
    url: `/api/roles/${id}`,
    method: 'put',
    data,
  });
}

/**
 * 删除角色
 * DELETE /api/roles/{id}
 */
export function deleteRole(id) {
  return request({
    url: `/api/roles/${id}`,
    method: 'delete',
  });
}

/**
 * 修改角色状态
 * PUT /api/roles/{id}/status
 */
export function updateRoleStatus(id, status) {
  return request({
    url: `/api/roles/${id}/status`,
    method: 'put',
    data: { status },
  });
}
