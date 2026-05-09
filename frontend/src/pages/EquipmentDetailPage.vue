<!-- 设备详情页面 -->
<template>
  <div class="equipment-detail-page">
    <!-- 返回按钮 -->
    <div class="page-header fade-in">
      <button class="back-btn" @click="goBack">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M19 12H5M12 19l-7-7 7-7"/>
        </svg>
        返回设备列表
      </button>
      <div class="header-actions">
        <button v-if="canEdit" class="btn btn--secondary" @click="handleEdit">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
            <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
          </svg>
          编辑
        </button>
        <button v-if="canChangeStatus" class="btn btn--primary" @click="handleChangeStatus">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M12 2v4M12 18v4M4.93 4.93l2.83 2.83M16.24 16.24l2.83 2.83M2 12h4M18 12h4M4.93 19.07l2.83-2.83M16.24 7.76l2.83-2.83"/>
          </svg>
          变更状态
        </button>
      </div>
    </div>

    <NSpin :show="loading">
      <template v-if="equipment">
        <!-- 设备概览卡片 -->
        <div class="overview-card slide-up">
          <div class="overview-header">
            <div class="equipment-info">
              <div class="equipment-name">{{ equipment.name }}</div>
              <div class="equipment-meta">
                <span class="equipment-code">{{ equipment.code }}</span>
                <span class="separator">|</span>
                <span class="equipment-type">{{ typeMap[equipment.type] || equipment.type }}</span>
              </div>
            </div>
            <NTag :type="statusMap[equipment.status].type" size="large" round>
              <template #icon>
                <div class="status-dot" :style="{ background: statusMap[equipment.status].color }"></div>
              </template>
              {{ statusMap[equipment.status].label }}
            </NTag>
          </div>

          <!-- 核心指标 -->
          <div class="metrics-row">
            <div class="metric-card temperature">
              <div class="metric-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M14 14.76V3.5a2.5 2.5 0 0 0-5 0v11.26a4.5 4.5 0 1 0 5 0z"/>
                </svg>
              </div>
              <div class="metric-body">
                <div class="metric-value">{{ equipment.temperature }}<span class="unit">°C</span></div>
                <div class="metric-label">当前温度</div>
              </div>
              <div class="metric-trend" :class="{ warning: equipment.temperature > 80 }">
                {{ equipment.temperature > 80 ? '偏高' : '正常' }}
              </div>
            </div>

            <div class="metric-card runtime">
              <div class="metric-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <polyline points="12,6 12,12 16,14"/>
                </svg>
              </div>
              <div class="metric-body">
                <div class="metric-value">{{ equipment.runningHours }}<span class="unit">h</span></div>
                <div class="metric-label">累计运行</div>
              </div>
              <div class="metric-trend">
                {{ Math.floor(equipment.runningHours / 24) }}天
              </div>
            </div>

            <div class="metric-card output">
              <div class="metric-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"/>
                </svg>
              </div>
              <div class="metric-body">
                <div class="metric-value">{{ equipment.todayOutput }}</div>
                <div class="metric-label">今日产量</div>
              </div>
              <div class="metric-trend success">
                生产中
              </div>
            </div>

            <div class="metric-card location">
              <div class="metric-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
                  <circle cx="12" cy="10" r="3"/>
                </svg>
              </div>
              <div class="metric-body">
                <div class="metric-value location-text">{{ equipment.location || '-' }}</div>
                <div class="metric-label">所在位置</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 详细信息区域 -->
        <div class="detail-section slide-up">
          <div class="section-grid">
            <!-- 基本信息 -->
            <div class="info-panel">
              <div class="panel-header">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="3" y="3" width="18" height="18" rx="2" ry="2"/>
                  <line x1="3" y1="9" x2="21" y2="9"/>
                  <line x1="9" y1="21" x2="9" y2="9"/>
                </svg>
                基本信息
              </div>
              <div class="panel-body">
                <div class="info-row">
                  <span class="info-label">设备编号</span>
                  <span class="info-value code">{{ equipment.code }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">设备名称</span>
                  <span class="info-value">{{ equipment.name }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">设备类型</span>
                  <span class="info-value">{{ typeMap[equipment.type] || equipment.type }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">当前状态</span>
                  <span class="info-value">
                    <NTag :type="statusMap[equipment.status].type" size="small">
                      {{ statusMap[equipment.status].label }}
                    </NTag>
                  </span>
                </div>
                <div class="info-row">
                  <span class="info-label">所在位置</span>
                  <span class="info-value">{{ equipment.location || '-' }}</span>
                </div>
              </div>
            </div>

            <!-- 运行信息 -->
            <div class="info-panel">
              <div class="panel-header">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="22,12 18,12 15,21 9,3 6,12 2,12"/>
                </svg>
                运行信息
              </div>
              <div class="panel-body">
                <div class="info-row">
                  <span class="info-label">当前温度</span>
                  <span class="info-value highlight">{{ equipment.temperature }}°C</span>
                </div>
                <div class="info-row">
                  <span class="info-label">累计运行时长</span>
                  <span class="info-value">{{ equipment.runningHours }} 小时</span>
                </div>
                <div class="info-row">
                  <span class="info-label">今日产量</span>
                  <span class="info-value highlight">{{ equipment.todayOutput }} 件</span>
                </div>
                <div class="info-row">
                  <span class="info-label">上次维护时间</span>
                  <span class="info-value">{{ formatDateTime(equipment.lastMaintenance) }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">创建时间</span>
                  <span class="info-value">{{ formatDateTime(equipment.createdAt) }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 状态变更历史 -->
        <div class="history-section slide-up">
          <div class="section-header">
            <div class="section-title">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M12 8v4l3 3"/>
                <circle cx="12" cy="12" r="10"/>
              </svg>
              状态变更记录
            </div>
            <div class="header-right">
              <NSelect
                v-model:value="historyStatusFilter"
                :options="historyFilterOptions"
                placeholder="筛选状态"
                clearable
                size="small"
                style="width: 120px"
              />
              <span class="record-count">共 {{ filteredHistory.length }} 条记录</span>
            </div>
          </div>
          
          <div class="history-content">
            <NScrollbar style="max-height: 400px">
              <div v-if="filteredHistory.length" class="timeline-list">
                <div v-for="(h, index) in filteredHistory" :key="h.id" class="timeline-item">
                  <div class="timeline-dot" :class="statusMap[h.newStatus]?.type || 'default'"></div>
                  <div class="timeline-connector" v-if="index < filteredHistory.length - 1"></div>
                  <div class="timeline-card">
                    <div class="timeline-header">
                      <div class="status-change">
                        <template v-if="h.oldStatus">
                          <NTag :type="statusMap[h.oldStatus]?.type || 'default'" size="small">
                            {{ statusMap[h.oldStatus]?.label || '未知' }}
                          </NTag>
                          <svg class="arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <path d="M5 12h14M12 5l7 7-7 7"/>
                          </svg>
                        </template>
                        <NTag :type="statusMap[h.newStatus]?.type || 'default'" size="small">
                          {{ statusMap[h.newStatus]?.label || '未知' }}
                        </NTag>
                      </div>
                      <div class="timeline-info">
                        <span v-if="h.operatorName" class="timeline-operator">{{ h.operatorName }}</span>
                        <span class="timeline-time">{{ formatDateTime(h.changedAt) }}</span>
                      </div>
                    </div>
                    <div v-if="h.reason" class="timeline-reason">
                      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
                      </svg>
                      {{ h.reason }}
                    </div>
                  </div>
                </div>
              </div>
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
        </div>
      </template>

      <!-- 加载失败 -->
      <div v-else-if="!loading" class="error-state">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
          <circle cx="12" cy="12" r="10"/>
          <line x1="12" y1="8" x2="12" y2="12"/>
          <line x1="12" y1="16" x2="12.01" y2="16"/>
        </svg>
        <span>设备信息加载失败</span>
        <button class="btn btn--primary" @click="loadData">重新加载</button>
      </div>
    </NSpin>

    <!-- 编辑弹窗 -->
    <EquipmentFormModal v-model:show="showFormModal" :equipment="equipment" @success="loadData" />
    <!-- 状态变更弹窗 -->
    <EquipmentStatusModal v-model:show="showStatusModal" :equipment="equipment" @success="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { NSpin, NTag, NScrollbar, NSelect, useMessage } from 'naive-ui'
import type { Equipment, EquipmentStatus, EquipmentStatusHistory } from '@/types'
import { equipmentApi } from '@/api/equipment'
import { usePermission } from '@/composables/usePermission'
import EquipmentFormModal from '@/components/EquipmentFormModal.vue'
import EquipmentStatusModal from '@/components/EquipmentStatusModal.vue'

const route = useRoute()
const router = useRouter()
const message = useMessage()
const { hasAnyRole } = usePermission()

// 是否可以编辑设备（仅ADMIN、MANAGER）
const canEdit = computed(() => hasAnyRole(['ADMIN', 'MANAGER']))

// 是否可以变更设备状态（ADMIN、MANAGER、OPERATOR都可以）
const canChangeStatus = computed(() => hasAnyRole(['ADMIN', 'MANAGER', 'OPERATOR']))

const loading = ref(false)
const equipment = ref<Equipment | null>(null)
const history = ref<EquipmentStatusHistory[]>([])
const showFormModal = ref(false)
const showStatusModal = ref(false)

// 状态历史筛选
const historyStatusFilter = ref<EquipmentStatus | null>(null)

// 筛选选项
const historyFilterOptions = [
  { label: '运行中', value: 'RUNNING' },
  { label: '空闲', value: 'IDLE' },
  { label: '故障', value: 'FAULT' },
  { label: '维护中', value: 'MAINTENANCE' }
]

// 筛选后的历史记录
const filteredHistory = computed(() => {
  if (!historyStatusFilter.value) return history.value
  return history.value.filter(h => h.newStatus === historyStatusFilter.value)
})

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

// 加载设备数据
async function loadData() {
  const id = Number(route.params.id)
  if (!id || isNaN(id)) {
    message.error('无效的设备ID')
    router.push('/equipment')
    return
  }

  loading.value = true
  try {
    const [eq, hist] = await Promise.all([
      equipmentApi.getById(id),
      equipmentApi.getStatusHistory(id)
    ])
    equipment.value = eq
    history.value = hist
  } catch (e) {
    message.error('加载设备信息失败')
  } finally {
    loading.value = false
  }
}

// 返回列表
function goBack() {
  router.push('/equipment')
}

// 编辑设备
function handleEdit() {
  showFormModal.value = true
}

// 变更状态
function handleChangeStatus() {
  showStatusModal.value = true
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.equipment-detail-page {
  min-height: 100%;
  padding-bottom: var(--space-6);
}

/* 页面头部 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-6);
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  background: transparent;
  border: 1px solid #334155;
  border-radius: 8px;
  color: #94A3B8;
  font-size: 0.875rem;
  cursor: pointer;
  transition: all 0.2s;
}

.back-btn:hover {
  background: #1E293B;
  color: #E2E8F0;
  border-color: #475569;
}

.back-btn svg {
  width: 18px;
  height: 18px;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn svg {
  width: 18px;
  height: 18px;
}

.btn--primary {
  background: linear-gradient(135deg, #007AFF, #0056CC);
  color: white;
  border: none;
}

.btn--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px #007AFF40;
}

.btn--secondary {
  background: #1E293B;
  color: #E2E8F0;
  border: 1px solid #334155;
}

.btn--secondary:hover {
  background: #334155;
  border-color: #475569;
}

/* 概览卡片 */
.overview-card {
  background: linear-gradient(135deg, #1E293B 0%, #0F172A 100%);
  border: 1px solid #334155;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
}

.overview-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid #33415580;
}

.equipment-name {
  font-size: 1.5rem;
  font-weight: 700;
  color: #F1F5F9;
  margin-bottom: 8px;
}

.equipment-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #64748B;
  font-size: 0.875rem;
}

.equipment-code {
  font-family: monospace;
  color: #007AFF;
}

.separator {
  color: #475569;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-right: 4px;
}

/* 指标行 */
.metrics-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.metric-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: #0F172A80;
  border-radius: 12px;
  border: 1px solid #33415560;
  position: relative;
  overflow: hidden;
}

.metric-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
}

.metric-card.temperature::before { background: #EF4444; }
.metric-card.runtime::before { background: #3B82F6; }
.metric-card.output::before { background: #10B981; }
.metric-card.location::before { background: #06B6D4; }

.metric-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.metric-icon svg {
  width: 24px;
  height: 24px;
}

.metric-card.temperature .metric-icon {
  background: #EF444420;
  color: #EF4444;
}

.metric-card.runtime .metric-icon {
  background: #3B82F620;
  color: #3B82F6;
}

.metric-card.output .metric-icon {
  background: #10B98120;
  color: #10B981;
}

.metric-card.location .metric-icon {
  background: #06B6D420;
  color: #06B6D4;
}

.metric-body {
  flex: 1;
  min-width: 0;
}

.metric-value {
  font-size: 1.75rem;
  font-weight: 700;
  color: #F1F5F9;
  line-height: 1.2;
}

.metric-value.location-text {
  font-size: 1rem;
  font-weight: 600;
}

.metric-value .unit {
  font-size: 0.875rem;
  font-weight: 400;
  color: #94A3B8;
  margin-left: 2px;
}

.metric-label {
  font-size: 0.75rem;
  color: #64748B;
  margin-top: 4px;
}

.metric-trend {
  font-size: 0.75rem;
  padding: 4px 10px;
  border-radius: 20px;
  background: #33415580;
  color: #94A3B8;
}

.metric-trend.warning {
  background: #F59E0B20;
  color: #F59E0B;
}

.metric-trend.success {
  background: #10B98120;
  color: #10B981;
}

/* 详细信息区域 */
.detail-section {
  margin-bottom: 24px;
}

.section-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.info-panel {
  background: #1E293B80;
  border: 1px solid #334155;
  border-radius: 12px;
  overflow: hidden;
}

.panel-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 16px 20px;
  background: #0F172A60;
  border-bottom: 1px solid #33415580;
  font-size: 0.9375rem;
  font-weight: 600;
  color: #E2E8F0;
}

.panel-header svg {
  width: 18px;
  height: 18px;
  color: #007AFF;
}

.panel-body {
  padding: 8px 0;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  border-bottom: 1px solid #33415530;
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  font-size: 0.875rem;
  color: #64748B;
}

.info-value {
  font-size: 0.875rem;
  color: #E2E8F0;
  font-weight: 500;
}

.info-value.code {
  font-family: monospace;
  color: #007AFF;
}

.info-value.highlight {
  color: #10B981;
  font-weight: 600;
}

/* 状态变更历史 */
.history-section {
  background: #1E293B80;
  border: 1px solid #334155;
  border-radius: 12px;
  overflow: hidden;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: #0F172A60;
  border-bottom: 1px solid #33415580;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 0.9375rem;
  font-weight: 600;
  color: #E2E8F0;
}

.section-title svg {
  width: 18px;
  height: 18px;
  color: #007AFF;
}

.record-count {
  font-size: 0.8125rem;
  color: #64748B;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.history-content {
  padding: 20px;
}

.timeline-list {
  position: relative;
}

.timeline-item {
  position: relative;
  padding-left: 32px;
  padding-bottom: 20px;
}

.timeline-item:last-child {
  padding-bottom: 0;
}

.timeline-dot {
  position: absolute;
  left: 0;
  top: 8px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #475569;
  border: 2px solid #1E293B;
  z-index: 1;
}

.timeline-dot.success { background: #10B981; }
.timeline-dot.info { background: #3B82F6; }
.timeline-dot.error { background: #EF4444; }
.timeline-dot.warning { background: #F59E0B; }

.timeline-connector {
  position: absolute;
  left: 5px;
  top: 24px;
  width: 2px;
  height: calc(100% - 16px);
  background: #334155;
}

.timeline-card {
  background: #0F172A80;
  border: 1px solid #33415560;
  border-radius: 10px;
  padding: 14px 16px;
}

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.status-change {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-change .arrow {
  width: 16px;
  height: 16px;
  color: #64748B;
}

.timeline-time {
  font-size: 0.75rem;
  color: #64748B;
}

.timeline-reason {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 0.8125rem;
  color: #94A3B8;
  padding-top: 8px;
  border-top: 1px solid #33415540;
}

.timeline-reason svg {
  width: 14px;
  height: 14px;
  flex-shrink: 0;
  color: #64748B;
}

.timeline-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.timeline-operator {
  font-size: 0.8125rem;
  color: #60A5FA;
}

.empty-history {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48px;
  color: #64748B;
  gap: 16px;
}

.empty-history svg {
  width: 48px;
  height: 48px;
  opacity: 0.5;
}

/* 错误状态 */
.error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px;
  color: #64748B;
  gap: 20px;
}

.error-state svg {
  width: 64px;
  height: 64px;
  opacity: 0.5;
}

/* 响应式 */
@media (max-width: 1024px) {
  .metrics-row {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
  }

  .header-actions {
    justify-content: flex-end;
  }

  .metrics-row {
    grid-template-columns: 1fr;
  }

  .section-grid {
    grid-template-columns: 1fr;
  }
}
</style>
