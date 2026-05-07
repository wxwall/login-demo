<template>
  <div class="sidebar-container">
    <div class="sidebar-logo">
      <span class="logo-text">后台管理系统</span>
    </div>
    <el-menu
      :default-active="currentPath"
      :default-openeds="defaultOpeneds"
      :router="false"
      background-color="#304156"
      text-color="#bfcbd9"
      active-text-color="#409eff"
      @select="handleSelect"
    >
      <template v-for="item in menuData">
        <sidebar-menu-item
          v-if="item.children && item.children.length > 0"
          :key="item.path"
          :item="item"
        />
        <el-menu-item
          v-else
          :key="item.path"
          :index="item.path"
        >
          <el-icon><component :is="getIcon(item.icon)" /></el-icon>
          <template #title>{{ item.name }}</template>
        </el-menu-item>
      </template>
    </el-menu>
  </div>
</template>

<script>
import { mapState } from 'pinia';
import { usePermissionStore } from '@/stores/permission';
import * as ElementPlusIconsVue from '@element-plus/icons-vue';
import SidebarMenuItem from './SidebarMenuItem.vue';

export default {
  name: 'Sidebar',
  components: {
    SidebarMenuItem,
  },
  computed: {
    ...mapState(usePermissionStore, {
      menuData: 'menus',
    }),
    currentPath() {
      return this.$route.path;
    },
    defaultOpeneds() {
      const openeds = [];
      this.menuData.forEach((item) => {
        if (item.children && item.children.length > 0) {
          const hasActiveChild = this.hasActiveChild(item, this.$route.path);
          if (hasActiveChild) {
            openeds.push(item.path);
          }
        }
      });
      return openeds;
    },
  },
  methods: {
    getIcon(iconName) {
      return ElementPlusIconsVue[iconName];
    },
    hasActiveChild(menu, currentPath) {
      if (menu.path === currentPath) return true;
      if (menu.children && menu.children.length > 0) {
        return menu.children.some((child) => this.hasActiveChild(child, currentPath));
      }
      return false;
    },
    handleSelect(index) {
      if (index && index !== this.$route.path) {
        this.$router.push(index);
      }
    },
  },
};
</script>

<style scoped>
.sidebar-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  background-color: #304156;
}
.sidebar-logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}
.logo-text {
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  letter-spacing: 1px;
}
.el-menu {
  border-right: none;
}
</style>
