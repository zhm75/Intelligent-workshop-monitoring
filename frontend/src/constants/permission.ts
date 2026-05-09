/**
 * 权限常量定义
 * 与后端保持一致
 */

// 用户角色类型
export type UserRole = 'ADMIN' | 'OPERATOR' | 'MANAGER'

// ==================== 权限代码常量 ====================

// 用户管理权限
export const USER_VIEW = 'user:view'
export const USER_CREATE = 'user:create'
export const USER_UPDATE = 'user:update'
export const USER_DELETE = 'user:delete'

// 设备管理权限
export const EQUIPMENT_VIEW = 'equipment:view'
export const EQUIPMENT_CREATE = 'equipment:create'
export const EQUIPMENT_UPDATE = 'equipment:update'
export const EQUIPMENT_DELETE = 'equipment:delete'
export const EQUIPMENT_STATUS = 'equipment:status'

// 工单管理权限
export const WORKORDER_VIEW = 'workorder:view'
export const WORKORDER_CREATE = 'workorder:create'
export const WORKORDER_DISPATCH = 'workorder:dispatch'
export const WORKORDER_START = 'workorder:start'
export const WORKORDER_COMPLETE = 'workorder:complete'
export const WORKORDER_CANCEL = 'workorder:cancel'

// 报表权限
export const REPORT_VIEW = 'report:view'

// 仪表盘权限
export const DASHBOARD_VIEW = 'dashboard:view'

// ==================== 角色权限映射 ====================

/**
 * 角色权限映射配置
 * 定义每个角色拥有的权限列表
 */
export const ROLE_PERMISSIONS: Record<UserRole, string[]> = {
  // ADMIN拥有所有权限
  ADMIN: [
    USER_VIEW, USER_CREATE, USER_UPDATE, USER_DELETE,
    EQUIPMENT_VIEW, EQUIPMENT_CREATE, EQUIPMENT_UPDATE, EQUIPMENT_DELETE, EQUIPMENT_STATUS,
    WORKORDER_VIEW, WORKORDER_CREATE, WORKORDER_DISPATCH, WORKORDER_START, WORKORDER_COMPLETE, WORKORDER_CANCEL,
    REPORT_VIEW,
    DASHBOARD_VIEW
  ],
  // MANAGER权限：设备管理（除删除）、工单全部、报表查看
  MANAGER: [
    EQUIPMENT_VIEW, EQUIPMENT_CREATE, EQUIPMENT_UPDATE, EQUIPMENT_STATUS,
    WORKORDER_VIEW, WORKORDER_CREATE, WORKORDER_DISPATCH, WORKORDER_START, WORKORDER_COMPLETE, WORKORDER_CANCEL,
    REPORT_VIEW,
    DASHBOARD_VIEW
  ],
  // OPERATOR权限：设备查看和状态变更、工单查看和执行
  OPERATOR: [
    EQUIPMENT_VIEW, EQUIPMENT_STATUS,
    WORKORDER_VIEW, WORKORDER_START, WORKORDER_COMPLETE,
    DASHBOARD_VIEW
  ]
}

// ==================== 路由权限配置 ====================

/**
 * 路由权限配置
 * 定义每个路由允许访问的角色
 */
export const ROUTE_ROLES: Record<string, UserRole[]> = {
  '/dashboard': ['ADMIN', 'MANAGER', 'OPERATOR'],
  '/equipment': ['ADMIN', 'MANAGER', 'OPERATOR'],
  '/equipment-type': ['ADMIN', 'MANAGER', 'OPERATOR'],
  '/work-order': ['ADMIN', 'MANAGER', 'OPERATOR'],
  '/report': ['ADMIN', 'MANAGER'],
  '/user': ['ADMIN'],
  '/big-screen': ['ADMIN', 'MANAGER', 'OPERATOR'],
  '/dashboard-screen': ['ADMIN', 'MANAGER', 'OPERATOR']
}

// ==================== 菜单配置 ====================

/**
 * 菜单项配置
 */
export interface MenuItem {
  path: string
  name: string
  icon?: string
  roles: UserRole[]
}

/**
 * 侧边栏菜单配置
 */
export const MENU_ITEMS: MenuItem[] = [
  { path: '/dashboard', name: '仪表盘', icon: 'dashboard', roles: ['ADMIN', 'MANAGER', 'OPERATOR'] },
  { path: '/equipment', name: '设备管理', icon: 'setting', roles: ['ADMIN', 'MANAGER', 'OPERATOR'] },
  { path: '/work-order', name: '工单管理', icon: 'document', roles: ['ADMIN', 'MANAGER', 'OPERATOR'] },
  { path: '/report', name: '报表统计', icon: 'data-analysis', roles: ['ADMIN', 'MANAGER'] },
  { path: '/user', name: '用户管理', icon: 'user', roles: ['ADMIN'] }
]
