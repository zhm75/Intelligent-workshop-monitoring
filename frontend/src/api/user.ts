// 用户管理API
import request from './request'

// 用户数据类型
export interface User {
  id: number
  username: string
  realName: string
  role: 'ADMIN' | 'OPERATOR' | 'MANAGER'
  enabled: boolean
  createdAt: string
}

// 创建用户请求
export interface CreateUserRequest {
  username: string
  password: string
  realName: string
  role: 'ADMIN' | 'OPERATOR' | 'MANAGER'
}

// 更新用户请求
export interface UpdateUserRequest {
  realName: string
  role?: 'ADMIN' | 'OPERATOR' | 'MANAGER'
  enabled?: boolean
}

// 用户管理API
export const userApi = {
  // 获取所有用户
  getAll: () => request.get<User[]>('/users'),

  // 获取用户详情
  getById: (id: number) => request.get<User>(`/users/${id}`),

  // 创建用户
  create: (data: CreateUserRequest) => request.post<User>('/users', data),

  // 更新用户
  update: (id: number, data: UpdateUserRequest) => request.put<User>(`/users/${id}`, data),

  // 删除用户
  delete: (id: number) => request.delete<void>(`/users/${id}`),

  // 启用/禁用用户
  toggleStatus: (id: number, enabled: boolean) => 
    request.put<User>(`/users/${id}/status?enabled=${enabled}`),

  // 重置密码
  resetPassword: (id: number, newPassword: string) => 
    request.post<void>(`/users/${id}/reset-password?newPassword=${newPassword}`)
}
