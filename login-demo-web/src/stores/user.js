import { defineStore } from 'pinia';
import {
  login as loginApi,
  getCurrentUser,
  logout as logoutApi,
  fetchUserList,
  createUser,
  updateUser,
  fetchUserDetail,
  deleteUser,
} from '@/api/user';

export const useUserStore = defineStore('user', {
  state: () => ({
    user: null,
    userList: [],
    pagination: {},
  }),
  getters: {
    isLoggedIn: (state) => state.user !== null,
    currentUser: (state) => state.user,
  },
  actions: {
    async login(credentials) {
      const user = await loginApi(credentials);
      this.user = user;
      return user;
    },
    async getCurrentUser() {
      try {
        const user = await getCurrentUser();
        this.user = user;
        return user;
      } catch {
        this.user = null;
        throw new Error('未登录');
      }
    },
    async logout() {
      await logoutApi();
      this.user = null;
    },
    async fetchUserList(params) {
      const data = await fetchUserList(params);
      this.userList = data.items || [];
      this.pagination = {
        page: data.page || 1,
        size: data.size || 10,
        total: data.total || 0,
      };
      return data;
    },
    async createUser(requestData) {
      return await createUser(requestData);
    },
    async updateUser({ id, requestData }) {
      return await updateUser(id, requestData);
    },
    async fetchUserDetail(id) {
      return await fetchUserDetail(id);
    },
    async deleteUser(id) {
      return await deleteUser(id);
    },
  },
});
