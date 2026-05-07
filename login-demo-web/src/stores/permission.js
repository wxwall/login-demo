import { defineStore } from 'pinia';
import {
  fetchUserMenus,
  fetchUserPermissions,
} from '@/api/permission';

export const usePermissionStore = defineStore('permission', {
  state: () => ({
    menus: [],
    permissionCodes: [],
  }),
  getters: {
    menuList: (state) => state.menus,
    permissionCodeList: (state) => state.permissionCodes,
  },
  actions: {
    async fetchUserMenus() {
      const menus = await fetchUserMenus();
      this.menus = menus;
      return menus;
    },
    async fetchUserPermissions() {
      const codes = await fetchUserPermissions();
      this.permissionCodes = codes;
      return codes;
    },
    async loadPermissions() {
      await Promise.all([
        this.fetchUserMenus(),
        this.fetchUserPermissions(),
      ]);
    },
    clearPermissions() {
      this.menus = [];
      this.permissionCodes = [];
    },
  },
});
