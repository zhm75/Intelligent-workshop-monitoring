<template>
  <div class="equipment-page">
    <!-- 工具栏 -->
    <div class="page-toolbar fade-in">
      <NSelect 
        v-model:value="statusFilter" 
        :options="statusOptions" 
        placeholder="筛选状态" 
        clearable
        class="status-select"
      />
      <button v-role="['ADMIN', 'MANAGER']" class="btn btn--primary" @click="handleAdd">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="12" y1="5" x2="12" y2="19"/>
          <line x1="5" y1="12" x2="19" y2="12"/>
        </svg>
        新增设备
      </button>
    </div>

    <!-- 设备列表 -->
    <NSpin :show="equipmentStore.loading">
      <div v-if="filteredList.length" class="equipment-grid slide-up">
        <EquipmentCard 
          v-for="eq in paginatedList" 
          :key="eq.id" 
          :equipment="eq" 
          @view="handleView" 
          @edit="handleEdit" 
          @change-status="handleChangeStatus"
          @delete="handleDelete"
        />
      </div>
      <div v-else class="empty-state">
        <svg class="empty-state__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
          <rect x="2" y="6" width="20" height="12" rx="2"/>
          <path d="M6 10h.01M10 10h.01"/>
          <path d="M14 10h4"/>
        </svg>
        <span>暂无设备数据</span>
      </div>
    </NSpin>

    <!-- 分页 -->
    <div v-if="filteredList.length > 0" class="pagination-container fade-in">
      <NPagination
        v-model:page="currentPage"
        :page-size="pageSize"
        :item-count="filteredList.length"
        :page-sizes="[8, 12, 16, 24]"
        show-size-picker
        @update:page-size="handlePageSizeChange"
      />
    </div>

    <!-- 弹窗 -->
    <EquipmentFormModal v-model:show="showFormModal" :equipment="currentEquipment" @success="handleSuccess" />
    <EquipmentDetailModal v-model:show="showDetailModal" :equipment-id="detailId" />
    <EquipmentStatusModal v-model:show="showStatusModal" :equipment="currentEquipment" @success="handleSuccess" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, computed, watch } from 'vue'
import { NSelect, NSpin, NPagination, useDialog, useMessage } from 'naive-ui'
import { useEquipmentStore } from '@/stores/equipment'
import type { Equipment, EquipmentStatus } from '@/types'
import EquipmentCard from '@/components/EquipmentCard.vue'
import EquipmentFormModal from '@/components/EquipmentFormModal.vue'
import EquipmentDetailModal from '@/components/EquipmentDetailModal.vue'
import EquipmentStatusModal from '@/components/EquipmentStatusModal.vue'

const equipmentStore = useEquipmentStore()
const statusFilter = ref<EquipmentStatus | null>(null)
const dialog = useDialog()
const message = useMessage()

// 分页相关
const currentPage = ref(1)
const pageSize = ref(24)

const showFormModal = ref(false)
const showDetailModal = ref(false)
const showStatusModal = ref(false)
const currentEquipment = ref<Equipment | null>(null)
const detailId = ref<number | null>(null)

const statusOptions = [
  { label: '全部状态', value: null },
  { label: '运行中', value: 'RUNNING' },
  { label: '空闲', value: 'IDLE' },
  { label: '故障', value: 'FAULT' },
  { label: '维护中', value: 'MAINTENANCE' }
]

// 根据状态筛选后的列表
const filteredList = computed(() => {
  if (!statusFilter.value) return equipmentStore.list
  return equipmentStore.list.filter(e => e.status === statusFilter.value)
})

// 分页后的列表
const paginatedList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredList.value.slice(start, end)
})

// 筛选条件变化时重置页码
watch(statusFilter, () => {
  currentPage.value = 1
})

// 每页条数变化处理
function handlePageSizeChange(size: number) {
  pageSize.value = size
  currentPage.value = 1
}

function handleAdd() {
  currentEquipment.value = null
  showFormModal.value = true
}

function handleEdit(id: number) {
  currentEquipment.value = equipmentStore.list.find(e => e.id === id) || null
  showFormModal.value = true
}

function handleView(id: number) {
  detailId.value = id
  showDetailModal.value = true
}

function handleChangeStatus(id: number) {
  currentEquipment.value = equipmentStore.list.find(e => e.id === id) || null
  showStatusModal.value = true
}

// 删除设备（带确认弹窗）
function handleDelete(id: number) {
  const equipment = equipmentStore.list.find(e => e.id === id)
  if (!equipment) return
  
  dialog.warning({
    title: '确认删除',
    content: `确定要删除设备「${equipment.name}」(${equipment.code}) 吗？此操作不可恢复。`,
    positiveText: '确定删除',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await equipmentStore.deleteEquipment(id)
        message.success('设备删除成功')
      } catch {
        // 错误已在请求拦截器中处理
      }
    }
  })
}

function handleSuccess() {
  equipmentStore.fetchList()
}

onMounted(() => equipmentStore.fetchList())
</script>

<style scoped>
.equipment-page {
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

.equipment-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: var(--space-12);
  color: var(--text-muted);
  gap: var(--space-4);
}

.empty-state__icon {
  width: 64px;
  height: 64px;
  opacity: 0.5;
}

@media (max-width: 640px) {
  .page-toolbar {
    flex-direction: column;
    align-items: stretch;
  }
  
  .status-select {
    width: 100%;
  }
  
  .equipment-grid {
    grid-template-columns: 1fr;
  }
}

/* 分页容器样式 */
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: var(--space-6);
  padding: var(--space-4);
}
</style>
