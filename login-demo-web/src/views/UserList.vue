<template>
  <div class="user-list-container">
    <el-card>
      <div class="search-area">
        <el-input
          v-model.trim="keyword"
          placeholder="搜索用户名/昵称"
          clearable
          style="width: 240px"
          @keyup.enter="search"
        />
        <el-button type="primary" @click="search">搜索</el-button>
        <el-button type="primary" style="margin-left: auto" @click="openCreateDialog">新增用户</el-button>
      </div>

      <div v-loading="loading" style="margin-top: 16px">
        <el-table
          v-if="tableReady"
          :data="userList"
          stripe
          style="width: 100%"
          header-row-class-name="table-header"
        >
          <el-table-column
            type="index"
            label="序号"
            width="60"
            :index="indexMethod"
          />
          <el-table-column prop="id" label="用户ID" width="80" />
          <el-table-column prop="username" label="用户名" width="150" />
          <el-table-column prop="nickname" label="昵称" width="150" />
          <el-table-column prop="createTime" label="注册时间" width="180" />
          <el-table-column prop="updateTime" label="更新时间" width="180" />
          <el-table-column label="操作" width="260" fixed="right">
            <template #default="scope">
              <el-button type="primary" size="small" link @click="openEditDialog(scope.row)">编辑</el-button>
              <el-button type="warning" size="small" link @click="viewLoginLog(scope.row)">登录日志</el-button>
              <el-button type="danger" size="small" link @click="handleDelete(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="pagination-area" v-if="pagination.total">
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

    <!-- 新增用户弹窗 -->
    <el-dialog
      title="新增用户"
      v-model="createDialogVisible"
      width="500px"
      :close-on-click-modal="false"
      @closed="handleCreateDialogClosed"
    >
      <el-form
        ref="createFormRef"
        :model="createForm"
        :rules="createFormRules"
        label-width="80px"
        label-position="right"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="createForm.username" placeholder="请输入用户名，3-20个字符" maxlength="20" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="createForm.password" type="password" placeholder="请输入密码，6-30个字符" maxlength="30" show-password />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="createForm.nickname" placeholder="请输入昵称（选填）" maxlength="50" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="createSubmitting" @click="handleCreate">确定</el-button>
      </template>
    </el-dialog>

    <!-- 编辑用户弹窗 -->
    <el-dialog
      title="编辑用户"
      v-model="editDialogVisible"
      width="500px"
      :close-on-click-modal="false"
      @closed="handleEditDialogClosed"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editFormRules"
        label-width="80px"
        label-position="right"
      >
        <el-form-item label="用户名">
          <el-input v-model="editForm.username" disabled />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="editForm.nickname" placeholder="请输入昵称（选填）" maxlength="50" />
        </el-form-item>
        <el-form-item label="新密码" prop="password">
          <el-input v-model="editForm.password" type="password" placeholder="留空则不修改密码" maxlength="30" show-password />
        </el-form-item>
        <el-form-item label="分配角色" prop="roleIds">
          <el-select
            v-model="editForm.roleIds"
            multiple
            placeholder="请选择角色"
            style="width: 100%"
            :loading="roleLoading"
          >
            <el-option
              v-for="role in allRoles"
              :key="role.id"
              :label="role.name"
              :value="role.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="editSubmitting" @click="handleEdit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { mapState, mapActions } from 'pinia';
import { useUserStore } from '@/stores/user';
import { fetchRolePage } from '@/api/role';
import { fetchUserRoleIds, assignUserRoles } from '@/api/permission';

const USERNAME_PATTERN = /^[a-zA-Z0-9_]+$/

export default {
  name: 'UserList',
  data() {
    return {
      keyword: '',
      loading: false,
      tableReady: false,
      // 新增用户弹窗
      createDialogVisible: false,
      createSubmitting: false,
      createForm: {
        username: '',
        password: '',
        nickname: '',
      },
      createFormRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '用户名长度为 3-20 个字符', trigger: 'blur' },
          { pattern: USERNAME_PATTERN, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' },
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 30, message: '密码长度为 6-30 个字符', trigger: 'blur' },
        ],
        nickname: [
          { max: 50, message: '昵称不能超过 50 个字符', trigger: 'blur' },
        ],
      },
      // 编辑用户弹窗
      editDialogVisible: false,
      editSubmitting: false,
      editForm: {
        id: null,
        username: '',
        nickname: '',
        password: '',
        roleIds: [],
      },
      editFormRules: {
        nickname: [
          { max: 50, message: '昵称不能超过 50 个字符', trigger: 'blur' },
        ],
        password: [
          { min: 6, max: 30, message: '密码长度为 6-30 个字符', trigger: 'blur' },
        ],
      },
      // 角色分配
      allRoles: [],
      roleLoading: false,
    }
  },
  computed: {
    ...mapState(useUserStore, ['userList', 'pagination']),
  },
  methods: {
    ...mapActions(useUserStore, ['fetchUserList', 'createUser', 'updateUser', 'fetchUserDetail', 'deleteUser']),
    indexMethod(index) {
      return index + 1 + (this.pagination.page - 1) * this.pagination.size
    },
    async loadData(page, size) {
      this.loading = true
      this.tableReady = false
      try {
        const params = { page, size }
        if (this.keyword) {
          params.keyword = this.keyword
        }
        await this.fetchUserList(params)
        await this.$nextTick()
        this.tableReady = true
      } catch (e) {
        this.$message.error(e.message || '获取用户列表失败')
      } finally {
        this.loading = false
      }
    },
    search() {
      const size = this.pagination.size || 10
      this.loadData(1, size)
    },
    handlePageChange(page) {
      const size = this.pagination.size || 10
      this.loadData(page, size)
    },
    handleSizeChange(size) {
      this.loadData(1, size)
    },
    // 新增用户
    openCreateDialog() {
      this.createForm = {
        username: '',
        password: '',
        nickname: '',
      }
      this.createDialogVisible = true
      this.$nextTick(() => {
        if (this.$refs.createFormRef) {
          this.$refs.createFormRef.clearValidate()
        }
      })
    },
    handleCreateDialogClosed() {
      if (this.$refs.createFormRef) {
        this.$refs.createFormRef.resetFields()
      }
    },
    handleCreate() {
      this.$refs.createFormRef.validate(async (valid) => {
        if (!valid) return
        this.createSubmitting = true
        try {
          await this.createUser(this.createForm)
          this.$message.success('新增用户成功')
          this.createDialogVisible = false
          this.loadData(this.pagination.page || 1, this.pagination.size || 10)
        } catch (e) {
          this.$message.error(e.message || '新增用户失败')
        } finally {
          this.createSubmitting = false
        }
      })
    },
    // 编辑用户
    async openEditDialog(row) {
      this.editForm = {
        id: row.id,
        username: row.username,
        nickname: row.nickname || '',
        password: '',
        roleIds: [],
      }
      this.editDialogVisible = true
      // 加载所有角色列表（作为选项）
      if (this.allRoles.length === 0) {
        try {
          this.roleLoading = true
          const data = await fetchRolePage({ pageNum: 1, pageSize: 999 })
          this.allRoles = data.list || []
        } catch (e) {
          this.$message.error('获取角色列表失败')
        } finally {
          this.roleLoading = false
        }
      }
      // 加载当前用户已分配的角色
      try {
        const roleIds = await fetchUserRoleIds(row.id)
        this.editForm.roleIds = roleIds || []
      } catch (e) {
        this.$message.error(e.message || '获取用户角色失败')
      }
      this.$nextTick(() => {
        if (this.$refs.editFormRef) {
          this.$refs.editFormRef.clearValidate()
        }
      })
    },
    handleEditDialogClosed() {
      if (this.$refs.editFormRef) {
        this.$refs.editFormRef.resetFields()
      }
    },
    handleEdit() {
      this.$refs.editFormRef.validate(async (valid) => {
        if (!valid) return
        this.editSubmitting = true
        try {
          const requestData = {
            nickname: this.editForm.nickname || null,
          }
          if (this.editForm.password) {
            requestData.password = this.editForm.password
          }
          await this.updateUser({ id: this.editForm.id, requestData })
          // 保存角色分配
          await assignUserRoles(this.editForm.id, this.editForm.roleIds)
          this.$message.success('编辑用户成功')
          this.editDialogVisible = false
          this.loadData(this.pagination.page || 1, this.pagination.size || 10)
        } catch (e) {
          this.$message.error(e.message || '编辑用户失败')
        } finally {
          this.editSubmitting = false
        }
      })
    },
    viewLoginLog(row) {
      this.$router.push({ path: '/system/login-log', query: { username: row.username } })
    },
    // 删除用户
    handleDelete(row) {
      const nickname = row.nickname || row.username
      this.$confirm(
        `确定要删除用户 ${nickname} 吗？此操作不可恢复。`,
        '删除确认',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        }
      ).then(async () => {
        const currentPage = this.pagination.page || 1
        const currentSize = this.pagination.size || 10
        try {
          await this.deleteUser(row.id)
          this.$message.success('删除用户成功')
          await this.loadData(currentPage, currentSize)
          // 如果删除后当前页为空（只有一条记录且被删除），自动回退到上一页
          if (this.userList.length === 0 && currentPage > 1) {
            this.loadData(currentPage - 1, currentSize)
          }
        } catch (e) {
          this.$message.error(e.message || '删除用户失败')
        }
      }).catch(() => {
        // 用户取消操作，不做任何处理
      })
    },
  },
  mounted() {
    this.loadData(1, 10)
  },
}
</script>

<style scoped>
.search-area {
  display: flex;
  align-items: center;
  gap: 12px;
}
.pagination-area {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
