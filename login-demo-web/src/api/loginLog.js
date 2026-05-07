import request from './request';

export function fetchLoginLogs(params) {
  return request({
    url: '/api/users/login-logs',
    method: 'get',
    params,
  });
}

export function deleteLoginLog(id) {
  return request({
    url: `/api/users/login-log/${id}`,
    method: 'delete',
  });
}

export function clearAllLoginLogs() {
  return request({
    url: '/api/users/login-logs',
    method: 'delete',
  });
}
