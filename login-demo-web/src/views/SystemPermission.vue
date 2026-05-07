<template>
  <div class="system-permission-container">
    <el-card>
      <!-- 搜索与操作栏 -->
      <div class="search-area">
        <el-input
          v-model.trim="searchName"
          placeholder="权限名称"
          clearable
          style="width: 200px"
          @keyup.enter="handleSearch"
        />
        <el-select
          v-model="searchType"
          placeholder="类型筛选"
          clearable
          style="width: 140px"
          @change="handleSearch"
        >
          <el-option label="目录" :value="1" />
          <el-option label="菜单" :value="2" />
          <el-option label="按钮" :value="3" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
        <el-button type="primary" style="margin-left: auto" @click="openCreateDialog" v-if="hasPerm('permission:create')">新增权限</el-button>
      </div>

      <!-- 权限列表 -->
      <div v-loading="loading" style="margin-top: 16px">
        <el-table
          v-if="tableReady"
          :data="permissionList"
          stripe
          style="width: 100%"
          header-row-class-name="table-header"
        >
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="name" label="名称" width="150" />
          <el-table-column prop="code" label="权限标识" width="180" />
          <el-table-column label="类型" width="90">
            <template #default="scope">
              {{ typeMap[scope.row.type] || scope.row.type }}
            </template>
          </el-table-column>
          <el-table-column prop="parentName" label="父级名称" width="130" />
          <el-table-column prop="path" label="路由路径" width="160" />
          <el-table-column prop="icon" label="图标" width="100" />
          <el-table-column prop="sort" label="排序" width="70" />
          <el-table-column label="状态" width="90">
            <template #default="scope">
              <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
                {{ scope.row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="170" />
          <el-table-column label="操作" width="160" fixed="right">
            <template #default="scope">
              <el-button type="primary" size="small" link @click="openEditDialog(scope.row)" v-if="hasPerm('permission:edit')">编辑</el-button>
              <el-button
                type="danger"
                size="small"
                link
                @click="handleDelete(scope.row)"
                v-if="hasPerm('permission:delete')"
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

    <!-- 创建/编辑权限对话框 -->
    <el-dialog
      :title="isEditing ? '编辑权限' : '新增权限'"
      v-model="dialogVisible"
      width="550px"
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
        <el-form-item label="权限名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入权限名称，1-20字符" maxlength="20" />
        </el-form-item>
        <el-form-item label="权限标识" prop="code">
          <el-input v-model="form.code" placeholder="如 permission:create，全局唯一" maxlength="50" />
        </el-form-item>
        <el-form-item label="权限类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="目录" :value="1" />
            <el-option label="菜单" :value="2" />
            <el-option label="按钮" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="父级权限" prop="parentId">
          <el-tree-select
            :data="parentTreeData"
            :props="{ label: 'name', children: 'children' }"
            node-key="id"
            v-model="form.parentId"
            placeholder="请选择父级权限"
            check-strictly
            clearable
            filterable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="路由路径" prop="path" v-if="form.type === 2">
          <el-input v-model="form.path" placeholder="如 /system/permission" maxlength="100" />
        </el-form-item>
        <el-form-item label="图标" prop="icon" v-if="form.type === 1 || form.type === 2">
          <el-input v-model="form.icon" placeholder="图标名称，如 Lock" maxlength="50" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch
            v-model="form.status"
            :active-value="1"
            :inactive-value="0"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import {
  fetchPermissionPage,
  fetchPermissionDetail,
  createPermission,
  updatePermission,
  deletePermission,
  fetchPermissionTree,
} from '@/api/permission';
import { hasPerm } from '@/utils/permission';

const TYPE_MAP = { 1: '目录', 2: '菜单', 3: '按钮' };

export default {
  name: 'SystemPermission',
  data() {
    const validatePath = (rule, value, callback) => {
      if (this.form.type === 2 && !value) {
        callback(new Error('菜单类型时路由路径为必填'));
      } else {
        callback();
      }
    };
    return {
      typeMap: TYPE_MAP,
      // 搜索
      searchName: '',
      searchType: null,
      // 列表
      loading: false,
      permissionList: [],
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
        type: null,
        parentId: null,
        path: '',
        icon: '',
        sort: 0,
        status: 1,
      },
      formRules: {
        name: [
          { required: true, message: '请输入权限名称', trigger: 'blur' },
          { min: 1, max: 20, message: '权限名称为 1-20 个字符', trigger: 'blur' },
        ],
        code: [
          { required: true, message: '请输入权限标识', trigger: 'blur' },
          { max: 50, message: '权限标识不超过 50 字符', trigger: 'blur' },
        ],
        type: [
          { required: true, message: '请选择权限类型', trigger: 'change' },
        ],
        parentId: [
          { required: true, message: '请选择父级权限', trigger: 'change' },
        ],
        path: [
          { validator: validatePath, trigger: 'blur' },
        ],
      },
      // 父级权限树
      parentTreeData: [],
    };
  },
  methods: {
    hasPerm,
    indexMethod(index) {
      return index + 1 + (this.pagination.pageNum - 1) * this.pagination.pageSize;
    },
    // 加载权限列表
    async loadData(pageNum, pageSize) {
      this.loading = true;
      this.tableReady = false;
      try {
        const params = { pageNum, pageSize };
        if (this.searchName) {
          params.name = this.searchName;
        }
        if (this.searchType !== null && this.searchType !== '') {
          params.type = this.searchType;
        }
        const data = await fetchPermissionPage(params);
        this.permissionList = data.list || [];
        this.pagination = {
          pageNum: data.pageNum || pageNum,
          pageSize: data.pageSize || pageSize,
          total: data.total || 0,
        };
        await this.$nextTick();
        this.tableReady = true;
      } catch (e) {
        this.$message.error(e.message || '获取权限列表失败');
      } finally {
        this.loading = false;
      }
    },
    handleSearch() {
      this.loadData(1, this.pagination.pageSize);
    },
    handleReset() {
      this.searchName = '';
      this.searchType = null;
      this.loadData(1, this.pagination.pageSize);
    },
    handlePageChange(page) {
      this.loadData(page, this.pagination.pageSize);
    },
    handleSizeChange(size) {
      this.loadData(1, size);
    },
    // 加载权限树
    async loadPermissionTree() {
      try {
        const treeData = await fetchPermissionTree();
        this.parentTreeData = [{ id: 0, name: '顶级权限', children: treeData || [] }];
      } catch (e) {
        this.$message.error(e.message || '获取权限树失败');
        this.parentTreeData = [{ id: 0, name: '顶级权限', children: [] }];
      }
    },
    // 新增权限
    async openCreateDialog() {
      this.isEditing = false;
      this.editingId = null;
      this.form = {
        name: '',
        code: '',
        type: null,
        parentId: null,
        path: '',
        icon: '',
        sort: 0,
        status: 1,
      };
      this.dialogVisible = true;
      await this.loadPermissionTree();
      this.$nextTick(() => {
        if (this.$refs.formRef) {
          this.$refs.formRef.clearValidate();
        }
      });
    },
    // 编辑权限
    async openEditDialog(row) {
      this.isEditing = true;
      this.editingId = row.id;
      try {
        const detail = await fetchPermissionDetail(row.id);
        this.form = {
          name: detail.name,
          code: detail.code,
          type: detail.type,
          parentId: detail.parentId,
          path: detail.path || '',
          icon: detail.icon || '',
          sort: detail.sort,
          status: detail.status,
        };
      } catch {
        this.form = {
          name: row.name,
          code: row.code,
          type: row.type,
          parentId: row.parentId,
          path: row.path || '',
          icon: row.icon || '',
          sort: row.sort,
          status: row.status,
        };
      }
      this.dialogVisible = true;
      await this.loadPermissionTree();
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
          const data = {
            name: this.form.name,
            code: this.form.code,
            type: this.form.type,
            parentId: this.form.parentId,
            path: this.form.path || null,
            icon: this.form.icon || null,
            sort: this.form.sort,
            status: this.form.status,
          };
          if (this.isEditing) {
            await updatePermission(this.editingId, data);
            this.$message.success('编辑权限成功');
          } else {
            await createPermission(data);
            this.$message.success('新增权限成功');
          }
          this.dialogVisible = false;
          this.loadData(this.pagination.pageNum, this.pagination.pageSize);
        } catch (e) {
          this.$message.error(e.message || (this.isEditing ? '编辑权限失败' : '新增权限失败'));
        } finally {
          this.submitting = false;
        }
      });
    },
    // 删除权限
    handleDelete(row) {
      this.$confirm(
        `确定要删除权限「${row.name}」吗？此操作不可恢复。`,
        '删除确认',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        }
      ).then(async () => {
        try {
          await deletePermission(row.id);
          this.$message.success('删除权限成功');
          this.loadData(this.pagination.pageNum, this.pagination.pageSize);
        } catch (e) {
          this.$message.error(e.message || '删除权限失败');
        }
      }).catch(() => {});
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
</style>
