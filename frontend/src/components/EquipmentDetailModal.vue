<!-- 设备详情弹窗 -->
<script setup lang="ts">
import { ref, watch } from 'vue'
import { NModal, NTag, NTimeline, NTimelineItem, NSpin, NScrollbar } from 'naive-ui'
import type { Equipment, EquipmentStatus, EquipmentStatusHistory } from '@/types'
import { equipmentApi } from '@/api/equipment'

const props = defineProps<{ show: boolean; equipmentId: number | null }>()
const emit = defineEmits<{ (e: 'update:show', v: boolean): void }>()

const loading = ref(false)
const equipment = ref<Equipment | null>(null)
const history = ref<EquipmentStatusHistory[]>([])

// 状态映射
const statusMap: Record<EquipmentStatus, { label: string; type: 'success' | 'info' | 'error' | 'warning'; color: string }> = {
  RUNNING: { label: '运行中', type: 'success', color: '#10B981' },
  IDLE: { label: '空闲', type: 'info', color: '#3B82F6' },
  FAULT: { label: '故障', type: 'error', color: '#EF4444' },
  MAINTENANCE: { label: '维护中', type: 'warning', color: '#F59E0B' }
}

// 类型映射
const typeMap: Record<string, string> = {
  CNC_MACHINE: '数控机床',
  ASSEMBLY_LINE: '装配线',
  WELDING_ROBOT: '焊接机器人',
  PACKAGING_MACHINE: '包装机'
}

// 监听弹窗显示，加载设备详情和状态历史
watch(() => [props.show, props.equipmentId] as const, async ([show, id]) => {
  if (show && id) {
    loading.value = true
    try {
      const [eq, hist] = await Promise.all([
        equipmentApi.getById(id as number),
        equipmentApi.getStatusHistory(id as number)
      ])
      equipment.value = eq
      history.value = hist
    } finally {
      loading.value = false
    }
  }
}, { immediate: true })

// 格式化日期时间
function formatDateTime(dateStr: string | null): string {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}
</script>

<template>
  <NModal 
    :show="show" 
    preset="card" 
    :style="{ width: '720px', maxHeight: '85vh' }"
    :bordered="false"
    :segmented="{ content: true }"
    @close="emit('update:show', false)"
  >
    <template #header>
      <div class="modal-header">
        <span class="modal-title">设备详情</span>
        <NTag v-if="equipment" :type="statusMap[equipment.status].type" size="small">
          {{ statusMap[equipment.status].label }}
        </NTag>
      </div>
    </template>

    <NSpin :show="loading">
      <template v-if="equipment">
        <!-- 设备基本信息卡片 -->
        <div class="info-card">
          <div class="info-header">
            <div class="equipment-name">{{ equipment.name }}</div>
            <div class="equipment-code">{{ equipment.code }}</div>
          </div>
          
          <!-- 核心指标 -->
          <div class="metrics-grid">
            <div class="metric-item">
              <div class="metric-icon temperature">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M14 14.76V3.5a2.5 2.5 0 0 0-5 0v11.26a4.5 4.5 0 1 0 5 0z"/>
                </svg>
              </div>
              <div class="metric-content">
                <div class="metric-value">{{ equipment.temperature }}<span class="metric-unit">°C</span></div>
                <div class="metric-label">当前温度</div>
              </div>
            </div>
            <div class="metric-item">
              <div class="metric-icon runtime">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <polyline points="12,6 12,12 16,14"/>
                </svg>
              </div>
              <div class="metric-content">
                <div class="metric-value">{{ equipment.runningHours }}<span class="metric-unit">h</span></div>
                <div class="metric-label">运行时长</div>
              </div>
            </div>
            <div class="metric-item">
              <div class="metric-icon output">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"/>
                </svg>
              </div>
              <div class="metric-content">
                <div class="metric-value">{{ equipment.todayOutput }}</div>
                <div class="metric-label">今日产量</div>
              </div>
            </div>
          </div>

          <!-- 详细信息 -->
          <div class="detail-grid">
            <div class="detail-item">
              <span class="detail-label">设备类型</span>
              <span class="detail-value">{{ typeMap[equipment.type] || equipment.type }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">所在位置</span>
              <span class="detail-value">{{ equipment.location || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">上次维护</span>
              <span class="detail-value">{{ formatDateTime(equipment.lastMaintenance) }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">创建时间</span>
              <span class="detail-value">{{ formatDateTime(equipment.createdAt) }}</span>
            </div>
          </div>
        </div>

        <!-- 状态变更记录 -->
        <div class="history-section">
          <div class="section-title">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M12 8v4l3 3"/>
              <circle cx="12" cy="12" r="10"/>
            </svg>
            状态变更记录
          </div>
          <NScrollbar style="max-height: 280px">
            <NTimeline v-if="history.length" class="history-timeline">
              <NTimelineItem v-for="h in history" :key="h.id" :time="formatDateTime(h.changedAt)">
                <div class="timeline-content">
                  <div class="status-change">
                    <template v-if="h.oldStatus">
                      <NTag :type="statusMap[h.oldStatus]?.type || 'default'" size="small">
                        {{ statusMap[h.oldStatus]?.label || '未知' }}
                      </NTag>
                      <svg class="arrow-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M5 12h14M12 5l7 7-7 7"/>
                      </svg>
                    </template>
                    <NTag :type="statusMap[h.newStatus]?.type || 'default'" size="small">
                      {{ statusMap[h.newStatus]?.label || '未知' }}
                    </NTag>
                  </div>
                  <div v-if="h.reason" class="change-reason">{{ h.reason }}</div>
                </div>
              </NTimelineItem>
            </NTimeline>
            <div v-else class="empty-history">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
                <line x1="16" y1="2" x2="16" y2="6"/>
                <line x1="8" y1="2" x2="8" y2="6"/>
                <line x1="3" y1="10" x2="21" y2="10"/>
              </svg>
              <span>暂无状态变更记录</span>
            </div>
          </NScrollbar>
        </div>
      </template>
    </NSpin>
  </NModal>
</template>

<style scoped>
/* 弹窗头部 */
.modal-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.modal-title {
  font-size: 1.125rem;
  font-weight: 600;
  color: #F1F5F9;
}

/* 信息卡片 */
.info-card {
  background: linear-gradient(135deg, #1E293B 0%, #0F172A 100%);
  border: 1px solid #334155;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
}

.info-header {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #334155;
}

.equipment-name {
  font-size: 1.25rem;
  font-weight: 600;
  color: #F1F5F9;
  margin-bottom: 4px;
}

.equipment-code {
  font-size: 0.875rem;
  color: #64748B;
  font-family: monospace;
}

/* 核心指标网格 */
.metrics-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.metric-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: #0F172A80;
  border-radius: 10px;
  border: 1px solid #33415580;
}

.metric-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.metric-icon svg {
  width: 22px;
  height: 22px;
}

.metric-icon.temperature {
  background: linear-gradient(135deg, #EF444420 0%, #EF444410 100%);
  color: #EF4444;
}

.metric-icon.runtime {
  background: linear-gradient(135deg, #3B82F620 0%, #3B82F610 100%);
  color: #3B82F6;
}

.metric-icon.output {
  background: linear-gradient(135deg, #10B98120 0%, #10B98110 100%);
  color: #10B981;
}

.metric-content {
  flex: 1;
  min-width: 0;
}

.metric-value {
  font-size: 1.5rem;
  font-weight: 700;
  color: #F1F5F9;
  line-height: 1.2;
}

.metric-unit {
  font-size: 0.875rem;
  font-weight: 400;
  color: #94A3B8;
  margin-left: 2px;
}

.metric-label {
  font-size: 0.75rem;
  color: #64748B;
  margin-top: 2px;
}

/* 详细信息网格 */
.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 14px;
  background: #0F172A60;
  border-radius: 8px;
}

.detail-label {
  font-size: 0.875rem;
  color: #64748B;
}

.detail-value {
  font-size: 0.875rem;
  color: #E2E8F0;
  font-weight: 500;
}

/* 状态变更记录区域 */
.history-section {
  background: #1E293B80;
  border: 1px solid #334155;
  border-radius: 12px;
  padding: 16px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 0.9375rem;
  font-weight: 600;
  color: #E2E8F0;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #33415580;
}

.section-title svg {
  width: 18px;
  height: 18px;
  color: #3B82F6;
}

.history-timeline {
  padding: 0 8px;
}

.timeline-content {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.status-change {
  display: flex;
  align-items: center;
  gap: 8px;
}

.arrow-icon {
  width: 16px;
  height: 16px;
  color: #64748B;
}

.change-reason {
  font-size: 0.8125rem;
  color: #94A3B8;
  padding-left: 4px;
}

.empty-history {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 32px;
  color: #64748B;
  gap: 12px;
}

.empty-history svg {
  width: 40px;
  height: 40px;
  opacity: 0.5;
}

.empty-history span {
  font-size: 0.875rem;
}

/* 响应式适配 */
@media (max-width: 640px) {
  .metrics-grid {
    grid-template-columns: 1fr;
  }
  
  .detail-grid {
    grid-template-columns: 1fr;
  }
}
</style>
