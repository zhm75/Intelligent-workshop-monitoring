// 类型定义

// API响应类型
export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

// 分页结果
export interface PageResult<T> {
  list: T[]
  total: number
  page: number
  size: number
}

// 用户类型
export interface User {
  id: number
  username: string
  realName: string
  role: 'ADMIN' | 'OPERATOR' | 'MANAGER'
  enabled: boolean
}

export interface LoginRequest {
  username: string
  password: string
}

export interface LoginResponse {
  token: string
  user: User
}

// 设备类型
export type EquipmentStatus = 'RUNNING' | 'IDLE' | 'FAULT' | 'MAINTENANCE'
export type EquipmentType = 'CNC_MACHINE' | 'ASSEMBLY_LINE' | 'WELDING_ROBOT' | 'PACKAGING_MACHINE'

export interface Equipment {
  id: number
  code: string
  name: string
  type: EquipmentType
  status: EquipmentStatus
  location: string
  temperature: number
  runningHours: number
  todayOutput: number
  lastMaintenance: string
  createdAt: string
  updatedAt: string
}

export interface EquipmentStatusHistory {
  id: number
  equipmentId: number
  oldStatus: EquipmentStatus
  newStatus: EquipmentStatus
  reason: string
  operatorId: number | null
  operatorName: string | null
  changedAt: string
}

// 工单类型
export type WorkOrderStatus = 'PENDING' | 'DISPATCHED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED'

export interface WorkOrder {
  id: number
  orderNo: string
  productName: string
  plannedQuantity: number
  actualQuantity: number
  status: WorkOrderStatus
  equipmentId: number
  equipmentName: string
  operatorId: number
  operatorName: string
  plannedStartTime: string
  plannedEndTime: string
  actualStartTime: string
  actualEndTime: string
  efficiency: number
  remark: string
  createdAt: string
  updatedAt: string
}

// 看板类型
export interface DashboardData {
  equipmentStats: EquipmentStats
  workOrderStats: WorkOrderStats
  productionStats: ProductionStats
  productionTrend: TrendData[]
}

// 设备统计
export interface EquipmentStats {
  total: number           // 设备总数
  running: number         // 运行中
  idle: number            // 空闲
  fault: number           // 故障
  maintenance: number     // 维护中
  utilizationRate?: number // 设备利用率
  avgTemperature?: number  // 平均温度
}

// 工单统计
export interface WorkOrderStats {
  total: number           // 工单总数
  pending: number         // 待派工
  dispatched: number      // 已派工
  inProgress: number      // 进行中
  completed: number       // 已完成
  cancelled: number       // 已取消
  todayCreated?: number   // 今日新建
  completionRate?: number // 完成率
  avgEfficiency?: number  // 平均效率
}

// 生产统计
export interface ProductionStats {
  todayOutput: number          // 今日产量
  weekOutput: number           // 本周产量
  monthOutput: number          // 本月产量
  todayCompletedOrders: number // 今日完成工单
  avgEfficiency?: number       // 平均效率
}

export interface TrendData {
  date: string
  output: number
  orders: number
}
