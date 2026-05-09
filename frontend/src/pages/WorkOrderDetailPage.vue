<!-- 工单详情页面 -->
<template>
  <div class="workorder-detail-page">
    <!-- 返回按钮 -->
    <div class="page-header fade-in">
      <button class="btn-back" @click="goBack">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M19 12H5M12 19l-7-7 7-7"/>
        </svg>
        返回工单列表
      </button>
    </div>

    <NSpin :show="loading">
      <template v-if="workOrder">
        <!-- 基本信息卡片 -->
        <div class="info-card glass-card slide-up">
          <div class="card-header">
            <h2 class="card-title">
              <span class="order-no">{{ workOrder.orderNo }}</span>
              <NTag :type="statusMap[workOrder.status].type" size="large">
                {{ statusMap[workOrder.status].label }}
              </NTag>
            </h2>
            <div class="card-actions">
              <!-- 根据状态显示操作按钮 -->
              <template v-if="workOrder.status === 'PENDING'">
                <button v-role="['ADMIN', 'MANAGER']" class="btn btn--primary" @click="handleDispatch">
                  派工
                </button>
                <button v-role="['ADMIN', 'MANAGER']" class="btn btn--danger" @click="handleCancel">
                  取消
                </button>
              </template>
              <template v-if="workOrder.status === 'DISPATCHED'">
                <button class="btn btn--success" @click="handleStart">
                  开始执行
                </button>
                <button v-role="['ADMIN', 'MANAGER']" class="btn btn--danger" @click="handleCancel">
                  取消
                </button>
              </template>
              <template v-if="workOrder.status === 'IN_PROGRESS'">
                <button class="btn btn--success" @click="handleComplete">
                  完成工单
                </button>
              </template>
            </div>
          </div>

          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">产品名称</span>
              <span class="info-value">{{ workOrder.productName }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">计划数量</span>
              <span class="info-value">{{ workOrder.plannedQuantity }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">实际数量</span>
              <span class="info-value" :class="{ 'text-success': workOrder.actualQuantity > 0 }">
                {{ workOrder.actualQuantity || '-' }}
              </span>
            </div>
            <div class="info-item">
              <span class="info-label">完成效率</span>
              <span class="info-value" :class="efficiencyClass">
                {{ workOrder.efficiency ? `${Number(workOrder.efficiency).toFixed(1)}%` : '-' }}
              </span>
            </div>
            <div class="info-item">
              <span class="info-label">分配设备</span>
              <span class="info-value">{{ workOrder.equipmentName || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">操作员</span>
              <span class="info-value">{{ workOrder.operatorName || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">计划开始</span>
              <span class="info-value">{{ formatTime(workOrder.plannedStartTime) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">计划结束</span>
              <span class="info-value">{{ formatTime(workOrder.plannedEndTime) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">实际开始</span>
              <span class="info-value">{{ formatTime(workOrder.actualStartTime) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">实际结束</span>
              <span class="info-value">{{ formatTime(workOrder.actualEndTime) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">创建时间</span>
              <span class="info-value">{{ formatTime(workOrder.createdAt) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">更新时间</span>
              <span class="info-value">{{ formatTime(workOrder.updatedAt) }}</span>
            </div>
            <div class="info-item full-width">
              <span class="info-label">备注</span>
              <span class="info-value">{{ workOrder.remark || '-' }}</span>
            </div>
          </div>
        </div>

        <!-- 状态变更历史 -->
        <div class="history-card glass-card slide-up">
          <h3 class="section-title">状态变更记录</h3>
          <div class="timeline" v-if="history.length">
            <div class="timeline-item" v-for="item in history" :key="item.id">
              <div class="timeline-dot"></div>
              <div class="timeline-content">
                <div class="timeline-header">
                  <div class="status-change">
                    <NTag :type="statusMap[item.oldStatus]?.type || 'default'" size="small">
                      {{ statusMap[item.oldStatus]?.label || item.oldStatus || '新建' }}
                    </NTag>
                    <span class="arrow">→</span>
                    <NTag :type="statusMap[item.newStatus]?.type || 'default'" size="small">
                      {{ statusMap[item.newStatus]?.label || item.newStatus }}
                    </NTag>
                  </div>
                  <div class="timeline-info">
                    <span v-if="item.operatorName" class="timeline-operator">{{ item.operatorName }}</span>
                    <span class="timeline-time">{{ formatTime(item.changedAt) }}</span>
                  </div>
                </div>
                <div class="timeline-remark" v-if="item.remark">{{ item.remark }}</div>
              </div>
            </div>
          </div>
          <div v-else class="empty-history">暂无状态变更记录</div>
        </div>
      </template>
    </NSpin>

    <!-- 弹窗 -->
    <DispatchModal v-model:show="showDispatchModal" :work-order-id="workOrderId" @success="fetchData" />
    <CompleteModal v-model:show="showCompleteModal" :work-order-id="workOrderId" @success="fetchData" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { NSpin, NTag, useMessage, useDialog } from 'naive-ui'
import type { WorkOrder, WorkOrderStatus } from '@/types'
import { workOrderApi } from '@/api/workOrder'
import DispatchModal from '@/components/DispatchModal.vue'
import CompleteModal from '@/components/CompleteModal.vue'

const route = useRoute()
const router = useRouter()
const message = useMessage()
const dialog = useDialog()

// 工单ID
const workOrderId = computed(() => Number(route.params.id))

// 数据状态
const loading = ref(false)
const workOrder = ref<WorkOrder | null>(null)
const history = ref<any[]>([])

// 弹窗状态
const showDispatchModal = ref(false)
const showCompleteModal = ref(false)

// 状态映射
const statusMap: Record<WorkOrderStatus, { label: string; type: 'default' | 'info' | 'success' | 'warning' | 'error' }> = {
  PENDING: { label: '待派工', type: 'default' },
  DISPATCHED: { label: '已派工', type: 'info' },
  IN_PROGRESS: { label: '进行中', type: 'warning' },
  COMPLETED: { label: '已完成', type: 'success' },
  CANCELLED: { label: '已取消', type: 'error' }
}

// 效率样式
const efficiencyClass = computed(() => {
  if (!workOrder.value?.efficiency) return ''
  const rate = Number(workOrder.value.efficiency)
  if (rate >= 100) return 'text-success'
  if (rate >= 90) return 'text-primary'
  return 'text-warning'
})

// 格式化时间
const formatTime = (time: string | null | undefined) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

// 返回列表
const goBack = () => {
  router.push('/work-order')
}

// 获取工单详情和历史
const fetchData = async () => {
  loading.value = true
  try {
    const [wo, hist] = await Promise.all([
      workOrderApi.getById(workOrderId.value),
      workOrderApi.getStatusHistory(workOrderId.value)
    ])
    workOrder.value = wo
    history.value = hist
  } catch (e: any) {
    message.error(e?.message || '获取工单详情失败')
  } finally {
    loading.value = false
  }
}

// 派工
const handleDispatch = () => {
  showDispatchModal.value = true
}

// 开始执行
const handleStart = async () => {
  try {
    await workOrderApi.start(workOrderId.value)
    message.success('工单已开始执行')
    fetchData()
  } catch {
    // 错误已在请求拦截器中处理
  }
}

// 完成工单
const handleComplete = () => {
  showCompleteModal.value = true
}

// 取消工单
const handleCancel = () => {
  dialog.warning({
    title: '确认取消',
    content: '确定要取消该工单吗？',
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await workOrderApi.cancel(workOrderId.value)
        message.success('工单已取消')
        fetchData()
      } catch {
        // 错误已在请求拦截器中处理
      }
    }
  })
}

onMounted(fetchData)
</script>

<style scoped>
.workorder-detail-page {
  min-height: 100%;
  padding-bottom: var(--space-6);
}

.page-header {
  margin-bottom: var(--space-6);
}

.btn-back {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-2) var(--space-4);
  background: transparent;
  border: 1px solid #475565;
  border-radius: var(--radius-lg);
  color: var(--text-secondary);
  font-size: 0.875rem;
  cursor: pointer;
  transition: all var(--transition-normal);
}

.btn-back:hover {
  background: var(--bg-tertiary);
  color: var(--text-primary);
  border-color: var(--primary);
}

.btn-back svg {
  width: 18px;
  height: 18px;
}

.info-card,
.history-card {
  padding: var(--space-6);
  margin-bottom: var(--space-5);
  background: #1E293BF2;
  border: 1px solid #47556566;
  border-radius: var(--radius-lg);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-6);
  padding-bottom: var(--space-4);
  border-bottom: 1px solid #475565;
}

.card-title {
  display: flex;
  align-items: center;
  gap: var(--space-4);
  margin: 0;
  font-size: 1.25rem;
  font-weight: 600;
}

.order-no {
  color: var(--primary);
}

.card-actions {
  display: flex;
  gap: var(--space-3);
}

.btn {
  padding: var(--space-2) var(--space-5);
  border: none;
  border-radius: var(--radius-md);
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-normal);
}

.btn--primary {
  background: var(--primary);
  color: white;
}

.btn--primary:hover {
  background: var(--primary-light);
}

.btn--success {
  background: #18a058;
  color: white;
}

.btn--success:hover {
  background: #36ad6a;
}

.btn--danger {
  background: transparent;
  border: 1px solid #ef4444;
  color: #ef4444;
}

.btn--danger:hover {
  background: #ef444420;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--space-5);
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: var(--space-1);
}

.info-item.full-width {
  grid-column: span 4;
}

.info-label {
  font-size: 0.75rem;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-value {
  font-size: 0.9375rem;
  color: var(--text-primary);
  font-weight: 500;
}

.text-success {
  color: #18a058;
}

.text-primary {
  color: var(--primary);
}

.text-warning {
  color: #f0a020;
}

.section-title {
  margin: 0 0 var(--space-5);
  font-size: 1rem;
  font-weight: 600;
  color: var(--text-primary);
}

.timeline {
  position: relative;
  padding-left: var(--space-6);
}

.timeline::before {
  content: '';
  position: absolute;
  left: 6px;
  top: 0;
  bottom: 0;
  width: 2px;
  background: #475565;
}

.timeline-item {
  position: relative;
  padding-bottom: var(--space-5);
}

.timeline-item:last-child {
  padding-bottom: 0;
}

.timeline-dot {
  position: absolute;
  left: calc(-1 * var(--space-6) + 2px);
  top: 4px;
  width: 10px;
  height: 10px;
  background: var(--primary);
  border-radius: 50%;
  border: 2px solid var(--bg-secondary);
}

.timeline-content {
  background: var(--bg-tertiary);
  padding: var(--space-4);
  border-radius: var(--radius-md);
}

.timeline-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-2);
  margin-bottom: var(--space-2);
}

.status-change {
  display: flex;
  align-items: center;
  gap: var(--space-2);
}

.arrow {
  color: var(--text-muted);
}

.timeline-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.timeline-time {
  font-size: 0.75rem;
  color: var(--text-muted);
}

.timeline-operator {
  font-size: 0.75rem;
  color: #60A5FA;
}

.timeline-remark {
  margin-top: var(--space-2);
  font-size: 0.875rem;
  color: var(--text-secondary);
}

.empty-history {
  color: var(--text-muted);
  text-align: center;
  padding: var(--space-6);
}

@media (max-width: 768px) {
  .info-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .info-item.full-width {
    grid-column: span 2;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--space-4);
  }
}
</style>
