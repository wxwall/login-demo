import request from './request';

export function login(data) {
  return request({
    url: '/api/user/login',
    method: 'post',
    data,
  });
}

export function getCurrentUser() {
  return request({
    url: '/api/user/current',
    method: 'get',
  });
}

export function logout() {
  return request({
    url: '/api/user/logout',
    method: 'post',
  });
}

export function fetchUserList(params) {
  return request({
    url: '/api/users',
    method: 'get',
    params,
  });
}

export function createUser(data) {
  return request({
    url: '/api/user',
    method: 'post',
    data,
  });
}

export function updateUser(id, data) {
  return request({
    url: `/api/user/${id}`,
    method: 'put',
    data,
  });
}

export function fetchUserDetail(id) {
  return request({
    url: `/api/user/${id}`,
    method: 'get',
  });
}

export function deleteUser(id) {
  return request({
    url: `/api/user/${id}`,
    method: 'delete',
  });
}
