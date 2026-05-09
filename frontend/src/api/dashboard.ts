// 大屏数据API
import request from './request'

export const dashboardApi = {
  // 获取设备统计数据
  getEquipmentStats: () => request.get('/dashboard/equipment-stats'),
  
  // 获取生产统计数据
  getProductionStats: () => request.get('/dashboard/production-stats'),
  
  // 获取工单统计数据
  getWorkOrderStats: () => request.get('/dashboard/work-order-stats'),
  
  // 获取实时报警数据
  getAlerts: () => request.get('/dashboard/alerts'),
  
  // 获取综合大屏数据
  getScreenData: () => request.get('/dashboard/screen-data')
}