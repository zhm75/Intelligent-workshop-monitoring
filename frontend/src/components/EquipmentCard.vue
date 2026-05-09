<template>
  <div class="equipment-card glass-card" :class="`equipment-card--${equipment.status.toLowerCase()}`">
    <!-- 状态条 -->
    <div class="equipment-card__accent"></div>
    
    <!-- 头部 -->
    <div class="equipment-card__header">
      <div class="equipment-card__title">
        <div class="equipment-card__icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
            <rect x="2" y="6" width="20" height="12" rx="2"/>
            <path d="M6 10h.01M10 10h.01"/>
            <path d="M14 10h4"/>
          </svg>
        </div>
        <div class="equipment-card__info">
          <span class="equipment-card__name">{{ equipment.name }}</span>
          <span class="equipment-card__code">{{ equipment.code }}</span>
        </div>
      </div>
      <span class="equipment-card__status" :class="`equipment-card__status--${equipment.status.toLowerCase()}`">
        {{ statusLabel }}
      </span>
    </div>

    <!-- 数据 -->
    <div class="equipment-card__body">
      <div class="equipment-card__stat">
        <span class="equipment-card__stat-label">温度</span>
        <span class="equipment-card__stat-value" :class="tempClass">{{ equipment.temperature }}°C</span>
      </div>
      <div class="equipment-card__stat">
        <span class="equipment-card__stat-label">运行</span>
        <span class="equipment-card__stat-value">{{ equipment.runningHours }}h</span>
      </div>
      <div class="equipment-card__stat">
        <span class="equipment-card__stat-label">今日产量</span>
        <span class="equipment-card__stat-value equipment-card__stat-value--highlight">{{ equipment.todayOutput }}</span>
      </div>
      <div class="equipment-card__stat">
        <span class="equipment-card__stat-label">位置</span>
        <span class="equipment-card__stat-value">{{ equipment.location || '-' }}</span>
      </div>
    </div>

    <!-- 操作 -->
    <div class="equipment-card__footer">
      <button class="equipment-card__btn" @click.stop="goToDetail" title="查看详情">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
          <circle cx="12" cy="12" r="3"/>
        </svg>
        详情
      </button>
      <button v-if="canEdit" class="equipment-card__btn" @click.stop="emit('edit', equipment.id)" title="编辑设备">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M11 4H4a2 2 0 00-2 2v14a2 2 0 002 2h14a2 2 0 002-2v-7"/>
          <path d="M18.5 2.5a2.121 2.121 0 013 3L12 15l-4 1 1-4 9.5-9.5z"/>
        </svg>
        编辑
      </button>
      <button v-if="canChangeStatus" class="equipment-card__btn" @click.stop="emit('changeStatus', equipment.id)" title="更改状态">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="17,1 21,5 17,9"/>
          <path d="M3 11V9a4 4 0 014-4h14"/>
          <polyline points="7,23 3,19 7,15"/>
          <path d="M21 13v2a4 4 0 01-4 4H3"/>
        </svg>
        状态
      </button>
      <button v-if="canDelete" class="equipment-card__btn equipment-card__btn--danger" @click.stop="emit('delete', equipment.id)" title="删除设备">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="3 6 5 6 21 6"/>
          <path d="M19 6v14a2 2 0 01-2 2H7a2 2 0 01-2-2V6m3 0V4a2 2 0 012-2h4a2 2 0 012 2v2"/>
          <line x1="10" y1="11" x2="10" y2="17"/>
          <line x1="14" y1="11" x2="14" y2="17"/>
        </svg>
        删除
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import type { Equipment, EquipmentStatus } from '@/types'
import { usePermission } from '@/composables/usePermission'

const props = defineProps<{ equipment: Equipment }>()
const emit = defineEmits<{
  (e: 'view', id: number): void
  (e: 'edit', id: number): void
  (e: 'changeStatus', id: number): void
  (e: 'delete', id: number): void
}>()

const router = useRouter()
const { hasAnyRole } = usePermission()

// 是否可以编辑设备（ADMIN、MANAGER可编辑）
const canEdit = computed(() => hasAnyRole(['ADMIN', 'MANAGER']))

// 是否可以变更设备状态（ADMIN、MANAGER、OPERATOR都可以变更）
const canChangeStatus = computed(() => hasAnyRole(['ADMIN', 'MANAGER', 'OPERATOR']))

// 是否可以删除设备（仅ADMIN可删除）
const canDelete = computed(() => hasAnyRole(['ADMIN']))

const statusMap: Record<EquipmentStatus, string> = {
  RUNNING: '运行中', IDLE: '空闲', FAULT: '故障', MAINTENANCE: '维护中'
}

const statusLabel = computed(() => statusMap[props.equipment.status])

const tempClass = computed(() => {
  if (props.equipment.temperature > 80) return 'equipment-card__stat-value--danger'
  if (props.equipment.temperature > 60) return 'equipment-card__stat-value--warning'
  return ''
})

// 跳转到设备详情页面
function goToDetail() {
  router.push(`/equipment/${props.equipment.id}`)
}
</script>

<style scoped>
.equipment-card {
  position: relative;
  padding: 16px;
  overflow: hidden;
  background: #1E293BF2;
  border: 1px solid #47556566;
  border-radius: 12px;
  transition: all 0.2s ease;
}

.equipment-card:hover {
  border-color: #64748B99;
  transform: translateY(-2px);
  box-shadow: 0 8px 24px #0000004D;
}

/* 状态条 */
.equipment-card__accent {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
}

.equipment-card--running .equipment-card__accent { background: #007AFF; }
.equipment-card--idle .equipment-card__accent { background: #06B6D4; }
.equipment-card--fault .equipment-card__accent { background: #EF4444; }
.equipment-card--maintenance .equipment-card__accent { background: #F59E0B; }

/* 头部 */
.equipment-card__header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.equipment-card__title {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  min-width: 0;
}

.equipment-card__icon {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #334155CC;
  border-radius: 8px;
  color: #94A3B8;
  flex-shrink: 0;
}

.equipment-card__icon svg {
  width: 18px;
  height: 18px;
}

.equipment-card__info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.equipment-card__name {
  font-size: 0.9rem;
  font-weight: 600;
  color: #F8FAFC;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.equipment-card__code {
  font-size: 0.7rem;
  color: #64748B;
}

/* 状态标签 */
.equipment-card__status {
  display: inline-flex;
  align-items: center;
  padding: 3px 10px;
  border-radius: 20px;
  font-size: 0.7rem;
  font-weight: 500;
  flex-shrink: 0;
}

.equipment-card__status--running { background: #007AFF33; color: #3B9FFF; }
.equipment-card__status--idle { background: #06B6D433; color: #22D3EE; }
.equipment-card__status--fault { background: #EF444433; color: #F87171; }
.equipment-card__status--maintenance { background: #F59E0B33; color: #FBBF24; }

/* 数据区 */
.equipment-card__body {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
  margin-bottom: 12px;
  padding: 10px;
  background: #0F172A80;
  border-radius: 8px;
}

.equipment-card__stat {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.75rem;
}

.equipment-card__stat-label {
  color: #64748B;
}

.equipment-card__stat-value {
  font-weight: 600;
  color: #E2E8F0;
}

.equipment-card__stat-value--highlight { color: #60A5FA; }
.equipment-card__stat-value--warning { color: #FBBF24; }
.equipment-card__stat-value--danger { color: #F87171; }

/* 操作按钮 */
.equipment-card__footer {
  display: flex;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid #4755554D;
}

.equipment-card__btn {
  flex: 1;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  padding: 6px 8px;
  background: #33415580;
  color: #94A3B8;
  border: none;
  border-radius: 6px;
  font-size: 0.7rem;
  cursor: pointer;
  transition: all 0.15s ease;
}

.equipment-card__btn svg {
  width: 12px;
  height: 12px;
}

.equipment-card__btn:hover {
  background: #3B82F64D;
  color: #60A5FA;
}

.equipment-card__btn--danger:hover {
  background: #EF44444D;
  color: #F87171;
}
</style>
