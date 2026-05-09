<template>
  <div class="chart-container glass-card" :style="containerStyle">
    <!-- 头部 -->
    <div v-if="title || $slots.actions" class="chart-header">
      <h3 v-if="title" class="chart-title">{{ title }}</h3>
      <div v-if="$slots.actions" class="chart-actions">
        <slot name="actions" />
      </div>
    </div>

    <!-- 图表内容 -->
    <div class="chart-body" :style="bodyStyle">
      <!-- 加载状态 -->
      <div v-if="loading" class="chart-loading">
        <div class="chart-spinner"></div>
        <span>加载中...</span>
      </div>

      <!-- 错误状态 -->
      <div v-else-if="error" class="chart-error">
        <svg class="chart-error-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="12" cy="12" r="10"/>
          <line x1="12" y1="8" x2="12" y2="12"/>
          <line x1="12" y1="16" x2="12.01" y2="16"/>
        </svg>
        <span>数据加载失败</span>
        <button class="chart-retry-btn" @click="$emit('retry')">重试</button>
      </div>

      <!-- 空状态 -->
      <div v-else-if="isEmpty" class="chart-empty">
        <svg class="chart-empty-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
          <path d="M3 3v18h18"/>
          <path d="M18 17V9"/>
          <path d="M13 17V5"/>
          <path d="M8 17v-3"/>
        </svg>
        <span>暂无数据</span>
      </div>

      <!-- 图表插槽 -->
      <slot v-else />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  title?: string
  loading?: boolean
  error?: boolean
  isEmpty?: boolean
  height?: string | number
}

const props = withDefaults(defineProps<Props>(), {
  height: 280
})

defineEmits<{ retry: [] }>()

const containerStyle = computed(() => ({}))

const bodyStyle = computed(() => ({
  height: typeof props.height === 'number' ? `${props.height}px` : props.height
}))
</script>

<style scoped>
.chart-container {
  display: flex;
  flex-direction: column;
  padding: var(--space-5);
  background: #1E293BF2;
  border: 1px solid #47556566;
}

/* 头部 */
.chart-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-4);
}

.chart-title {
  font-size: 1rem;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.chart-actions {
  display: flex;
  align-items: center;
  gap: var(--space-2);
}

/* 图表主体 */
.chart-body {
  flex: 1;
  position: relative;
  min-height: 200px;
}

/* 加载状态 */
.chart-loading {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: var(--space-3);
  color: var(--text-muted);
  font-size: 0.875rem;
}

.chart-spinner {
  width: 32px;
  height: 32px;
  border: 3px solid var(--border);
  border-top-color: var(--primary);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

/* 错误状态 */
.chart-error {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: var(--space-3);
  color: var(--error);
}

.chart-error-icon {
  width: 40px;
  height: 40px;
  opacity: 0.8;
}

.chart-retry-btn {
  margin-top: var(--space-2);
  padding: var(--space-2) var(--space-4);
  background: var(--error);
  color: white;
  border-radius: var(--radius-md);
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.chart-retry-btn:hover {
  background: var(--error-light);
}

/* 空状态 */
.chart-empty {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: var(--space-3);
  color: var(--text-muted);
  font-size: 0.875rem;
}

.chart-empty-icon {
  width: 48px;
  height: 48px;
  opacity: 0.5;
}

/* 响应式 */
@media (max-width: 640px) {
  .chart-container {
    padding: var(--space-4);
  }
  
  .chart-title {
    font-size: 0.9375rem;
  }
}
</style>
