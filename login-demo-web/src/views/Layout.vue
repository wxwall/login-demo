<template>
  <el-container style="min-height: 100vh">
    <el-aside width="220px">
      <Sidebar />
    </el-aside>
    <el-container>
      <el-header class="layout-header">
        <span class="header-title">系统管理</span>
        <div class="header-right">
          <span class="user-info">
            欢迎，{{ currentUser?.nickname || currentUser?.username || '' }}
          </span>
          <el-button
            type="danger"
            size="small"
            :loading="loggingOut"
            @click="handleLogout"
          >
            退出登录
          </el-button>
        </div>
      </el-header>
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import { mapState, mapActions } from 'pinia';
import { useUserStore } from '@/stores/user';
import { usePermissionStore } from '@/stores/permission';
import Sidebar from '@/components/Sidebar.vue';

export default {
  name: 'Layout',
  components: {
    Sidebar,
  },
  data() {
    return {
      loggingOut: false,
    };
  },
  computed: {
    ...mapState(useUserStore, {
      currentUser: 'user',
    }),
  },
  methods: {
    ...mapActions(useUserStore, ['logout']),
    ...mapActions(usePermissionStore, ['clearPermissions']),
    async handleLogout() {
      this.loggingOut = true;
      try {
        await this.logout();
        this.clearPermissions();
        this.$message.success('已退出登录');
        this.$router.push('/login');
      } catch (e) {
        this.$message.error(e.message || '退出失败');
      } finally {
        this.loggingOut = false;
      }
    },
  },
};
</script>

<style scoped>
.layout-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  border-bottom: 1px solid #dcdfe6;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}
.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}
.user-info {
  color: #606266;
  font-size: 14px;
}
.layout-main {
  background: #f0f2f5;
}
</style>
