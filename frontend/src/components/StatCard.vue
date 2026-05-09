<!-- 统计卡片组件 -->
<script setup lang="ts">
import { NCard, NIcon } from 'naive-ui'

// 组件属性
defineProps<{
  title: string
  value: number | string
  suffix?: string
  color?: string
  icon?: any
}>()
</script>

<template>
  <NCard class="stat-card" :style="{ '--theme-color': color || '#007aff' }">
    <div class="stat-content">
      <div class="stat-main">
        <span class="stat-title">{{ title }}</span>
        <span class="stat-value">
          {{ value }}
          <span v-if="suffix" class="stat-suffix">{{ suffix }}</span>
        </span>
      </div>
      <div v-if="icon" class="stat-icon">
        <NIcon :component="icon" size="32" />
      </div>
    </div>
  </NCard>
</template>

<style scoped>
.stat-card {
  border-radius: 12px;
  border-left: 4px solid var(--theme-color);
  transition: transform 0.2s, box-shadow 0.2s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px #0000001A;
}

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-main {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stat-title {
  font-size: 14px;
  color: #666;
}

.stat-value {
  font-size: 32px;
  font-weight: 600;
  color: var(--theme-color);
  line-height: 1;
}

.stat-suffix {
  font-size: 14px;
  font-weight: normal;
  color: #999;
  margin-left: 4px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  background: linear-gradient(135deg, var(--theme-color), color-mix(in srgb, var(--theme-color) 80%, black));
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}
</style>
