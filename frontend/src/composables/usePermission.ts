/**
 * 权限检查组合式函数
 * 封装权限检查逻辑为可复用的组合式函数
 */
import { computed } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { ROUTE_ROLES, MENU_ITEMS, type UserRole, type MenuItem } from '@/constants/permission'

export function usePermission() {
  const authStore = useAuthStore()

  // 当前用户角色
  const userRole = computed(() => authStore.userRole)

  // 当前用户权限列表
  const permissions = computed(() => authStore.permissions)

  /**
   * 检查用户是否有指定权限
   * @param permission 权限代码
   */
  function hasPermission(permission: string): boolean {
    return authStore.hasPermission(permission)
  }

  /**
   * 检查用户是否有任一权限
   * @param perms 权限代码列表
   */
  function hasAnyPermission(perms: string[]): boolean {
    return authStore.hasAnyPermission(perms)
  }

  /**
   * 检查用户是否有所有权限
   * @param perms 权限代码列表
   */
  function hasAllPermissions(perms: string[]): boolean {
    return authStore.hasAllPermissions(perms)
  }

  /**
   * 检查用户是否是指定角色
   * @param role 角色代码
   */
  function hasRole(role: UserRole): boolean {
    return authStore.hasRole(role)
  }

  /**
   * 检查用户是否是任一角色
   * @param roles 角色代码列表
   */
  function hasAnyRole(roles: UserRole[]): boolean {
    return authStore.hasAnyRole(roles)
  }

  /**
   * 检查用户是否可以访问指定路由
   * @param path 路由路径
   */
  function canAccessRoute(path: string): boolean {
    const roles = ROUTE_ROLES[path]
    if (!roles) return true // 未配置权限的路由默认允许访问
    if (!userRole.value) return false
    return roles.includes(userRole.value)
  }

  /**
   * 获取用户可访问的菜单列表
   */
  const accessibleMenus = computed<MenuItem[]>(() => {
    if (!userRole.value) return []
    return MENU_ITEMS.filter(item => item.roles.includes(userRole.value!))
  })

  /**
   * 检查是否是管理员
   */
  const isAdmin = computed(() => userRole.value === 'ADMIN')

  /**
   * 检查是否是管理者
   */
  const isManager = computed(() => userRole.value === 'MANAGER')

  /**
   * 检查是否是操作员
   */
  const isOperator = computed(() => userRole.value === 'OPERATOR')

  /**
   * 检查是否是管理层（ADMIN或MANAGER）
   */
  const isManagement = computed(() => userRole.value === 'ADMIN' || userRole.value === 'MANAGER')

  return {
    userRole,
    permissions,
    hasPermission,
    hasAnyPermission,
    hasAllPermissions,
    hasRole,
    hasAnyRole,
    canAccessRoute,
    accessibleMenus,
    isAdmin,
    isManager,
    isOperator,
    isManagement
  }
}
