<template>
  <NLayout has-sider class="app-layout">
    <!-- 侧边栏 -->
    <NLayoutSider 
      :width="240" 
      :collapsed-width="64" 
      :collapsed="collapsed"
      collapse-mode="width" 
      class="app-sider"
    >
      <!-- Logo -->
      <div class="sider-logo" :class="{ 'sider-logo--collapsed': collapsed }">
        <svg class="sider-logo__icon" viewBox="0 0 32 32" fill="none">
          <rect x="2" y="5" width="28" height="22" rx="3" stroke="currentColor" stroke-width="2"/>
          <path d="M2 11h28" stroke="currentColor" stroke-width="2"/>
          <circle cx="7" cy="8" r="1.5" fill="currentColor"/>
          <circle cx="11" cy="8" r="1.5" fill="currentColor"/>
          <rect x="6" y="15" width="8" height="6" rx="1" stroke="currentColor" stroke-width="1.5"/>
          <rect x="18" y="15" width="8" height="6" rx="1" stroke="currentColor" stroke-width="1.5"/>
        </svg>
        <span v-show="!collapsed" class="sider-logo__text">智能车间监控</span>
      </div>
      
      <!-- 菜单 -->
      <NMenu 
        :options="menuOptions" 
        :value="route.path" 
        :collapsed="collapsed"
        :collapsed-width="64"
        :collapsed-icon-size="22"
        @update:value="handleMenuSelect" 
      />
    </NLayoutSider>

    <NLayout>
      <!-- 顶部栏 -->
      <NLayoutHeader class="app-header">
        <div class="header-left">
          <button class="collapse-btn" @click="collapsed = !collapsed" aria-label="切换侧边栏">
            <NIcon :component="MenuOutline" size="20" />
          </button>
          <h1 class="page-title">{{ currentTitle }}</h1>
        </div>
        
        <div class="header-right">
          <!-- 大屏按钮 -->
          <button class="bigscreen-btn" @click="router.push('/dashboard-screen')" title="进入大屏模式">
            <svg viewBox="0 0 20 20" fill="currentColor">
              <path d="M3 4a1 1 0 011-1h12a1 1 0 011 1v2a1 1 0 01-1 1H4a1 1 0 01-1-1V4zM3 10a1 1 0 011-1h6a1 1 0 011 1v6a1 1 0 01-1 1H4a1 1 0 01-1-1v-6zM14 9a1 1 0 00-1 1v6a1 1 0 001 1h2a1 1 0 001-1v-6a1 1 0 00-1-1h-2z"/>
            </svg>
            <span>大屏</span>
          </button>
          
          <!-- 用户信息 -->
          <NDropdown :options="userOptions" @select="handleUserSelect" trigger="click">
            <button class="user-btn">
              <NAvatar round size="small" class="user-avatar">
                {{ authStore.user?.realName?.[0] || 'U' }}
              </NAvatar>
              <div class="user-info">
                <span class="user-name">{{ authStore.user?.realName || '用户' }}</span>
                <span class="user-role">{{ roleLabel }}</span>
              </div>
            </button>
          </NDropdown>
        </div>
      </NLayoutHeader>

      <!-- 内容区 -->
      <NLayoutContent class="app-content">
        <router-view />
      </NLayoutContent>
    </NLayout>

    <!-- 个人信息弹窗 -->
    <NModal v-model:show="showProfileModal" preset="card" title="个人信息" style="width: 450px">
      <div class="profile-content">
        <div class="profile-avatar">
          <NAvatar round :size="80" class="avatar-large">
            {{ authStore.user?.realName?.[0] || 'U' }}
          </NAvatar>
        </div>
        <div class="profile-info">
          <div class="profile-row">
            <span class="profile-label">用户名</span>
            <span class="profile-value">{{ authStore.user?.username }}</span>
          </div>
          <div class="profile-row">
            <span class="profile-label">姓名</span>
            <span class="profile-value">{{ authStore.user?.realName || '-' }}</span>
          </div>
          <div class="profile-row">
            <span class="profile-label">角色</span>
            <span class="profile-value">
              <NTag :type="roleTagType" size="small">{{ roleLabel }}</NTag>
            </span>
          </div>
          <div class="profile-row">
            <span class="profile-label">账号状态</span>
            <span class="profile-value">
              <NTag type="success" size="small">正常</NTag>
            </span>
          </div>
        </div>
      </div>
    </NModal>

    <!-- 修改密码弹窗 -->
    <NModal v-model:show="showPasswordModal" preset="card" title="修改密码" style="width: 400px">
      <NForm :model="passwordForm" label-placement="left" label-width="80">
        <NFormItem label="原密码">
          <NInput v-model:value="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password-on="click" />
        </NFormItem>
        <NFormItem label="新密码">
          <NInput v-model:value="passwordForm.newPassword" type="password" placeholder="请输入新密码（至少6位）" show-password-on="click" />
        </NFormItem>
        <NFormItem label="确认密码">
          <NInput v-model:value="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password-on="click" />
        </NFormItem>
      </NForm>
      <template #footer>
        <div class="modal-footer">
          <button class="modal-btn modal-btn--secondary" @click="showPasswordModal = false">取消</button>
          <button class="modal-btn modal-btn--primary" :disabled="passwordLoading" @click="handleChangePassword">
            {{ passwordLoading ? '提交中...' : '确定' }}
          </button>
        </div>
      </template>
    </NModal>
  </NLayout>
</template>

<script setup lang="ts">
import { h, ref, computed, onMounted } from 'vue'
import { NLayout, NLayoutSider, NLayoutHeader, NLayoutContent, NMenu, NIcon, NDropdown, NAvatar, NModal, NTag, NBadge, NForm, NFormItem, NInput, useMessage } from 'naive-ui'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useWorkOrderStore } from '@/stores/workOrder'
import { usePermission } from '@/composables/usePermission'
import { authApi } from '@/api/auth'
import { HomeOutline, HardwareChipOutline, DocumentTextOutline, StatsChartOutline, LogOutOutline, PersonOutline, MenuOutline, SettingsOutline, PeopleOutline, LockClosedOutline } from '@vicons/ionicons5'
import type { UserRole } from '@/constants/permission'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const workOrderStore = useWorkOrderStore()
const message = useMessage()
const { hasAnyRole } = usePermission()
const collapsed = ref(false)
const showProfileModal = ref(false)
const showPasswordModal = ref(false)

// 修改密码表单
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const passwordLoading = ref(false)

// 修改密码
async function handleChangePassword() {
  // 验证表单
  if (!passwordForm.value.oldPassword) {
    message.error('请输入原密码')
    return
  }
  if (!passwordForm.value.newPassword || passwordForm.value.newPassword.length < 6) {
    message.error('新密码长度不能少于6位')
    return
  }
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    message.error('两次输入的密码不一致')
    return
  }

  passwordLoading.value = true
  try {
    await authApi.changePassword(passwordForm.value.oldPassword, passwordForm.value.newPassword)
    message.success('密码修改成功')
    showPasswordModal.value = false
    passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
  } catch {
    // 错误已在请求拦截器中处理
  } finally {
    passwordLoading.value = false
  }
}

// 操作员登录后检查待处理工单
onMounted(async () => {
  if (authStore.user?.role === 'OPERATOR') {
    const count = await workOrderStore.checkPendingWorkOrders()
    if (count > 0) {
      message.info(`您有 ${count} 个待处理的工单，请及时处理`, { duration: 5000 })
    }
  }
})

const pageTitles: Record<string, string> = {
  '/dashboard': '数据看板',
  '/equipment': '设备监控',
  '/equipment-type': '类型管理',
  '/work-order': '工单管理',
  '/report': '报表统计',
  '/user': '用户管理'
}

const currentTitle = computed(() => {
  // 处理设备详情页面
  if (route.path.startsWith('/equipment/') && route.params.id) {
    return '设备详情'
  }
  return pageTitles[route.path] || '智能车间监控平台'
})

// 菜单配置（包含角色权限）
interface MenuItemConfig {
  label: string
  key: string
  icon: () => any
  roles: UserRole[]
  showBadge?: boolean
}

const allMenuItems: MenuItemConfig[] = [
  { label: '数据看板', key: '/dashboard', icon: () => h(NIcon, { size: 20 }, { default: () => h(HomeOutline) }), roles: ['ADMIN', 'MANAGER', 'OPERATOR'] },
  { label: '设备监控', key: '/equipment', icon: () => h(NIcon, { size: 20 }, { default: () => h(HardwareChipOutline) }), roles: ['ADMIN', 'MANAGER', 'OPERATOR'] },
  { label: '类型管理', key: '/equipment-type', icon: () => h(NIcon, { size: 20 }, { default: () => h(SettingsOutline) }), roles: ['ADMIN', 'MANAGER', 'OPERATOR'] },
  { label: '工单管理', key: '/work-order', icon: () => h(NIcon, { size: 20 }, { default: () => h(DocumentTextOutline) }), roles: ['ADMIN', 'MANAGER', 'OPERATOR'], showBadge: true },
  { label: '报表统计', key: '/report', icon: () => h(NIcon, { size: 20 }, { default: () => h(StatsChartOutline) }), roles: ['ADMIN', 'MANAGER'] },
  { label: '用户管理', key: '/user', icon: () => h(NIcon, { size: 20 }, { default: () => h(PeopleOutline) }), roles: ['ADMIN'] }
]

// 根据用户角色过滤菜单，并为操作员的工单菜单添加徽标
const menuOptions = computed(() => {
  const isOperator = authStore.user?.role === 'OPERATOR'
  const pendingCount = workOrderStore.newDispatchedCount
  
  return allMenuItems
    .filter(item => hasAnyRole(item.roles))
    .map(({ label, key, icon, showBadge }) => {
      // 操作员的工单菜单显示待处理数量
      if (showBadge && isOperator && pendingCount > 0) {
        return {
          label: () => h('div', { style: 'display: flex; align-items: center; justify-content: space-between; width: 100%' }, [
            h('span', label),
            h(NBadge, { value: pendingCount, max: 99, type: 'error' })
          ]),
          key,
          icon
        }
      }
      return { label, key, icon }
    })
})

const userOptions = [
  { label: '个人信息', key: 'profile', icon: () => h(NIcon, null, { default: () => h(PersonOutline) }) },
  { label: '修改密码', key: 'changePassword', icon: () => h(NIcon, null, { default: () => h(LockClosedOutline) }) },
  { type: 'divider', key: 'd1' },
  { label: '退出登录', key: 'logout', icon: () => h(NIcon, null, { default: () => h(LogOutOutline) }) }
]

function handleMenuSelect(key: string) {
  router.push(key)
}

function handleUserSelect(key: string) {
  if (key === 'logout') {
    authStore.logout()
    router.push('/login')
  } else if (key === 'profile') {
    showProfileModal.value = true
  } else if (key === 'changePassword') {
    showPasswordModal.value = true
  }
}

const roleLabel = computed(() => {
  const roles: Record<string, string> = { 'ADMIN': '管理员', 'OPERATOR': '操作员', 'MANAGER': '主管' }
  return roles[authStore.user?.role || ''] || '用户'
})

// 角色标签类型
const roleTagType = computed(() => {
  const types: Record<string, 'success' | 'info' | 'warning'> = { 
    'ADMIN': 'success', 
    'MANAGER': 'info', 
    'OPERATOR': 'warning' 
  }
  return types[authStore.user?.role || ''] || 'info'
})
</script>

<style scoped>
.app-layout {
  height: 100vh;
}

/* 侧边栏 */
.app-sider {
  background: #1E293B !important;
  border-right: 1px solid #47556566 !important;
}

.app-sider :deep(.n-layout-sider-scroll-container) {
  background: transparent !important;
}

/* 去除侧边栏底部边框 */
.app-sider :deep(.n-layout-sider-border) {
  display: none !important;
}

/* 覆盖 Naive UI 默认边框样式 */
.app-sider::after {
  display: none !important;
}

.app-sider :deep(.n-menu) {
  background: transparent !important;
  padding: 8px;
  --n-item-color-hover: #334155 !important;
  --n-item-color-active: #3B82F6 !important;
  --n-item-color-active-hover: #3B82F6 !important;
  --n-item-text-color: #CBD5E1 !important;
  --n-item-text-color-hover: #F8FAFC !important;
  --n-item-text-color-active: #FFFFFF !important;
  --n-item-text-color-active-hover: #FFFFFF !important;
  --n-item-icon-color: #CBD5E1 !important;
  --n-item-icon-color-hover: #F8FAFC !important;
  --n-item-icon-color-active: #FFFFFF !important;
  --n-item-icon-color-active-hover: #FFFFFF !important;
  --n-item-color: transparent !important;
  --n-border-color: transparent !important;
}

.app-sider :deep(.n-menu-item) {
  margin-bottom: 4px;
}

.app-sider :deep(.n-menu-item-content) {
  border-radius: 8px !important;
  height: 44px !important;
}

.app-sider :deep(.n-menu-item-content::before) {
  border-radius: 8px !important;
}

/* Logo */
.sider-logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 0 16px;
  border-bottom: 1px solid #47556566;
  transition: all 0.2s ease;
}

.sider-logo--collapsed {
  padding: 0;
}

.sider-logo__icon {
  width: 32px;
  height: 32px;
  color: #60A5FA;
  flex-shrink: 0;
}

.sider-logo__text {
  font-size: 1rem;
  font-weight: 600;
  color: #F8FAFC;
  white-space: nowrap;
}

/* 顶部栏 */
.app-header {
  height: 64px;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #1E293B !important;
  border-bottom: 1px solid #47556566 !important;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  color: #CBD5E1;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.collapse-btn:hover {
  background: #334155;
  color: #F8FAFC;
}

.page-title {
  font-size: 1.125rem;
  font-weight: 600;
  color: #F8FAFC;
  margin: 0;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* 大屏按钮 */
.bigscreen-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: linear-gradient(135deg, #3B82F6, #06B6D4);
  color: white;
  border-radius: 8px;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.bigscreen-btn svg {
  width: 16px;
  height: 16px;
}

.bigscreen-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px #3B82F666;
}

/* 用户按钮 */
.user-btn {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  background: transparent;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.user-btn:hover {
  background: #334155;
}

.user-avatar {
  background: #3B82F6 !important;
  color: white !important;
}

.user-info {
  display: flex;
  flex-direction: column;
  text-align: left;
}

.user-name {
  font-size: 0.875rem;
  font-weight: 500;
  color: #F8FAFC;
  line-height: 1.2;
}

.user-role {
  font-size: 0.75rem;
  color: #94A3B8;
  line-height: 1.2;
}

/* 内容区 */
.app-content {
  padding: 24px;
  background: #0F172A !important;
  min-height: calc(100vh - 64px);
}

/* 修复 Naive UI 布局滚动条跳动问题 */
.app-content :deep(.n-layout-scroll-container) {
  overflow-y: scroll !important;
}

.app-layout :deep(.n-layout-scroll-container) {
  overflow-y: scroll !important;
}

/* 响应式 */
@media (max-width: 768px) {
  .app-header {
    padding: 0 16px;
  }
  
  .bigscreen-btn span {
    display: none;
  }
  
  .user-info {
    display: none;
  }
  
  .app-content {
    padding: 16px;
  }
}
</style>


<style>
/* 个人信息弹窗样式 */
.profile-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 0;
}

.profile-avatar {
  margin-bottom: 24px;
}

.avatar-large {
  background: linear-gradient(135deg, #3B82F6, #06B6D4) !important;
  color: white !important;
  font-size: 2rem !important;
  font-weight: 600 !important;
}

.profile-info {
  width: 100%;
}

.profile-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #33415540;
}

.profile-row:last-child {
  border-bottom: none;
}

.profile-label {
  font-size: 0.875rem;
  color: #94A3B8;
}

.profile-value {
  font-size: 0.875rem;
  color: #F1F5F9;
  font-weight: 500;
}

/* 弹窗按钮样式 */
.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.modal-btn {
  padding: 8px 20px;
  border-radius: 6px;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.modal-btn--primary {
  background: linear-gradient(135deg, #007AFF, #0056CC);
  color: white;
  border: none;
}

.modal-btn--primary:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px #007AFF40;
}

.modal-btn--primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.modal-btn--secondary {
  background: #1E293B;
  color: #E2E8F0;
  border: 1px solid #334155;
}

.modal-btn--secondary:hover {
  background: #334155;
}
</style>
