<template>
  <div class="login-log-container">
    <el-card>
      <!-- 搜索栏 -->
      <div class="search-area">
        <el-input
          v-model.trim="searchForm.username"
          placeholder="用户名"
          clearable
          style="width: 160px"
          @keyup.enter="handleSearch"
        />
        <el-select
          v-model="searchForm.status"
          placeholder="登录结果"
          clearable
          style="width: 130px"
          @change="handleSearch"
        >
          <el-option label="成功" value="SUCCESS" />
          <el-option label="失败" value="FAIL" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="datetimerange"
          range-separator="至"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          value-format="yyyy-MM-dd HH:mm:ss"
          style="width: 360px"
          @change="handleSearch"
        />
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
        <el-button type="danger" style="margin-left: auto" @click="handleClearAll">清空日志</el-button>
      </div>

      <!-- 日志列表 -->
      <div v-loading="loading" style="margin-top: 16px">
        <el-table
          v-if="tableReady"
          :data="logList"
          stripe
          style="width: 100%"
          header-row-class-name="table-header"
        >
          <el-table-column type="index" label="序号" width="60" :index="indexMethod" />
          <el-table-column prop="username" label="用户名" width="120" />
          <el-table-column prop="ip" label="IP 地址" width="150" />
          <el-table-column label="登录结果" width="100">
            <template #default="scope">
              <el-tag v-if="scope.row.status === 'SUCCESS'" type="success" size="small">成功</el-tag>
              <el-tag v-else type="danger" size="small">失败</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="失败原因" min-width="200">
            <template #default="scope">
              <span>{{ scope.row.status === 'SUCCESS' ? '—' : scope.row.reason }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="登录时间" width="170" />
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="scope">
              <el-button type="danger" size="small" link @click="handleDelete(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 分页 -->
      <div class="pagination-area" v-if="pagination.total > 0">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
          :current-page="pagination.page"
          :page-sizes="[10, 20, 50]"
          :page-size="pagination.size"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
        />
      </div>
    </el-card>
  </div>
</template>

<script>
import { fetchLoginLogs, deleteLoginLog, clearAllLoginLogs } from '@/api/loginLog';

export default {
  name: 'LoginLog',
  data() {
    return {
      loading: false,
      tableReady: false,
      logList: [],
      pagination: {
        page: 1,
        size: 10,
        total: 0,
      },
      searchForm: {
        username: '',
        status: '',
      },
      dateRange: null,
    };
  },
  methods: {
    indexMethod(index) {
      return index + 1 + (this.pagination.page - 1) * this.pagination.size;
    },
    async loadData(page, size) {
      this.loading = true;
      this.tableReady = false;
      try {
        const params = { page, size };
        if (this.searchForm.username) {
          params.username = this.searchForm.username;
        }
        if (this.searchForm.status) {
          params.status = this.searchForm.status;
        }
        if (this.dateRange && this.dateRange.length === 2) {
          params.startTime = this.dateRange[0];
          params.endTime = this.dateRange[1];
        }
        const data = await fetchLoginLogs(params);
        this.logList = data.items || [];
        this.pagination = {
          page: data.page || page,
          size: data.size || size,
          total: data.total || 0,
        };
        await this.$nextTick();
        this.tableReady = true;
      } catch (e) {
        this.$message.error(e.message || '获取登录日志失败');
      } finally {
        this.loading = false;
      }
    },
    handleSearch() {
      this.loadData(1, this.pagination.size);
    },
    handleReset() {
      this.searchForm = { username: '', status: '' };
      this.dateRange = null;
      this.loadData(1, this.pagination.size);
    },
    handlePageChange(page) {
      this.loadData(page, this.pagination.size);
    },
    handleSizeChange(size) {
      this.loadData(1, size);
    },
    handleDelete(row) {
      this.$confirm(
        `确定要删除该条登录日志吗？`,
        '删除确认',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        }
      ).then(async () => {
        try {
          await deleteLoginLog(row.id);
          this.$message.success('删除成功');
          this.loadData(this.pagination.page, this.pagination.size);
        } catch (e) {
          this.$message.error(e.message || '删除失败');
        }
      }).catch(() => {});
    },
    handleClearAll() {
      this.$confirm(
        '确定要清空所有登录日志吗？此操作不可恢复。',
        '清空确认',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        }
      ).then(async () => {
        try {
          await clearAllLoginLogs();
          this.$message.success('清空成功');
          this.loadData(1, this.pagination.size);
        } catch (e) {
          this.$message.error(e.message || '清空失败');
        }
      }).catch(() => {});
    },
  },
  mounted() {
    if (this.$route.query.username) {
      this.searchForm.username = this.$route.query.username;
    }
    this.loadData(1, 10);
  },
};
</script>

<style scoped>
.search-area {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}
.pagination-area {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
