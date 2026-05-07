import axios from 'axios';
import { API_BASE_URL } from '@/config';

const request = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  withCredentials: true,
});

request.interceptors.request.use(
  (config) => {
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

request.interceptors.response.use(
  (response) => {
    const body = response.data;
    // 兼容两种响应格式：result: 'SUCCESS' 或 code: 200
    if (body.result === 'SUCCESS') {
      return body.data;
    }
    if (body.code === 200) {
      return body.data;
    }
    return Promise.reject(new Error(body.msg || body.message || '请求失败'));
  },
  (error) => {
    if (error.response) {
      return Promise.reject(new Error(`服务器错误: ${error.response.status}`));
    }
    if (error.code === 'ECONNABORTED') {
      return Promise.reject(new Error('请求超时，请稍后重试'));
    }
    return Promise.reject(new Error('网络异常，请检查网络连接'));
  }
);

export default request;
