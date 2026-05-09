// 看板状态管理
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { DashboardData, EquipmentStats, WorkOrderStats, ProductionStats, TrendData } from '@/types'
import { dashboardApi } from '@/api/dashboard'

export const useDashboardStore = defineStore('dashboard', () => {
  // 看板数据
  const data = ref<DashboardData | null>(null)
  // 加载状态
  const loading = ref(false)
  // 错误信息
  const error = ref<string | null>(null)
  // 最后更新时间
  const lastUpdateTime = ref<string>('')

  // 计算属性：设备利用率
  const utilizationRate = computed(() => {
    if (!data.value?.equipmentStats) return 0
    const { total, running } = data.value.equipmentStats
    return total > 0 ? Math.round((running / total) * 100) : 0
  })

  // 计算属性：工单完成率
  const completionRate = computed(() => {
    if (!data.value?.workOrderStats) return 0
    const { total, completed, cancelled } = data.value.workOrderStats
    const validTotal = total - (cancelled || 0)
    return validTotal > 0 ? Math.round((completed / validTotal) * 100) : 0
  })

  // 获取看板数据（聚合多个API）
  async function fetchData() {
    loading.value = true
    error.value = null
    
    try {
      // 并行请求所有看板数据
      const [equipmentStats, productionStats, workOrderStats] = await Promise.all([
        dashboardApi.getEquipmentStats(),
        dashboardApi.getProductionStats(),
        dashboardApi.getWorkOrderStats()
      ])
      
      // 组装看板数据
      data.value = {
        equipmentStats: {
          total: equipmentStats.total || 0,
          running: equipmentStats.running || 0,
          idle: equipmentStats.idle || 0,
          fault: equipmentStats.fault || 0,
          maintenance: equipmentStats.maintenance || 0,
          utilizationRate: equipmentStats.utilizationRate || 0,
          avgTemperature: equipmentStats.avgTemperature || 0
        } as EquipmentStats,
        productionStats: {
          todayOutput: productionStats.totalOutput || 0,
          weekOutput: (productionStats.totalOutput || 0) * 5,
          monthOutput: (productionStats.totalOutput || 0) * 20,
          todayCompletedOrders: workOrderStats.todayCompleted || 0,
          avgEfficiency: productionStats.avgEfficiency || 0
        } as ProductionStats,
        workOrderStats: {
          total: workOrderStats.total || 0,
          pending: workOrderStats.pending || 0,
          dispatched: workOrderStats.dispatched || 0,
          inProgress: workOrderStats.inProgress || 0,
          completed: workOrderStats.completed || 0,
          cancelled: workOrderStats.cancelled || 0,
          todayCreated: workOrderStats.todayCreated || 0,
          completionRate: workOrderStats.completionRate || 0,
          avgEfficiency: workOrderStats.avgEfficiency || 0
        } as WorkOrderStats,
        productionTrend: generateTrendData(productionStats.outputTrend)
      }
      
      // 更新最后刷新时间
      lastUpdateTime.value = new Date().toLocaleTimeString('zh-CN', { hour12: false })
      
    } catch (err: any) {
      error.value = err.message || '获取数据失败'
      console.error('获取看板数据失败:', err)
    } finally {
      loading.value = false
    }
  }

  // 生成趋势数据（优先使用API数据，无数据时返回空数组）
  function generateTrendData(apiTrend?: any[]): TrendData[] {
    if (apiTrend && apiTrend.length > 0) {
      return apiTrend.map(item => ({
        date: item.date,
        output: item.output,
        orders: Math.floor(item.output / 100)
      }))
    }
    
    // 无数据时返回空数组，不再生成模拟数据
    return []
  }

  // 刷新数据
  async function refresh() {
    await fetchData()
  }

  // 重置数据
  function reset() {
    data.value = null
    error.value = null
    lastUpdateTime.value = ''
  }

  return { 
    data, 
    loading, 
    error,
    lastUpdateTime,
    utilizationRate,
    completionRate,
    fetchData,
    refresh,
    reset
  }
})
