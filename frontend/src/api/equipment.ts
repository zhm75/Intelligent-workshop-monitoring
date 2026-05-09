// 设备API
import request from './request'
import type { Equipment, EquipmentStatus, EquipmentStatusHistory, EquipmentType } from '@/types'

export const equipmentApi = {
  // 获取所有设备（可按状态筛选）
  getAll: (status?: EquipmentStatus): Promise<Equipment[]> => 
    request.get('/equipments', { params: { status } }),
  
  // 获取设备详情
  getById: (id: number): Promise<Equipment> => 
    request.get(`/equipments/${id}`),
  
  // 创建设备
  create: (data: { code: string; name: string; type: EquipmentType; location?: string }): Promise<Equipment> => 
    request.post('/equipments', data),
  
  // 更新设备
  update: (id: number, data: { name?: string; location?: string; status?: EquipmentStatus }): Promise<Equipment> => 
    request.put(`/equipments/${id}`, data),
  
  // 变更设备状态
  changeStatus: (id: number, data: { status: EquipmentStatus; reason?: string }): Promise<Equipment> => 
    request.put(`/equipments/${id}/status`, data),
  
  // 删除设备
  delete: (id: number): Promise<void> => 
    request.delete(`/equipments/${id}`),
  
  // 获取设备状态历史
  getStatusHistory: (id: number): Promise<EquipmentStatusHistory[]> => 
    request.get(`/equipments/${id}/status-history`)
}
