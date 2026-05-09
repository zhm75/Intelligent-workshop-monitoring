// 工单状态管理
import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { WorkOrder, WorkOrderStatus } from '@/types'
import { workOrderApi } from '@/api/workOrder'

export const useWorkOrderStore = defineStore('workOrder', () => {
  const workOrders = ref<WorkOrder[]>([])  // 工单列表
  const total = ref(0)                      // 总数
  const loading = ref(false)                // 加载状态
  const newDispatchedCount = ref(0)         // 新派发的工单数量（已派工状态）

  // 分页获取工单
  async function fetchWorkOrders(params: { status?: WorkOrderStatus; page?: number; size?: number } = {}) {
    loading.value = true
    try {
      const res = await workOrderApi.getList(params)
      workOrders.value = res.list
      total.value = res.total
      
      // 统计已派工状态的工单数量（当前用户的待处理工单）
      // 后端已经根据用户角色过滤，所以这里直接统计返回的数据
      if (!params.status) {
        newDispatchedCount.value = res.list.filter(w => w.status === 'DISPATCHED').length
      } else if (params.status === 'DISPATCHED') {
        newDispatchedCount.value = res.total
      }
    } finally {
      loading.value = false
    }
  }

  // 检查是否有待处理的工单（已派工状态）
  // 后端会根据用户角色自动过滤，操作员只能看到分配给自己的工单
  async function checkPendingWorkOrders(): Promise<number> {
    try {
      const res = await workOrderApi.getList({ status: 'DISPATCHED', page: 0, size: 100 })
      newDispatchedCount.value = res.total
      return res.total
    } catch {
      return 0
    }
  }

  // 清除新工单提醒
  function clearNewDispatchedCount() {
    newDispatchedCount.value = 0
  }

  // 创建工单
  async function createWorkOrder(data: { productName: string; plannedQuantity: number; plannedStartTime?: string; plannedEndTime?: string; remark?: string }) {
    const workOrder = await workOrderApi.create(data)
    workOrders.value.unshift(workOrder)
    total.value++
    return workOrder
  }

  // 派发工单
  async function dispatchWorkOrder(id: number, data: { equipmentId: number; operatorId: number }) {
    const workOrder = await workOrderApi.dispatch(id, data)
    updateInList(workOrder)
    return workOrder
  }

  // 开始工单
  async function startWorkOrder(id: number) {
    const workOrder = await workOrderApi.start(id)
    updateInList(workOrder)
    return workOrder
  }

  // 完成工单
  async function completeWorkOrder(id: number, data: { actualQuantity: number }) {
    const workOrder = await workOrderApi.complete(id, data)
    updateInList(workOrder)
    return workOrder
  }

  // 取消工单
  async function cancelWorkOrder(id: number, reason?: string) {
    const workOrder = await workOrderApi.cancel(id, reason)
    updateInList(workOrder)
    return workOrder
  }

  // 更新列表中的工单
  function updateInList(workOrder: WorkOrder) {
    const index = workOrders.value.findIndex(w => w.id === workOrder.id)
    if (index !== -1) workOrders.value[index] = workOrder
  }

  return { 
    workOrders, 
    total, 
    loading, 
    newDispatchedCount,
    fetchWorkOrders, 
    checkPendingWorkOrders,
    clearNewDispatchedCount,
    createWorkOrder, 
    dispatchWorkOrder, 
    startWorkOrder, 
    completeWorkOrder, 
    cancelWorkOrder 
  }
})
