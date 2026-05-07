<template>
  <div class="system-role-container">
    <el-card>
      <!-- 搜索与操作栏 -->
      <div class="search-area">
        <el-input
          v-model.trim="searchName"
          placeholder="角色名称"
          clearable
          style="width: 200px"
          @keyup.enter="handleSearch"
        />
        <el-select
          v-model="searchStatus"
          placeholder="状态筛选"
          clearable
          style="width: 140px"
          @change="handleSearch"
        >
          <el-option label="启用" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button type="primary" style="margin-left: auto" @click="openCreateDialog" v-if="hasPerm('role:create')">新增角色</el-button>
      </div>

      <!-- 角色列表 -->
      <div v-loading="loading" style="margin-top: 16px">
        <el-table
          v-if="tableReady"
          :data="roleList"
          stripe
          style="width: 100%"
          header-row-class-name="table-header"
        >
          <el-table-column type="index" label="序号" width="60" :index="indexMethod" />
          <el-table-column prop="name" label="角色名称" width="160" />
          <el-table-column prop="code" label="角色编码" width="200" />
          <el-table-column prop="sort" label="排序" width="80" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
                {{ scope.row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip />
          <el-table-column prop="createTime" label="创建时间" width="170" />
          <el-table-column label="操作" width="300" fixed="right">
            <template #default="scope">
              <el-button type="primary" size="small" link @click="openEditDialog(scope.row)" v-if="hasPerm('role:edit')">编辑</el-button>
              <el-button type="primary" size="small" link @click="handleAssignPermission(scope.row)" v-if="hasPerm('role:assign-permission')">分配权限</el-button>
              <el-button
                type="warning"
                size="small"
                link
                :disabled="scope.row.code === 'ROLE_SUPER_ADMIN'"
                @click="handleToggleStatus(scope.row)"
                v-if="hasPerm('role:edit')"
              >
                {{ scope.row.status === 1 ? '禁用' : '启用' }}
              </el-button>
              <el-button
                type="danger"
                size="small"
                link
                :disabled="isPresetRole(scope.row.code)"
                @click="handleDelete(scope.row)"
                v-if="hasPerm('role:delete')"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 分页 -->
      <div class="pagination-area" v-if="pagination.total > 0">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
          :current-page="pagination.pageNum"
          :page-sizes="[10, 20, 50]"
          :page-size="pagination.pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
        />
      </div>
    </el-card>

    <!-- 创建/编辑角色对话框 -->
    <el-dialog
      :title="isEditing ? '编辑角色' : '新增角色'"
      v-model="dialogVisible"
      width="500px"
      :close-on-click-modal="false"
      @closed="handleDialogClosed"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
        label-position="right"
      >
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入角色名称，1-20字符" maxlength="20" />
        </el-form-item>
        <el-form-item label="角色编码" prop="code">
          <el-input
            v-model="form.code"
            :disabled="isEditing"
            placeholder="格式 ROLE_ + 大写英文"
            maxlength="50"
          />
          <div class="form-tip" v-if="!isEditing">创建后不可修改，格式：ROLE_ + 大写英文</div>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            placeholder="备注信息（选填），最多200字符"
            maxlength="200"
            show-word-limit
            :rows="3"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配权限对话框 -->
    <el-dialog
      title="分配权限"
      v-model="permDialogVisible"
      width="400px"
      :close-on-click-modal="false"
      @opened="handlePermDialogOpened"
      @closed="handlePermDialogClosed"
    >
      <div v-loading="permLoading">
        <el-tree
          ref="permTreeRef"
          :data="permTreeData"
          :props="permTreeProps"
          show-checkbox
          node-key="id"
          default-expand-all
          :check-strictly="false"
          :key="'perm-tree-' + permTreeKey"
        />
      </div>
      <template #footer>
        <el-button @click="permDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="permSubmitting" @click="handleSavePerm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { fetchRolePage, fetchRoleDetail, createRole, updateRole, deleteRole, updateRoleStatus } from '@/api/role';
import { fetchPermissionTree, fetchRolePermissionIds, assignRolePermissions } from '@/api/permission';
import { hasPerm } from '@/utils/permission';

const PRESET_ROLES = ['ROLE_SUPER_ADMIN', 'ROLE_ADMIN', 'ROLE_USER'];

export default {
  name: 'SystemRole',
  data() {
    return {
      // 搜索
      searchName: '',
      searchStatus: null,
      // 列表
      loading: false,
      roleList: [],
      tableReady: false,
      pagination: {
        pageNum: 1,
        pageSize: 10,
        total: 0,
      },
      // 表单
      dialogVisible: false,
      isEditing: false,
      editingId: null,
      submitting: false,
      form: {
        name: '',
        code: '',
        status: 1,
        sort: 0,
        remark: '',
      },
      formRules: {
        name: [
          { required: true, message: '请输入角色名称', trigger: 'blur' },
          { min: 1, max: 20, message: '角色名称为 1-20 个字符', trigger: 'blur' },
        ],
        code: [
          { required: true, message: '请输入角色编码', trigger: 'blur' },
          {
            pattern: /^ROLE_[A-Z][A-Z0-9_]*$/,
            message: '格式：ROLE_ + 大写英文，如 ROLE_ADMIN',
            trigger: 'blur',
          },
        ],
        status: [
          { required: true, message: '请选择状态', trigger: 'change' },
        ],
        remark: [
          { max: 200, message: '备注不超过 200 字符', trigger: 'blur' },
        ],
      },
      // 权限分配
      permDialogVisible: false,
      permLoading: false,
      permSubmitting: false,
      currentRoleId: null,
      permTreeData: [],
      permTreeKey: 0,
      permTreeProps: {
        children: 'children',
        label: 'name',
      },
    };
  },
  methods: {
    hasPerm,
    isPresetRole(code) {
      return PRESET_ROLES.includes(code);
    },
    indexMethod(index) {
      return index + 1 + (this.pagination.pageNum - 1) * this.pagination.pageSize;
    },
    // 加载角色列表
    async loadData(pageNum, pageSize) {
      this.loading = true;
      this.tableReady = false;
      try {
        const params = { pageNum, pageSize };
        if (this.searchName) {
          params.name = this.searchName;
        }
        if (this.searchStatus !== null && this.searchStatus !== '') {
          params.status = this.searchStatus;
        }
        const data = await fetchRolePage(params);
        this.roleList = data.list || [];
        this.pagination = {
          pageNum: data.pageNum || pageNum,
          pageSize: data.pageSize || pageSize,
          total: data.total || 0,
        };
        await this.$nextTick();
        this.tableReady = true;
      } catch (e) {
        this.$message.error(e.message || '获取角色列表失败');
      } finally {
        this.loading = false;
      }
    },
    handleSearch() {
      this.loadData(1, this.pagination.pageSize);
    },
    handlePageChange(page) {
      this.loadData(page, this.pagination.pageSize);
    },
    handleSizeChange(size) {
      this.loadData(1, size);
    },
    // 新增角色
    openCreateDialog() {
      this.isEditing = false;
      this.editingId = null;
      this.form = {
        name: '',
        code: '',
        status: 1,
        sort: 0,
        remark: '',
      };
      this.dialogVisible = true;
      this.$nextTick(() => {
        if (this.$refs.formRef) {
          this.$refs.formRef.clearValidate();
        }
      });
    },
    // 编辑角色
    async openEditDialog(row) {
      this.isEditing = true;
      this.editingId = row.id;
      try {
        const detail = await fetchRoleDetail(row.id);
        this.form = {
          name: detail.name,
          code: detail.code,
          status: detail.status,
          sort: detail.sort,
          remark: detail.remark || '',
        };
      } catch {
        this.form = {
          name: row.name,
          code: row.code,
          status: row.status,
          sort: row.sort,
          remark: row.remark || '',
        };
      }
      this.dialogVisible = true;
      this.$nextTick(() => {
        if (this.$refs.formRef) {
          this.$refs.formRef.clearValidate();
        }
      });
    },
    handleDialogClosed() {
      if (this.$refs.formRef) {
        this.$refs.formRef.resetFields();
      }
    },
    handleSubmit() {
      this.$refs.formRef.validate(async (valid) => {
        if (!valid) return;
        this.submitting = true;
        try {
          if (this.isEditing) {
            const data = {
              name: this.form.name,
              status: this.form.status,
              sort: this.form.sort,
              remark: this.form.remark,
            };
            await updateRole(this.editingId, data);
            this.$message.success('编辑角色成功');
          } else {
            await createRole({
              name: this.form.name,
              code: this.form.code,
              status: this.form.status,
              sort: this.form.sort,
              remark: this.form.remark,
            });
            this.$message.success('新增角色成功');
          }
          this.dialogVisible = false;
          this.loadData(this.pagination.pageNum, this.pagination.pageSize);
        } catch (e) {
          this.$message.error(e.message || (this.isEditing ? '编辑角色失败' : '新增角色失败'));
        } finally {
          this.submitting = false;
        }
      });
    },
    // 删除角色
    handleDelete(row) {
      this.$confirm(
        `确定要删除角色「${row.name}」吗？此操作不可恢复。`,
        '删除确认',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        }
      ).then(async () => {
        try {
          await deleteRole(row.id);
          this.$message.success('删除角色成功');
          this.loadData(this.pagination.pageNum, this.pagination.pageSize);
        } catch (e) {
          this.$message.error(e.message || '删除角色失败');
        }
      }).catch(() => {});
    },
    // 启用/禁用
    async handleToggleStatus(row) {
      const newStatus = row.status === 1 ? 0 : 1;
      const actionText = newStatus === 1 ? '启用' : '禁用';
      try {
        await updateRoleStatus(row.id, newStatus);
        this.$message.success(`${actionText}角色成功`);
        this.loadData(this.pagination.pageNum, this.pagination.pageSize);
      } catch (e) {
        this.$message.error(e.message || `${actionText}角色失败`);
      }
    },
    // 分配权限 - 打开对话框
    async handleAssignPermission(row) {
      this.currentRoleId = row.id;
      this.permDialogVisible = true;
    },
    async handlePermDialogOpened() {
      this.permLoading = true;
      this.permTreeKey++;
      try {
        const [tree, checkedIds] = await Promise.all([
          fetchPermissionTree(),
          fetchRolePermissionIds(this.currentRoleId),
        ]);
        this.permTreeData = tree || [];
        await this.$nextTick();
        await this.$nextTick();
        if (this.$refs.permTreeRef) {
          // 只传叶子节点 ID，父节点状态由级联逻辑自动推断
          const leafIds = this.collectLeafIds(this.permTreeData);
          const leafCheckedIds = (checkedIds || []).filter(id => leafIds.includes(id));
          this.$refs.permTreeRef.setCheckedKeys(leafCheckedIds);
        }
      } catch (e) {
        this.$message.error(e.message || '获取权限数据失败');
      } finally {
        this.permLoading = false;
      }
    },
    // 从树中收集所有叶子节点 ID
    collectLeafIds(nodes) {
      const ids = [];
      for (const node of nodes) {
        if (node.children && node.children.length > 0) {
          ids.push(...this.collectLeafIds(node.children));
        } else {
          ids.push(node.id);
        }
      }
      return ids;
    },
    handlePermDialogClosed() {
      this.currentRoleId = null;
    },
    async handleSavePerm() {
      if (!this.$refs.permTreeRef) return;
      this.permSubmitting = true;
      try {
        const checkedKeys = this.$refs.permTreeRef.getCheckedKeys();
        const halfCheckedKeys = this.$refs.permTreeRef.getHalfCheckedKeys();
        const allCheckedIds = [...checkedKeys, ...halfCheckedKeys];
        await assignRolePermissions(this.currentRoleId, allCheckedIds);
        this.$message.success('权限分配成功');
        this.permDialogVisible = false;
      } catch (e) {
        this.$message.error(e.message || '权限分配失败');
      } finally {
        this.permSubmitting = false;
      }
    },
  },
  mounted() {
    this.loadData(1, 10);
  },
};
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
.form-tip {
  font-size: 12px;
  color: #909399;
  line-height: 1.4;
  margin-top: 4px;
}
</style>
