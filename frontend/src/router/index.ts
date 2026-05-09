// 路由配置
import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import type { UserRole } from '@/constants/permission'

// 扩展路由元信息类型
declare module 'vue-router' {
  interface RouteMeta {
    requiresAuth?: boolean
    roles?: UserRole[]
  }
}

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/pages/LoginPage.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/big-screen',
      name: 'BigScreen',
      component: () => import('@/pages/BigScreenPage.vue'),
      meta: { requiresAuth: true, roles: ['ADMIN', 'MANAGER', 'OPERATOR'] }
    },
    {
      path: '/dashboard-screen',
      name: 'DashboardScreen',
      component: () => import('@/pages/DashboardScreen.vue'),
      meta: { requiresAuth: true, roles: ['ADMIN', 'MANAGER', 'OPERATOR'] }
    },
    {
      path: '/',
      component: () => import('@/layouts/AppLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        { path: '', redirect: '/dashboard' },
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('@/pages/DashboardPage.vue'),
          meta: { roles: ['ADMIN', 'MANAGER', 'OPERATOR'] }
        },
        {
          path: 'equipment',
          name: 'Equipment',
          component: () => import('@/pages/EquipmentPage.vue'),
          meta: { roles: ['ADMIN', 'MANAGER', 'OPERATOR'] }
        },
        {
          path: 'equipment/:id',
          name: 'EquipmentDetail',
          component: () => import('@/pages/EquipmentDetailPage.vue'),
          meta: { roles: ['ADMIN', 'MANAGER', 'OPERATOR'] }
        },
        {
          path: 'equipment-type',
          name: 'EquipmentType',
          component: () => import('@/pages/EquipmentTypePage.vue'),
          meta: { roles: ['ADMIN', 'MANAGER', 'OPERATOR'] }
        },
        {
          path: 'work-order',
          name: 'WorkOrder',
          component: () => import('@/pages/WorkOrderPage.vue'),
          meta: { roles: ['ADMIN', 'MANAGER', 'OPERATOR'] }
        },
        {
          path: 'work-order/:id',
          name: 'WorkOrderDetail',
          component: () => import('@/pages/WorkOrderDetailPage.vue'),
          meta: { roles: ['ADMIN', 'MANAGER', 'OPERATOR'] }
        },
        {
          path: 'report',
          name: 'Report',
          component: () => import('@/pages/ReportPage.vue'),
          meta: { roles: ['ADMIN', 'MANAGER'] }
        },
        {
          path: 'user',
          name: 'User',
          component: () => import('@/pages/UserPage.vue'),
          meta: { roles: ['ADMIN'] }
        }
      ]
    }
  ]
})

// 路由守卫：登录验证和权限检查
router.beforeEach((to, _from, next) => {
  const authStore = useAuthStore()

  // 检查是否需要登录
  if (to.meta.requiresAuth !== false && !authStore.isAuthenticated) {
    next('/login')
    return
  }

  // 已登录用户访问登录页，重定向到首页
  if (to.path === '/login' && authStore.isAuthenticated) {
    next('/dashboard')
    return
  }

  // 检查角色权限
  const requiredRoles = to.meta.roles as UserRole[] | undefined
  if (requiredRoles && requiredRoles.length > 0) {
    if (!authStore.hasAnyRole(requiredRoles)) {
      window.$message?.warning('您没有权限访问该页面')
      next('/dashboard')
      return
    }
  }

  next()
})

export default router
