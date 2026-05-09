<!-- 工单表格组件 -->
<script setup lang="ts">
import { h } from 'vue'
import { useRouter } from 'vue-router'
import { NDataTable, NTag, NSpace, NButton, NIcon, NTooltip } from 'naive-ui'
import type { WorkOrder, WorkOrderStatus } from '@/types'
import { PlayOutline, CheckmarkOutline, CloseOutline, SendOutline } from '@vicons/ionicons5'
import { usePermission } from '@/composables/usePermission'

defineProps<{ data: WorkOrder[]; loading: boolean }>()

const router = useRouter()

// 事件
const emit = defineEmits<{
  (e: 'dispatch', id: number): void
  (e: 'start', id: number): void
  (e: 'complete', id: number): void
  (e: 'cancel', id: number): void
}>()

// 跳转到工单详情页
const goToDetail = (id: number) => {
  router.push(`/work-order/${id}`)
}

// 权限检查
const { hasAnyRole } = usePermission()
const canManage = hasAnyRole(['ADMIN', 'MANAGER'])  // 是否可以派发/取消工单

// 状态映射
const statusMap: Record<WorkOrderStatus, { label: string; type: 'default' | 'info' | 'success' | 'warning' | 'error' }> = {
  PENDING: { label: '待派工', type: 'default' },
  DISPATCHED: { label: '已派工', type: 'info' },
  IN_PROGRESS: { label: '进行中', type: 'warning' },
  COMPLETED: { label: '已完成', type: 'success' },
  CANCELLED: { label: '已取消', type: 'error' }
}

// 表格列定义
const columns = [
  { 
    title: '工单号', 
    key: 'orderNo', 
    width: 150,
    render: (row: WorkOrder) => h('span', { 
      style: { fontWeight: 500, color: '#007aff', cursor: 'pointer' },
      onClick: () => goToDetail(row.id)
    }, row.orderNo)
  },
  { 
    title: '产品名称', 
    key: 'productName', 
    ellipsis: { tooltip: true },
    render: (row: WorkOrder) => h('span', { style: { fontWeight: 500 } }, row.productName)
  },
  { 
    title: '计划/实际', 
    key: 'quantity', 
    width: 120,
    render: (row: WorkOrder) => h('span', {}, [
      h('span', { style: { color: '#666' } }, row.plannedQuantity),
      h('span', { style: { color: '#999', margin: '0 4px' } }, '/'),
      h('span', { style: { color: row.actualQuantity > 0 ? '#18a058' : '#999', fontWeight: 500 } }, row.actualQuantity || '-')
    ])
  },
  { 
    title: '状态', 
    key: 'status', 
    width: 100, 
    render: (row: WorkOrder) => h(NTag, { 
      type: statusMap[row.status].type, 
      size: 'small',
      round: true
    }, () => statusMap[row.status].label) 
  },
  { 
    title: '设备', 
    key: 'equipmentName', 
    width: 140, 
    ellipsis: { tooltip: true },
    render: (row: WorkOrder) => row.equipmentName || h('span', { style: { color: '#999' } }, '未分配')
  },
  { 
    title: '操作员', 
    key: 'operatorName', 
    width: 100, 
    render: (row: WorkOrder) => row.operatorName || h('span', { style: { color: '#999' } }, '未分配')
  },
  { 
    title: '效率', 
    key: 'efficiency', 
    width: 90, 
    render: (row: WorkOrder) => {
      // 后端已计算为百分比数值（实际/计划*100），前端直接显示
      if (!row.efficiency) return h('span', { style: { color: '#999' } }, '-')
      const rate = Number(row.efficiency).toFixed(1)
      const color = Number(rate) >= 100 ? '#18a058' : Number(rate) >= 90 ? '#007aff' : '#f0a020'
      return h('span', { style: { color, fontWeight: 500 } }, `${rate}%`)
    }
  },
  {
    title: '操作', 
    key: 'actions', 
    width: 180, 
    fixed: 'right' as const,
    render: (row: WorkOrder) => {
      const btns = []
      
      if (row.status === 'PENDING') {
        // 派工按钮 - 仅ADMIN、MANAGER可见
        if (canManage) {
          btns.push(
            h(NTooltip, { trigger: 'hover' }, {
              trigger: () => h(NButton, { 
                size: 'small', 
                type: 'primary',
                secondary: true,
                onClick: () => emit('dispatch', row.id) 
              }, { 
                icon: () => h(NIcon, { component: SendOutline }),
                default: () => '派工'
              }),
              default: () => '分配设备和操作员'
            })
          )
        }
        // 取消按钮 - 仅ADMIN、MANAGER可见
        if (canManage) {
          btns.push(
            h(NButton, { 
              size: 'small', 
              type: 'error',
              quaternary: true,
              onClick: () => emit('cancel', row.id) 
            }, { 
              icon: () => h(NIcon, { component: CloseOutline }),
              default: () => '取消'
            })
          )
        }
      }
      
      if (row.status === 'DISPATCHED') {
        // 开始按钮 - 所有用户可见
        btns.push(
          h(NButton, { 
            size: 'small', 
            type: 'success',
            secondary: true,
            onClick: () => emit('start', row.id) 
          }, { 
            icon: () => h(NIcon, { component: PlayOutline }),
            default: () => '开始'
          })
        )
        // 取消按钮 - 仅ADMIN、MANAGER可见
        if (canManage) {
          btns.push(
            h(NButton, { 
              size: 'small', 
              type: 'error',
              quaternary: true,
              onClick: () => emit('cancel', row.id) 
            }, { 
              icon: () => h(NIcon, { component: CloseOutline }),
              default: () => '取消'
            })
          )
        }
      }
      
      if (row.status === 'IN_PROGRESS') {
        // 完成按钮 - 所有用户可见
        btns.push(
          h(NButton, { 
            size: 'small', 
            type: 'success',
            onClick: () => emit('complete', row.id) 
          }, { 
            icon: () => h(NIcon, { component: CheckmarkOutline }),
            default: () => '完成'
          })
        )
      }
      
      if (btns.length === 0) {
        return h('span', { style: { color: '#999', fontSize: '12px' } }, '无可用操作')
      }
      
      return h(NSpace, { size: 'small' }, () => btns)
    }
  }
]
</script>

<template>
  <NDataTable 
    :columns="columns" 
    :data="data" 
    :loading="loading" 
    :scroll-x="1000" 
    :bordered="false"
    :single-line="false"
    striped
    size="small"
  />
</template>

<style scoped>
:deep(.n-data-table) {
  border-radius: var(--radius-lg);
  overflow: hidden;
}

:deep(.n-data-table-th) {
  background: var(--bg-tertiary) !important;
  font-weight: 600;
  color: var(--text-primary) !important;
}

:deep(.n-data-table-td) {
  background: var(--bg-secondary) !important;
  color: var(--text-secondary) !important;
}

:deep(.n-data-table-tr:hover .n-data-table-td) {
  background: var(--bg-tertiary) !important;
}
</style>
