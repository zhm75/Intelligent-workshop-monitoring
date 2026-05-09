<template>
  <div class="workorder-page">
    <!-- 工具栏 -->
    <div class="page-toolbar fade-in">
      <NSelect 
        v-model:value="statusFilter" 
        :options="statusOptions" 
        placeholder="筛选状态"
        class="status-select"
        @update:value="fetchData" 
      />
      <button v-role="['ADMIN', 'MANAGER']" class="btn btn--primary" @click="showFormModal = true">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="12" y1="5" x2="12" y2="19"/>
          <line x1="5" y1="12" x2="19" y2="12"/>
        </svg>
        新建工单
      </button>
    </div>

    <!-- 工单表格 -->
    <div class="table-container glass-card slide-up">
      <WorkOrderTable 
        :data="workOrderStore.workOrders" 
        :loading="workOrderStore.loading"
        @dispatch="handleDispatch" 
        @start="handleStart" 
        @complete="handleComplete" 
        @cancel="handleCancel" 
      />
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper">
      <NPagination 
        :page="page" 
        :page-size="pageSize" 
        :item-count="workOrderStore.total" 
        @update:page="handlePageChange" 
      />
    </div>

    <!-- 弹窗 -->
    <WorkOrderFormModal v-model:show="showFormModal" @success="fetchData" />
    <DispatchModal v-model:show="showDispatchModal" :work-order-id="currentId" @success="fetchData" />
    <CompleteModal v-model:show="showCompleteModal" :work-order-id="currentId" @success="fetchData" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { NSelect, NPagination, useMessage, useDialog } from 'naive-ui'
import { useWorkOrderStore } from '@/stores/workOrder'
import type { WorkOrderStatus } from '@/types'
import WorkOrderTable from '@/components/WorkOrderTable.vue'
import WorkOrderFormModal from '@/components/WorkOrderFormModal.vue'
import DispatchModal from '@/components/DispatchModal.vue'
import CompleteModal from '@/components/CompleteModal.vue'

const message = useMessage()
const dialog = useDialog()
const workOrderStore = useWorkOrderStore()

const statusFilter = ref<WorkOrderStatus | null>(null)
const page = ref(1)
const pageSize = ref(10)

const showFormModal = ref(false)
const showDispatchModal = ref(false)
const showCompleteModal = ref(false)
const currentId = ref<number | null>(null)

const statusOptions = [
  { label: '全部状态', value: null },
  { label: '待派工', value: 'PENDING' },
  { label: '已派工', value: 'DISPATCHED' },
  { label: '进行中', value: 'IN_PROGRESS' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已取消', value: 'CANCELLED' }
]

function fetchData() {
  workOrderStore.fetchWorkOrders({
    status: statusFilter.value || undefined,
    page: page.value - 1,  // 后端分页从0开始
    size: pageSize.value
  })
}

function handleDispatch(id: number) {
  currentId.value = id
  showDispatchModal.value = true
}

async function handleStart(id: number) {
  try {
    await workOrderStore.startWorkOrder(id)
    message.success('工单已开始')
  } catch {
    // 错误已在请求拦截器中处理
  }
}

function handleComplete(id: number) {
  currentId.value = id
  showCompleteModal.value = true
}

function handleCancel(id: number) {
  dialog.warning({
    title: '确认取消',
    content: '确定要取消该工单吗？',
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await workOrderStore.cancelWorkOrder(id)
        message.success('工单已取消')
      } catch {
        // 错误已在请求拦截器中处理
      }
    }
  })
}

function handlePageChange(p: number) {
  page.value = p
  fetchData()
}

onMounted(fetchData)
</script>

<style scoped>
.workorder-page {
  min-height: 100%;
}

.page-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-6);
  gap: var(--space-4);
}

.status-select {
  width: 160px;
}

.btn {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-3) var(--space-5);
  border-radius: var(--radius-lg);
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-normal);
}

.btn svg {
  width: 18px;
  height: 18px;
}

.btn--primary {
  background: linear-gradient(135deg, var(--primary), var(--primary-light));
  color: white;
  border: none;
}

.btn--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px var(--primary-glow);
}

.table-container {
  padding: var(--space-5);
  margin-bottom: var(--space-5);
  background: #1E293BF2;
  border: 1px solid #47556566;
  border-radius: var(--radius-lg);
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 640px) {
  .page-toolbar {
    flex-direction: column;
    align-items: stretch;
  }
  
  .status-select {
    width: 100%;
  }
}
</style>
