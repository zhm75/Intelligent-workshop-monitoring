<!-- ECharts图表面板组件 -->
<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { NCard, NSpin } from 'naive-ui'
import * as echarts from 'echarts'

const props = defineProps<{
  title: string
  option: echarts.EChartsOption
  height?: string
  loading?: boolean
}>()

const chartRef = ref<HTMLDivElement>()
let chart: echarts.ECharts | null = null

// 初始化图表
function initChart() {
  if (chartRef.value) {
    chart = echarts.init(chartRef.value)
    chart.setOption(props.option)
  }
}

// 窗口大小变化时重绘
function handleResize() {
  chart?.resize()
}

// 监听配置变化，更新图表
watch(() => props.option, (newOption) => {
  chart?.setOption(newOption, true)
}, { deep: true })

onMounted(() => {
  initChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chart?.dispose()
})
</script>

<template>
  <NCard class="chart-panel">
    <template #header>
      <div class="panel-header">
        <span class="panel-title">{{ title }}</span>
      </div>
    </template>
    <NSpin :show="loading">
      <div ref="chartRef" class="chart-container" :style="{ height: height || '300px' }" />
    </NSpin>
  </NCard>
</template>

<style scoped>
/* 图表面板容器 */
.chart-panel {
  border-radius: 12px;
  height: 100%;
  background: #1E293BF2;
  border: 1px solid #47556566;
}

/* 面板头部 */
.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

/* 面板标题 - 使用亮色确保在深色背景下清晰可见 */
.panel-title {
  font-size: 16px;
  font-weight: 600;
  color: #F1F5F9;
  text-shadow: 0 1px 2px #0000004D;
}

/* 图表容器 */
.chart-container {
  width: 100%;
}
</style>
