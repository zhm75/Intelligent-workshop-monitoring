<!-- 工单详情弹窗 -->
<script setup lang="ts">
import { ref, watch } from 'vue'
import { NModal, NDescriptions, NDescriptionsItem, NTag, NTimeline, NTimelineItem, NSpin } from 'naive-ui'
import type { WorkOrder, WorkOrderStatus } from '@/types'
import { workOrderApi } from '@/api/workOrder'

const props = defineProps<{ show: boolean; workOrderId: number | null }>()
const emit = defineEmits<{ (e: 'update:show', v: boolean): void }>()

const loading = ref(false)
const workOrder = ref<WorkOrder | null>(null)
const history = ref<any[]>([])

// 状态映射
const statusMap: Record<WorkOrderStatus, { label: string; type: 'default' | 'info' | 'success' | 'warning' | 'error' }> = {
  PENDING: { label: '待派工', type: 'default' },
  DISPATCHED: { label: '已派工', type: 'info' },
  IN_PROGRESS: { label: '进行中', type: 'warning' },
  COMPLETED: { label: '已完成', type: 'success' },
  CANCELLED: { label: '已取消', type: 'error' }
}

// 监听弹窗显示，加载工单详情和状态历史
watch(() => [props.show, props.workOrderId], async ([show, id]) => {
  if (show && id) {
    loading.value = true
    try {
      const [wo, hist] = await Promise.all([
        workOrderApi.getById(id as number),
        workOrderApi.getStatusHistory(id as number)
      ])
      workOrder.value = wo
      history.value = hist
    } finally {
      loading.value = false
    }
  }
}, { immediate: true })
</script>

<template>
  <NModal :show="show" title="工单详情" preset="card" style="width: 650px" @close="emit('update:show', false)">
    <NSpin :show="loading">
      <template v-if="workOrder">
        <NDescriptions :column="2" label-placement="left" bordered>
          <NDescriptionsItem label="工单号">{{ workOrder.orderNo }}</NDescriptionsItem>
          <NDescriptionsItem label="状态">
            <NTag :type="statusMap[workOrder.status].type">{{ statusMap[workOrder.status].label }}</NTag>
          </NDescriptionsItem>
          <NDescriptionsItem label="产品名称">{{ workOrder.productName }}</NDescriptionsItem>
          <NDescriptionsItem label="计划数量">{{ workOrder.plannedQuantity }}</NDescriptionsItem>
          <NDescriptionsItem label="实际数量">{{ workOrder.actualQuantity || '-' }}</NDescriptionsItem>
          <NDescriptionsItem label="效率">{{ workOrder.efficiency ? `${Number(workOrder.efficiency).toFixed(1)}%` : '-' }}</NDescriptionsItem>
          <NDescriptionsItem label="设备">{{ workOrder.equipmentName || '-' }}</NDescriptionsItem>
          <NDescriptionsItem label="操作员">{{ workOrder.operatorName || '-' }}</NDescriptionsItem>
          <NDescriptionsItem label="计划开始">{{ workOrder.plannedStartTime || '-' }}</NDescriptionsItem>
          <NDescriptionsItem label="计划结束">{{ workOrder.plannedEndTime || '-' }}</NDescriptionsItem>
          <NDescriptionsItem label="实际开始">{{ workOrder.actualStartTime || '-' }}</NDescriptionsItem>
          <NDescriptionsItem label="实际结束">{{ workOrder.actualEndTime || '-' }}</NDescriptionsItem>
          <NDescriptionsItem label="备注" :span="2">{{ workOrder.remark || '-' }}</NDescriptionsItem>
          <NDescriptionsItem label="创建时间">{{ workOrder.createdAt }}</NDescriptionsItem>
          <NDescriptionsItem label="更新时间">{{ workOrder.updatedAt }}</NDescriptionsItem>
        </NDescriptions>
        <div class="mt-4">
          <h4 class="mb-2 font-medium">状态变更记录</h4>
          <NTimeline v-if="history.length">
            <NTimelineItem v-for="h in history" :key="h.id" :time="h.changedAt">
              <NTag :type="statusMap[h.oldStatus]?.type || 'default'" size="small">{{ statusMap[h.oldStatus]?.label || h.oldStatus }}</NTag>
              → <NTag :type="statusMap[h.newStatus]?.type || 'default'" size="small">{{ statusMap[h.newStatus]?.label || h.newStatus }}</NTag>
              <span v-if="h.remark" class="ml-2 text-gray-500">{{ h.remark }}</span>
            </NTimelineItem>
          </NTimeline>
          <div v-else class="text-gray-400">暂无记录</div>
        </div>
      </template>
    </NSpin>
  </NModal>
</template>
