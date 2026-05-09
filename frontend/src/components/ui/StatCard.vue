<template>
  <div 
    class="stat-card glass-card glass-card--clickable"
    :class="[`stat-card--${variant}`, { 'stat-card--loading': loading }]"
  >
    <!-- 顶部装饰线 -->
    <div class="stat-card__accent" :class="`stat-card__accent--${variant}`"></div>
    
    <!-- 图标 -->
    <div class="stat-card__icon" :class="`stat-card__icon--${variant}`">
      <component :is="icon" />
    </div>

    <!-- 内容 -->
    <div class="stat-card__body">
      <span class="stat-card__label">{{ label }}</span>
      <div class="stat-card__value">
        <AnimatedNumber :value="value" :duration="animationDuration" :decimals="decimals" />
        <span v-if="unit" class="stat-card__unit">{{ unit }}</span>
      </div>
      
      <!-- 变化趋势 -->
      <div v-if="change !== undefined" class="stat-card__trend" :class="trendClass">
        <svg v-if="change > 0" class="stat-card__trend-icon" viewBox="0 0 20 20" fill="currentColor">
          <path fill-rule="evenodd" d="M12 7a1 1 0 110-2h5a1 1 0 011 1v5a1 1 0 11-2 0V8.414l-4.293 4.293a1 1 0 01-1.414 0L8 10.414l-4.293 4.293a1 1 0 01-1.414-1.414l5-5a1 1 0 011.414 0L11 10.586 14.586 7H12z" clip-rule="evenodd"/>
        </svg>
        <svg v-else-if="change < 0" class="stat-card__trend-icon" viewBox="0 0 20 20" fill="currentColor">
          <path fill-rule="evenodd" d="M12 13a1 1 0 100 2h5a1 1 0 001-1V9a1 1 0 10-2 0v2.586l-4.293-4.293a1 1 0 00-1.414 0L8 9.586 3.707 5.293a1 1 0 00-1.414 1.414l5 5a1 1 0 001.414 0L11 9.414 14.586 13H12z" clip-rule="evenodd"/>
        </svg>
        <span>{{ Math.abs(change) }}{{ changeUnit }}</span>
        <span class="stat-card__trend-label">{{ changeLabel }}</span>
      </div>
    </div>

    <!-- 状态点 -->
    <div v-if="status" class="stat-card__status">
      <span class="status-dot" :class="`status-dot--${status}`"></span>
    </div>

    <!-- 加载遮罩 -->
    <div v-if="loading" class="stat-card__loader">
      <div class="stat-card__spinner"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import AnimatedNumber from '@/components/AnimatedNumber.vue'

interface Props {
  label: string
  value: number
  unit?: string
  icon: any
  variant?: 'primary' | 'success' | 'warning' | 'error' | 'info'
  change?: number
  changeUnit?: string
  changeLabel?: string
  status?: 'running' | 'idle' | 'warning' | 'error'
  loading?: boolean
  decimals?: number
  animationDuration?: number
}

const props = withDefaults(defineProps<Props>(), {
  variant: 'primary',
  changeUnit: '%',
  changeLabel: '较昨日',
  decimals: 0,
  animationDuration: 800
})

const trendClass = computed(() => ({
  'stat-card__trend--up': props.change && props.change > 0,
  'stat-card__trend--down': props.change && props.change < 0,
  'stat-card__trend--neutral': props.change === 0
}))
</script>

<style scoped>
.stat-card {
  position: relative;
  display: flex;
  align-items: flex-start;
  gap: var(--space-4);
  padding: var(--space-5);
  min-height: 120px;
  overflow: hidden;
  background: #1E293BF2;
  border: 1px solid #47556566;
}

/* 顶部装饰线 */
.stat-card__accent {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  opacity: 0;
  transition: opacity var(--transition-normal);
}

.stat-card:hover .stat-card__accent { opacity: 1; }

.stat-card__accent--primary { background: linear-gradient(90deg, var(--primary), var(--primary-light)); }
.stat-card__accent--success { background: linear-gradient(90deg, var(--success), var(--success-light)); }
.stat-card__accent--warning { background: linear-gradient(90deg, var(--warning), var(--warning-light)); }
.stat-card__accent--error { background: linear-gradient(90deg, var(--error), var(--error-light)); }
.stat-card__accent--info { background: linear-gradient(90deg, var(--info), var(--info-light)); }

/* 图标 */
.stat-card__icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: all var(--transition-normal);
}

.stat-card__icon :deep(svg) {
  width: 24px;
  height: 24px;
}

.stat-card__icon--primary {
  background: #3B82F626;
  color: var(--primary-light);
  border: 1px solid #3B82F64D;
}

.stat-card__icon--success {
  background: #10B98126;
  color: var(--success-light);
  border: 1px solid #10B9814D;
}

.stat-card__icon--warning {
  background: #F59E0B26;
  color: var(--warning-light);
  border: 1px solid #F59E0B4D;
}

.stat-card__icon--error {
  background: #EF444426;
  color: var(--error-light);
  border: 1px solid #EF44444D;
}

.stat-card__icon--info {
  background: #06B6D426;
  color: var(--info-light);
  border: 1px solid #06B6D44D;
}

.stat-card:hover .stat-card__icon { transform: scale(1.05); }

/* 内容 */
.stat-card__body {
  flex: 1;
  min-width: 0;
}

.stat-card__label {
  display: block;
  font-size: 0.875rem;
  color: var(--text-muted);
  margin-bottom: var(--space-1);
}

.stat-card__value {
  display: flex;
  align-items: baseline;
  gap: var(--space-1);
  margin-bottom: var(--space-2);
}

.stat-card__value :deep(.animated-number) {
  font-size: 1.75rem;
  font-weight: 700;
  color: var(--text-primary);
  font-variant-numeric: tabular-nums;
}

.stat-card__unit {
  font-size: 0.875rem;
  color: var(--text-secondary);
}

/* 趋势 */
.stat-card__trend {
  display: inline-flex;
  align-items: center;
  gap: var(--space-1);
  font-size: 0.75rem;
  padding: var(--space-1) var(--space-2);
  border-radius: var(--radius-sm);
}

.stat-card__trend-icon {
  width: 14px;
  height: 14px;
}

.stat-card__trend--up {
  background: #10B98126;
  color: var(--success);
}

.stat-card__trend--down {
  background: #EF444426;
  color: var(--error);
}

.stat-card__trend--neutral {
  background: #94A3B826;
  color: var(--text-muted);
}

.stat-card__trend-label {
  color: var(--text-muted);
  margin-left: var(--space-1);
}

/* 状态点 */
.stat-card__status {
  position: absolute;
  top: var(--space-4);
  right: var(--space-4);
}

/* 加载 */
.stat-card--loading { pointer-events: none; }

.stat-card__loader {
  position: absolute;
  inset: 0;
  background: #0F172ACC;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-lg);
}

.stat-card__spinner {
  width: 24px;
  height: 24px;
  border: 2px solid var(--border);
  border-top-color: var(--primary);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

/* 响应式 */
@media (max-width: 640px) {
  .stat-card {
    padding: var(--space-4);
    min-height: 100px;
  }
  
  .stat-card__icon {
    width: 40px;
    height: 40px;
  }
  
  .stat-card__icon :deep(svg) {
    width: 20px;
    height: 20px;
  }
  
  .stat-card__value :deep(.animated-number) {
    font-size: 1.5rem;
  }
}
</style>
