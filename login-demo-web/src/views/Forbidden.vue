<template>
  <div class="forbidden-container">
    <el-card class="forbidden-card" shadow="always">
      <div class="forbidden-content">
        <div class="forbidden-code">403</div>
        <h2 class="forbidden-title">权限不足</h2>
        <p class="forbidden-desc">您没有访问该页面的权限，请联系管理员。</p>
        <el-button type="primary" @click="$router.push('/home')">返回首页</el-button>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'Forbidden',
};
</script>

<style scoped>
.forbidden-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: #f0f2f5;
}
.forbidden-card {
  width: 420px;
}
.forbidden-content {
  text-align: center;
  padding: 20px 0;
}
.forbidden-code {
  font-size: 72px;
  font-weight: 700;
  color: #409eff;
  line-height: 1;
  margin-bottom: 16px;
}
.forbidden-title {
  font-size: 24px;
  color: #303133;
  margin: 0 0 12px 0;
}
.forbidden-desc {
  font-size: 14px;
  color: #909399;
  margin: 0 0 24px 0;
}
</style>
