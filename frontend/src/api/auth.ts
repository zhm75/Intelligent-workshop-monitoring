// 认证API
import request from './request'
import type { LoginRequest, LoginResponse, User } from '@/types'

export const authApi = {
  // 登录
  login: (data: LoginRequest): Promise<LoginResponse> => request.post('/auth/login', data),
  // 注册
  register: (data: { username: string; password: string; realName: string }): Promise<User> => 
    request.post('/auth/register', data),
  // 获取操作员列表（用于工单派发）
  getOperators: (): Promise<User[]> => request.get('/users/operators'),
  // 修改密码
  changePassword: (oldPassword: string, newPassword: string): Promise<void> =>
    request.post(`/auth/change-password?oldPassword=${encodeURIComponent(oldPassword)}&newPassword=${encodeURIComponent(newPassword)}`)
}
