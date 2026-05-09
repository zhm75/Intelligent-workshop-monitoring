// 工单API
import request from './request'
import type { WorkOrder, WorkOrderStatus, PageResult } from '@/types'

export const workOrderApi = {
  // 分页获取工单列表
  getList: (params: { status?: WorkOrderStatus; page?: number; size?: number }): Promise<PageResult<WorkOrder>> => 
    request.get('/work-orders', { params }),
  
  // 获取工单详情
  getById: (id: number): Promise<WorkOrder> => 
    request.get(`/work-orders/${id}`),
  
  // 创建工单
  create: (data: { productName: string; plannedQuantity: number; plannedStartTime?: string; plannedEndTime?: string; remark?: string }): Promise<WorkOrder> => 
    request.post('/work-orders', data),
  
  // 派发工单
  dispatch: (id: number, data: { equipmentId: number; operatorId: number }): Promise<WorkOrder> => 
    request.post(`/work-orders/${id}/dispatch`, data),
  
  // 开始工单
  start: (id: number): Promise<WorkOrder> => 
    request.post(`/work-orders/${id}/start`),
  
  // 完成工单
  complete: (id: number, data: { actualQuantity: number }): Promise<WorkOrder> => 
    request.post(`/work-orders/${id}/complete`, data),
  
  // 取消工单
  cancel: (id: number, reason?: string): Promise<WorkOrder> => 
    request.post(`/work-orders/${id}/cancel`, null, { params: { reason } }),
  
  // 获取工单状态历史
  getStatusHistory: (id: number): Promise<any[]> => 
    request.get(`/work-orders/${id}/status-history`)
}
