// 报表API
import request from './request'

// 产量报表数据
export interface ProductionReport {
  date: string
  equipmentCode: string
  equipmentName: string
  plannedQuantity: number
  actualQuantity: number
  completedOrders: number
  completionRate: number
}

// 效率报表数据
export interface EfficiencyReport {
  equipmentId: number
  equipmentCode: string
  equipmentName: string
  equipmentType: string
  utilizationRate: number
  faultRate: number
  totalRunningHours: number
  totalOutput: number
  faultCount: number
}

export const reportApi = {
  // 获取产量报表
  getProductionReport: (params: { startDate: string; endDate: string; equipmentId?: number }): Promise<ProductionReport[]> => 
    request.get('/reports/production', { params }),
  
  // 获取效率报表
  getEfficiencyReport: (params: { startDate: string; endDate: string }): Promise<EfficiencyReport[]> => 
    request.get('/reports/efficiency', { params }),
  
  // 导出产量报表
  exportProductionReport: (params: { startDate: string; endDate: string; equipmentId?: number; format?: string }) => 
    request.get('/reports/production/export', { params: { ...params, format: params.format || 'excel' }, responseType: 'blob' }),
  
  // 导出效率报表
  exportEfficiencyReport: (params: { startDate: string; endDate: string; format?: string }) => 
    request.get('/reports/efficiency/export', { params: { ...params, format: params.format || 'excel' }, responseType: 'blob' })
}
