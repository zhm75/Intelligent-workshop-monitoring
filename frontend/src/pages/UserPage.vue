<!-- 用户管理页面 -->
<template>
  <div class="user-page">
    <!-- 页面标题 -->
    <div class="page-header fade-in">
      <div class="header-title">
        <h2>用户管理</h2>
        <span class="subtitle">管理系统用户账号和权限</span>
      </div>
      <button class="btn btn--primary" @click="handleAdd">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="12" y1="5" x2="12" y2="19"/>
          <line x1="5" y1="12" x2="19" y2="12"/>
        </svg>
        新增用户
      </button>
    </div>

    <!-- 搜索和筛选 -->
    <div class="filter-bar slide-up">
      <NInput v-model:value="searchKeyword" placeholder="搜索用户名或姓名" clearable style="width: 240px">
        <template #prefix>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="width: 16px; height: 16px; color: #64748B">
            <circle cx="11" cy="11" r="8"/>
            <path d="m21 21-4.35-4.35"/>
          </svg>
        </template>
      </NInput>
      <NSelect v-model:value="filterRole" :options="roleFilterOptions" placeholder="角色筛选" clearable style="width: 150px" />
      <NSelect v-model:value="filterStatus" :options="statusFilterOptions" placeholder="状态筛选" clearable style="width: 150px" />
    </div>

    <!-- 用户列表表格 -->
    <div class="table-container slide-up">
      <NDataTable
        :columns="columns"
        :data="filteredUsers"
        :loading="loading"
        :pagination="pagination"
        :row-key="(row: User) => row.id"
      />
    </div>

    <!-- 新增/编辑用户弹窗 -->
    <NModal v-model:show="showModal" preset="card" :title="modalTitle" style="width: 500px">
      <NForm ref="formRef" :model="formData" :rules="formRules" label-placement="left" label-width="80">
        <NFormItem label="用户名" path="username">
          <NInput v-model:value="formData.username" placeholder="请输入用户名" :disabled="isEdit" />
        </NFormItem>
        <NFormItem v-if="!isEdit" label="密码" path="password">
          <NInput v-model:value="formData.password" type="password" placeholder="请输入密码" show-password-on="click" />
        </NFormItem>
        <NFormItem label="真实姓名" path="realName">
          <NInput v-model:value="formData.realName" placeholder="请输入真实姓名" />
        </NFormItem>
        <NFormItem label="角色" path="role">
          <NSelect v-model:value="formData.role" :options="roleOptions" placeholder="请选择角色" />
        </NFormItem>
      </NForm>
      <template #footer>
        <div class="modal-footer">
          <button class="btn btn--secondary" @click="showModal = false">取消</button>
          <button class="btn btn--primary" @click="handleSubmit">确定</button>
        </div>
      </template>
    </NModal>

    <!-- 重置密码弹窗 -->
    <NModal v-model:show="showResetModal" preset="card" title="重置密码" style="width: 400px">
      <NForm ref="resetFormRef" :model="resetFormData" :rules="resetFormRules" label-placement="left" label-width="80">
        <NFormItem label="新密码" path="newPassword">
          <NInput v-model:value="resetFormData.newPassword" type="password" placeholder="请输入新密码" show-password-on="click" />
        </NFormItem>
        <NFormItem label="确认密码" path="confirmPassword">
          <NInput v-model:value="resetFormData.confirmPassword" type="password" placeholder="请再次输入密码" show-password-on="click" />
        </NFormItem>
      </NForm>
      <template #footer>
        <div class="modal-footer">
          <button class="btn btn--secondary" @click="showResetModal = false">取消</button>
          <button class="btn btn--primary" @click="handleResetPassword">确定</button>
        </div>
      </template>
    </NModal>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, h } from 'vue'
import { NDataTable, NModal, NForm, NFormItem, NInput, NSelect, NTag, NSwitch, useMessage, useDialog, type FormInst, type DataTableColumns } from 'naive-ui'
import { userApi, type User, type CreateUserRequest, type UpdateUserRequest } from '@/api/user'

const message = useMessage()
const dialog = useDialog()

// 用户列表数据
const users = ref<User[]>([])
const loading = ref(false)

// 搜索和筛选
const searchKeyword = ref('')
const filterRole = ref<string | null>(null)
const filterStatus = ref<boolean | null>(null)

// 弹窗状态
const showModal = ref(false)
const isEdit = ref(false)
const editingUserId = ref<number | null>(null)
const formRef = ref<FormInst | null>(null)

// 重置密码弹窗
const showResetModal = ref(false)
const resetUserId = ref<number | null>(null)
const resetFormRef = ref<FormInst | null>(null)

// 表单数据
const formData = ref({
  username: '',
  password: '',
  realName: '',
  role: 'OPERATOR' as 'ADMIN' | 'OPERATOR' | 'MANAGER'
})

// 重置密码表单
const resetFormData = ref({
  newPassword: '',
  confirmPassword: ''
})

// 分页配置
const pagination = {
  pageSize: 10
}

// 角色选项
const roleOptions = [
  { label: '管理员', value: 'ADMIN' },
  { label: '操作员', value: 'OPERATOR' },
  { label: '管理者', value: 'MANAGER' }
]

// 角色筛选选项
const roleFilterOptions = [
  { label: '全部角色', value: null },
  { label: '管理员', value: 'ADMIN' },
  { label: '操作员', value: 'OPERATOR' },
  { label: '管理者', value: 'MANAGER' }
]

// 状态筛选选项
const statusFilterOptions = [
  { label: '全部状态', value: null },
  { label: '已启用', value: true },
  { label: '已禁用', value: false }
]

// 角色显示映射
const roleMap: Record<string, { label: string; type: 'success' | 'info' | 'warning' }> = {
  ADMIN: { label: '管理员', type: 'success' },
  OPERATOR: { label: '操作员', type: 'info' },
  MANAGER: { label: '管理者', type: 'warning' }
}

// 表单验证规则
const formRules = {
  username: { required: true, message: '请输入用户名', trigger: 'blur' },
  password: { required: true, message: '请输入密码', trigger: 'blur' },
  realName: { required: true, message: '请输入真实姓名', trigger: 'blur' },
  role: { required: true, message: '请选择角色', trigger: 'change' }
}

// 重置密码验证规则
const resetFormRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (_rule: unknown, value: string) => {
        return value === resetFormData.value.newPassword
      },
      message: '两次输入的密码不一致',
      trigger: 'blur'
    }
  ]
}

// 弹窗标题
const modalTitle = computed(() => isEdit.value ? '编辑用户' : '新增用户')

// 过滤后的用户列表
const filteredUsers = computed(() => {
  return users.value.filter(user => {
    // 关键词搜索
    if (searchKeyword.value) {
      const keyword = searchKeyword.value.toLowerCase()
      if (!user.username.toLowerCase().includes(keyword) && 
          !user.realName.toLowerCase().includes(keyword)) {
        return false
      }
    }
    // 角色筛选
    if (filterRole.value && user.role !== filterRole.value) {
      return false
    }
    // 状态筛选
    if (filterStatus.value !== null && user.enabled !== filterStatus.value) {
      return false
    }
    return true
  })
})

// 表格列定义
const columns: DataTableColumns<User> = [
  { 
    title: 'ID', 
    key: 'id', 
    width: 70,
    align: 'center'
  },
  { 
    title: '用户名', 
    key: 'username', 
    width: 130,
    render: (row) => h('span', { class: 'username-cell' }, row.username)
  },
  { 
    title: '真实姓名', 
    key: 'realName', 
    width: 120,
    render: (row) => h('span', { class: 'realname-cell' }, row.realName)
  },
  {
    title: '角色',
    key: 'role',
    width: 110,
    align: 'center',
    render: (row) => {
      const role = roleMap[row.role]
      return h(NTag, { 
        type: role.type, 
        size: 'small',
        round: true,
        bordered: false
      }, { default: () => role.label })
    }
  },
  {
    title: '状态',
    key: 'enabled',
    width: 90,
    align: 'center',
    render: (row) => {
      // admin用户不允许禁用
      const disabled = row.username === 'admin'
      return h(NSwitch, {
        value: row.enabled,
        disabled,
        size: 'small',
        onUpdateValue: (value: boolean) => handleToggleStatus(row, value)
      })
    }
  },
  {
    title: '创建时间',
    key: 'createdAt',
    width: 170,
    render: (row) => h('span', { class: 'time-cell' }, formatDate(row.createdAt))
  },
  {
    title: '操作',
    key: 'actions',
    width: 140,
    align: 'center',
    render: (row) => {
      const buttons = []
      
      // 编辑按钮
      buttons.push(
        h('button', {
          class: 'action-btn',
          title: '编辑',
          style: { '--hover-color': '#007AFF' },
          onClick: () => handleEdit(row)
        }, [
          h('svg', { 
            viewBox: '0 0 24 24', 
            fill: 'none', 
            stroke: 'currentColor', 
            'stroke-width': '2',
            style: 'width:16px;height:16px'
          }, [
            h('path', { d: 'M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7' }),
            h('path', { d: 'M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z' })
          ])
        ])
      )
      
      // 重置密码按钮
      buttons.push(
        h('button', {
          class: 'action-btn',
          title: '重置密码',
          style: { '--hover-color': '#F59E0B' },
          onClick: () => openResetModal(row)
        }, [
          h('svg', { 
            viewBox: '0 0 24 24', 
            fill: 'none', 
            stroke: 'currentColor', 
            'stroke-width': '2',
            style: 'width:16px;height:16px'
          }, [
            h('rect', { x: '3', y: '11', width: '18', height: '11', rx: '2', ry: '2' }),
            h('path', { d: 'M7 11V7a5 5 0 0 1 10 0v4' })
          ])
        ])
      )
      
      // 删除按钮（admin不显示）
      if (row.username !== 'admin') {
        buttons.push(
          h('button', {
            class: 'action-btn action-btn--delete',
            title: '删除',
            onClick: () => handleDelete(row)
          }, [
            h('svg', { 
              viewBox: '0 0 24 24', 
              fill: 'none', 
              stroke: 'currentColor', 
              'stroke-width': '2',
              style: 'width:16px;height:16px'
            }, [
              h('polyline', { points: '3 6 5 6 21 6' }),
              h('path', { d: 'M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2' })
            ])
          ])
        )
      }
      
      return h('div', { class: 'action-buttons' }, buttons)
    }
  }
]

// 格式化日期
function formatDate(dateStr: string): string {
  if (!dateStr) return '未知'
  try {
    const date = new Date(dateStr)
    if (isNaN(date.getTime())) return '未知'
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    })
  } catch {
    return '未知'
  }
}

// 加载用户列表
async function loadUsers() {
  loading.value = true
  try {
    users.value = await userApi.getAll()
  } catch (e) {
    message.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

// 新增用户
function handleAdd() {
  isEdit.value = false
  editingUserId.value = null
  formData.value = { username: '', password: '', realName: '', role: 'OPERATOR' }
  showModal.value = true
}

// 编辑用户
function handleEdit(user: User) {
  isEdit.value = true
  editingUserId.value = user.id
  formData.value = {
    username: user.username,
    password: '',
    realName: user.realName,
    role: user.role
  }
  showModal.value = true
}

// 提交表单
async function handleSubmit() {
  try {
    await formRef.value?.validate()
    
    if (isEdit.value && editingUserId.value) {
      // 更新用户
      const updateData: UpdateUserRequest = {
        realName: formData.value.realName,
        role: formData.value.role
      }
      await userApi.update(editingUserId.value, updateData)
      message.success('更新成功')
    } else {
      // 创建用户
      const createData: CreateUserRequest = {
        username: formData.value.username,
        password: formData.value.password,
        realName: formData.value.realName,
        role: formData.value.role
      }
      await userApi.create(createData)
      message.success('创建成功')
    }
    
    showModal.value = false
    loadUsers()
  } catch (e) {
    // 验证失败或API错误
  }
}

// 切换用户状态
async function handleToggleStatus(user: User, enabled: boolean) {
  try {
    await userApi.toggleStatus(user.id, enabled)
    message.success(enabled ? '已启用' : '已禁用')
    loadUsers()
  } catch (e) {
    message.error('操作失败')
  }
}

// 删除用户
function handleDelete(user: User) {
  dialog.warning({
    title: '确认删除',
    content: `确定要删除用户「${user.realName}」吗？此操作不可恢复。`,
    positiveText: '确定删除',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await userApi.delete(user.id)
        message.success('删除成功')
        loadUsers()
      } catch (e) {
        message.error('删除失败')
      }
    }
  })
}

// 打开重置密码弹窗
function openResetModal(user: User) {
  resetUserId.value = user.id
  resetFormData.value = { newPassword: '', confirmPassword: '' }
  showResetModal.value = true
}

// 重置密码
async function handleResetPassword() {
  try {
    await resetFormRef.value?.validate()
    
    if (resetUserId.value) {
      await userApi.resetPassword(resetUserId.value, resetFormData.value.newPassword)
      message.success('密码重置成功')
      showResetModal.value = false
    }
  } catch (e) {
    // 验证失败或API错误
  }
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.user-page {
  min-height: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-6);
}

.header-title h2 {
  font-size: 1.25rem;
  font-weight: 600;
  color: #F1F5F9;
  margin: 0 0 4px 0;
}

.subtitle {
  font-size: 0.875rem;
  color: #64748B;
}

.btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn svg {
  width: 18px;
  height: 18px;
}

.btn--primary {
  background: linear-gradient(135deg, #007AFF, #0056CC);
  color: white;
  border: none;
}

.btn--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px #007AFF40;
}

.btn--secondary {
  background: #1E293B;
  color: #E2E8F0;
  border: 1px solid #334155;
}

.btn--secondary:hover {
  background: #334155;
}

/* 筛选栏 */
.filter-bar {
  display: flex;
  gap: 16px;
  margin-bottom: var(--space-4);
  padding: 16px;
  background: #1E293BF2;
  border-radius: 12px;
  border: 1px solid #33415566;
}

/* 表格容器 */
.table-container {
  background: #1E293BF2;
  border-radius: 12px;
  border: 1px solid #33415566;
  overflow: hidden;
}

/* 表格单元格样式 */
.table-container :deep(.username-cell) {
  font-weight: 500;
  color: #E2E8F0;
}

.table-container :deep(.realname-cell) {
  color: #F1F5F9;
}

.table-container :deep(.time-cell) {
  font-size: 0.8125rem;
  color: #94A3B8;
}

/* 操作按钮组 */
:deep(.action-buttons) {
  display: flex;
  gap: 8px;
  justify-content: center;
}

:deep(.action-btn) {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #334155;
  border: none;
  border-radius: 6px;
  color: #94A3B8;
  cursor: pointer;
  transition: all 0.15s ease;
}

:deep(.action-btn:hover) {
  background-color: #007AFF;
  color: #FFFFFF;
  transform: scale(1.1);
}

:deep(.action-btn--delete:hover) {
  background-color: #EF4444;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
