/**
 * 权限指令
 * 用于控制UI元素的显示/隐藏
 */
import type { Directive, DirectiveBinding, App } from 'vue'
import { useAuthStore } from '@/stores/auth'
import type { UserRole } from '@/constants/permission'

/**
 * v-permission 指令
 * 根据权限代码控制元素显示
 * 
 * 使用方式:
 * v-permission="'user:create'"           - 单个权限
 * v-permission="['user:create', 'user:update']" - 多个权限（满足任一即可）
 */
export const permissionDirective: Directive = {
  mounted(el: HTMLElement, binding: DirectiveBinding<string | string[]>) {
    checkPermission(el, binding)
  },
  updated(el: HTMLElement, binding: DirectiveBinding<string | string[]>) {
    checkPermission(el, binding)
  }
}

function checkPermission(el: HTMLElement, binding: DirectiveBinding<string | string[]>) {
  const authStore = useAuthStore()
  const value = binding.value

  if (!value) return

  const permissions = Array.isArray(value) ? value : [value]
  const hasPermission = authStore.hasAnyPermission(permissions)

  if (!hasPermission) {
    // 移除元素
    el.parentNode?.removeChild(el)
  }
}

/**
 * v-role 指令
 * 根据角色控制元素显示
 * 
 * 使用方式:
 * v-role="'ADMIN'"                    - 单个角色
 * v-role="['ADMIN', 'MANAGER']"       - 多个角色（满足任一即可）
 */
export const roleDirective: Directive = {
  mounted(el: HTMLElement, binding: DirectiveBinding<UserRole | UserRole[]>) {
    checkRole(el, binding)
  },
  updated(el: HTMLElement, binding: DirectiveBinding<UserRole | UserRole[]>) {
    checkRole(el, binding)
  }
}

function checkRole(el: HTMLElement, binding: DirectiveBinding<UserRole | UserRole[]>) {
  const authStore = useAuthStore()
  const value = binding.value

  if (!value) return

  const roles = Array.isArray(value) ? value : [value]
  const hasRole = authStore.hasAnyRole(roles)

  if (!hasRole) {
    // 移除元素
    el.parentNode?.removeChild(el)
  }
}

/**
 * 注册权限指令
 * @param app Vue应用实例
 */
export function setupPermissionDirectives(app: App) {
  app.directive('permission', permissionDirective)
  app.directive('role', roleDirective)
}
