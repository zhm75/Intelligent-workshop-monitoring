// 认证状态管理
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User, LoginRequest } from '@/types'
import { authApi } from '@/api/auth'
import { ROLE_PERMISSIONS, type UserRole } from '@/constants/permission'

export const useAuthStore = defineStore('auth', () => {
  // 从localStorage恢复状态
  const token = ref<string>(localStorage.getItem('token') || '')
  const user = ref<User | null>(JSON.parse(localStorage.getItem('user') || 'null'))

  // 是否已登录
  const isAuthenticated = computed(() => !!token.value)

  // 当前用户角色
  const userRole = computed<UserRole | null>(() => user.value?.role || null)

  // 当前用户权限列表
  const permissions = computed<string[]>(() => {
    if (!userRole.value) return []
    return ROLE_PERMISSIONS[userRole.value] || []
  })

  /**
   * 检查用户是否有指定权限
   * @param permission 权限代码
   */
  function hasPermission(permission: string): boolean {
    return permissions.value.includes(permission)
  }

  /**
   * 检查用户是否有任一权限
   * @param perms 权限代码列表
   */
  function hasAnyPermission(perms: string[]): boolean {
    return perms.some(p => permissions.value.includes(p))
  }

  /**
   * 检查用户是否有所有权限
   * @param perms 权限代码列表
   */
  function hasAllPermissions(perms: string[]): boolean {
    return perms.every(p => permissions.value.includes(p))
  }

  /**
   * 检查用户是否是指定角色
   * @param role 角色代码
   */
  function hasRole(role: UserRole): boolean {
    return userRole.value === role
  }

  /**
   * 检查用户是否是任一角色
   * @param roles 角色代码列表
   */
  function hasAnyRole(roles: UserRole[]): boolean {
    if (!userRole.value) return false
    return roles.includes(userRole.value)
  }

  // 登录
  async function login(data: LoginRequest) {
    const res = await authApi.login(data)
    token.value = res.token
    user.value = res.user
    // 持久化到localStorage
    localStorage.setItem('token', res.token)
    localStorage.setItem('user', JSON.stringify(res.user))
    return res
  }

  // 登出
  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  return {
    token,
    user,
    isAuthenticated,
    userRole,
    permissions,
    hasPermission,
    hasAnyPermission,
    hasAllPermissions,
    hasRole,
    hasAnyRole,
    login,
    logout
  }
})
