<!-- 数据大屏页面 -->
<script setup lang="ts">
import { onMounted, onUnmounted, computed, ref } from 'vue'
import { NIcon, NButton } from 'naive-ui'
import { useDashboardStore } from '@/stores/dashboard'
import ChartPanel from '@/components/ChartPanel.vue'
import { ExitOutline } from '@vicons/ionicons5'
import { useRouter } from 'vue-router'

const router = useRouter()
const dashboardStore = useDashboardStore()
let refreshTimer: number | null = null
const currentTime = ref(new Date().toLocaleString('zh-CN'))

// 更新时间
setInterval(() => {
  currentTime.value = new Date().toLocaleString('zh-CN')
}, 1000)

// 退出全屏
const exitFullscreen = () => {
  if (document.fullscreenElement) {
    document.exitFullscreen()
  }
  router.push('/dashboard')
}

// 设备运行率
const equipmentRunRate = computed(() => {
  const stats = dashboardStore.data?.equipmentStats
  if (!stats || stats.total === 0) return 0
  return Math.round((stats.running / stats.total) * 100)
})

// 今日效率（从API获取的平均生产效率）
const todayEfficiency = computed(() => {
  return dashboardStore.data?.productionStats.avgEfficiency || 0
})

// 设备状态饼图配置（使用主题蓝色）
const equipmentChartOption = computed(() => ({
  backgroundColor: 'transparent',
  tooltip: { 
    trigger: 'item' as const, 
    formatter: '{b}: {c}台 ({d}%)',
    backgroundColor: '#001428E6',
    borderColor: '#007AFF',
    borderWidth: 1,
    textStyle: { color: '#fff', fontSize: 14 }
  },
  legend: { 
    bottom: 20, 
    itemGap: 20,
    textStyle: { fontSize: 14, color: '#007AFF' },
    itemWidth: 14,
    itemHeight: 14
  },
  series: [{
    type: 'pie' as const,
    radius: ['45%', '75%'],
    center: ['50%', '45%'],
    avoidLabelOverlap: false,
    itemStyle: { 
      borderRadius: 8,
      borderColor: '#001428', 
      borderWidth: 2,
      shadowBlur: 10,
      shadowColor: '#007AFF4D'
    },
    label: { show: false },
    emphasis: { 
      itemStyle: {
        shadowBlur: 20,
        shadowColor: '#007AFF80'
      }
    },
    data: [
      { value: dashboardStore.data?.equipmentStats.running || 0, name: '运行中', itemStyle: { color: '#007AFF' } },
      { value: dashboardStore.data?.equipmentStats.idle || 0, name: '空闲', itemStyle: { color: '#00d4ff' } },
      { value: dashboardStore.data?.equipmentStats.fault || 0, name: '故障', itemStyle: { color: '#ff4444' } },
      { value: dashboardStore.data?.equipmentStats.maintenance || 0, name: '维护中', itemStyle: { color: '#ffaa00' } }
    ]
  }]
}))

// 工单状态饼图配置
const workOrderChartOption = computed(() => ({
  backgroundColor: 'transparent',
  tooltip: { 
    trigger: 'item' as const, 
    formatter: '{b}: {c}个 ({d}%)',
    backgroundColor: '#001428E6',
    borderColor: '#007AFF',
    borderWidth: 1,
    textStyle: { color: '#fff', fontSize: 14 }
  },
  legend: { 
    bottom: 20, 
    itemGap: 15,
    textStyle: { fontSize: 14, color: '#007AFF' },
    itemWidth: 14,
    itemHeight: 14
  },
  series: [{
    type: 'pie' as const,
    radius: ['45%', '75%'],
    center: ['50%', '45%'],
    avoidLabelOverlap: false,
    itemStyle: { 
      borderRadius: 8,
      borderColor: '#001428', 
      borderWidth: 2,
      shadowBlur: 10,
      shadowColor: '#007AFF4D'
    },
    label: { show: false },
    emphasis: { 
      itemStyle: {
        shadowBlur: 20,
        shadowColor: '#007AFF80'
      }
    },
    data: [
      { value: dashboardStore.data?.workOrderStats.pending || 0, name: '待派工', itemStyle: { color: '#666999' } },
      { value: dashboardStore.data?.workOrderStats.dispatched || 0, name: '已派工', itemStyle: { color: '#00d4ff' } },
      { value: dashboardStore.data?.workOrderStats.inProgress || 0, name: '进行中', itemStyle: { color: '#ffaa00' } },
      { value: dashboardStore.data?.workOrderStats.completed || 0, name: '已完成', itemStyle: { color: '#007AFF' } },
      { value: dashboardStore.data?.workOrderStats.cancelled || 0, name: '已取消', itemStyle: { color: '#ff4444' } }
    ]
  }]
}))

// 生产趋势图配置
const trendChartOption = computed(() => ({
  backgroundColor: 'transparent',
  tooltip: { 
    trigger: 'axis' as const, 
    axisPointer: { type: 'cross' as const, crossStyle: { color: '#007AFF' } },
    backgroundColor: '#001428E6',
    borderColor: '#007AFF',
    borderWidth: 1,
    textStyle: { color: '#fff', fontSize: 14 }
  },
  legend: { 
    data: ['产量', '完成工单'], 
    top: 20,
    textStyle: { fontSize: 16, color: '#007AFF' },
    itemWidth: 20,
    itemHeight: 14
  },
  grid: { left: 60, right: 60, bottom: 50, top: 70 },
  xAxis: { 
    type: 'category' as const, 
    data: dashboardStore.data?.productionTrend.map(t => t.date) || [],
    axisLine: { lineStyle: { color: '#007AFF' } },
    axisLabel: { color: '#007AFF', fontSize: 12 },
    splitLine: { show: false },
    axisTick: { lineStyle: { color: '#007AFF' } }
  },
  yAxis: [
    { 
      type: 'value' as const, 
      name: '产量', 
      nameTextStyle: { color: '#007AFF', fontSize: 12 },
      axisLine: { show: true, lineStyle: { color: '#007AFF' } }, 
      axisLabel: { color: '#007AFF', fontSize: 12 },
      splitLine: { lineStyle: { type: 'dashed' as const, color: '#003366' } },
      axisTick: { lineStyle: { color: '#007AFF' } }
    },
    { 
      type: 'value' as const, 
      name: '工单数', 
      nameTextStyle: { color: '#3B9FFF', fontSize: 12 },
      axisLine: { show: true, lineStyle: { color: '#3B9FFF' } }, 
      axisLabel: { color: '#3B9FFF', fontSize: 12 },
      splitLine: { show: false },
      axisTick: { lineStyle: { color: '#3B9FFF' } }
    }
  ],
  series: [
    { 
      name: '产量', 
      type: 'bar' as const, 
      barWidth: '40%',
      data: dashboardStore.data?.productionTrend.map(t => t.output) || [], 
      itemStyle: { 
        color: new (window as any).echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#007AFF' },
          { offset: 1, color: '#0055CC' }
        ]),
        borderRadius: [4, 4, 0, 0],
        shadowBlur: 5,
        shadowColor: '#007AFF4D'
      }
    },
    { 
      name: '完成工单', 
      type: 'line' as const, 
      yAxisIndex: 1, 
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      data: dashboardStore.data?.productionTrend.map(t => t.orders) || [], 
      itemStyle: { color: '#3B9FFF' },
      lineStyle: { width: 3, shadowBlur: 5, shadowColor: '#007AFF4D' }
    }
  ]
}))

// 设备效率仪表盘配置
const efficiencyGaugeOption = computed(() => ({
  backgroundColor: 'transparent',
  series: [{
    type: 'gauge' as const,
    center: ['50%', '55%'],
    radius: '80%',
    min: 0,
    max: 100,
    splitNumber: 10,
    axisLine: {
      lineStyle: {
        width: 10,
        color: [
          [0.3, '#ff4444'],
          [0.7, '#ffaa00'],
          [1, '#007AFF']
        ] as [number, string][]
      }
    },
    pointer: {
      itemStyle: {
        color: '#007AFF',
        shadowBlur: 5,
        shadowColor: '#007AFF80'
      }
    },
    axisTick: {
      distance: -20,
      length: 8,
      lineStyle: {
        color: '#007AFF',
        width: 2
      }
    },
    splitLine: {
      distance: -25,
      length: 15,
      lineStyle: {
        color: '#007AFF',
        width: 3
      }
    },
    axisLabel: {
      color: '#007AFF',
      fontSize: 14,
      distance: -40
    },
    detail: {
      valueAnimation: true,
      formatter: '{value}%',
      color: '#007AFF',
      fontSize: 24,
      offsetCenter: [0, '70%']
    },
    data: [{
      value: todayEfficiency.value,
      name: '今日效率',
      title: {
        color: '#007AFF',
        fontSize: 16,
        offsetCenter: [0, '90%']
      }
    }]
  }]
}))

onMounted(() => {
  dashboardStore.fetchData()
  refreshTimer = window.setInterval(() => {
    dashboardStore.fetchData()
  }, 30000)
})

onUnmounted(() => {
  if (refreshTimer) clearInterval(refreshTimer)
})
</script>

<template>
  <div class="big-screen">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="grid-lines"></div>
      <div class="corner-decoration top-left"></div>
      <div class="corner-decoration top-right"></div>
      <div class="corner-decoration bottom-left"></div>
      <div class="corner-decoration bottom-right"></div>
    </div>

    <!-- 顶部标题栏 -->
    <div class="screen-header">
      <div class="header-left">
        <div class="title-decoration"></div>
        <h1 class="screen-title">智能车间监控平台</h1>
        <div class="screen-subtitle">INTELLIGENT WORKSHOP MONITORING SYSTEM</div>
      </div>
      <div class="header-right">
        <div class="time-panel">
          <div class="current-time">{{ currentTime }}</div>
          <div class="time-label">CURRENT TIME</div>
        </div>
        <NButton quaternary circle size="large" @click="exitFullscreen" class="exit-btn">
          <template #icon>
            <NIcon :component="ExitOutline" size="20" />
          </template>
        </NButton>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 顶部核心指标 -->
      <div class="top-metrics">
        <div class="metric-panel">
          <div class="panel-border"></div>
          <div class="panel-content">
            <div class="panel-header">设备总数</div>
            <div class="panel-value">
              <span class="number">{{ dashboardStore.data?.equipmentStats.total || 0 }}</span>
              <span class="unit">台</span>
            </div>
            <div class="panel-trend">运行率 {{ equipmentRunRate }}%</div>
          </div>
        </div>

        <div class="metric-panel">
          <div class="panel-border"></div>
          <div class="panel-content">
            <div class="panel-header">今日产量</div>
            <div class="panel-value">
              <span class="number">{{ dashboardStore.data?.productionStats.todayOutput || 0 }}</span>
              <span class="unit">件</span>
            </div>
            <div class="panel-trend">本周 {{ dashboardStore.data?.productionStats.weekOutput || 0 }}</div>
          </div>
        </div>

        <div class="metric-panel">
          <div class="panel-border"></div>
          <div class="panel-content">
            <div class="panel-header">工单总数</div>
            <div class="panel-value">
              <span class="number">{{ dashboardStore.data?.workOrderStats.total || 0 }}</span>
              <span class="unit">个</span>
            </div>
            <div class="panel-trend">进行中 {{ dashboardStore.data?.workOrderStats.inProgress || 0 }}</div>
          </div>
        </div>

        <div class="metric-panel">
          <div class="panel-border"></div>
          <div class="panel-content">
            <div class="panel-header">异常设备</div>
            <div class="panel-value">
              <span class="number">{{ (dashboardStore.data?.equipmentStats.fault || 0) + (dashboardStore.data?.equipmentStats.maintenance || 0) }}</span>
              <span class="unit">台</span>
            </div>
            <div class="panel-trend">故障 {{ dashboardStore.data?.equipmentStats.fault || 0 }}</div>
          </div>
        </div>
      </div>

      <!-- 中间图表区域 -->
      <div class="middle-section">
        <div class="chart-panel">
          <div class="panel-border"></div>
          <div class="panel-header">
            <div class="header-decoration"></div>
            <span class="panel-title">设备状态分布</span>
            <div class="header-line"></div>
          </div>
          <div class="chart-content">
            <ChartPanel title="" :option="equipmentChartOption" height="300px" class="transparent-chart" />
          </div>
        </div>

        <div class="chart-panel">
          <div class="panel-border"></div>
          <div class="panel-header">
            <div class="header-decoration"></div>
            <span class="panel-title">设备效率</span>
            <div class="header-line"></div>
          </div>
          <div class="chart-content">
            <ChartPanel title="" :option="efficiencyGaugeOption" height="300px" class="transparent-chart" />
          </div>
        </div>

        <div class="chart-panel">
          <div class="panel-border"></div>
          <div class="panel-header">
            <div class="header-decoration"></div>
            <span class="panel-title">工单状态分布</span>
            <div class="header-line"></div>
          </div>
          <div class="chart-content">
            <ChartPanel title="" :option="workOrderChartOption" height="300px" class="transparent-chart" />
          </div>
        </div>
      </div>

      <!-- 底部趋势图 -->
      <div class="bottom-section">
        <div class="chart-panel full-panel">
          <div class="panel-border"></div>
          <div class="panel-header">
            <div class="header-decoration"></div>
            <span class="panel-title">近7天生产趋势</span>
            <div class="header-line"></div>
          </div>
          <div class="chart-content">
            <ChartPanel title="" :option="trendChartOption" height="350px" class="transparent-chart" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>


<style scoped>
.big-screen {
  min-height: 100vh;
  background: 
    radial-gradient(circle at 20% 20%, #007AFF1A 0%, transparent 50%),
    radial-gradient(circle at 80% 80%, #007AFF14 0%, transparent 50%),
    linear-gradient(135deg, #001428 0%, #002244 50%, #001428 100%);
  color: #007AFF;
  padding: 20px;
  overflow: hidden;
  position: relative;
}

/* 背景装饰 */
.bg-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  z-index: 0;
}

.grid-lines {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: 
    linear-gradient(#007AFF1A 1px, transparent 1px),
    linear-gradient(90deg, #007AFF1A 1px, transparent 1px);
  background-size: 50px 50px;
  animation: gridMove 20s linear infinite;
}

@keyframes gridMove {
  0% { transform: translate(0, 0); }
  100% { transform: translate(50px, 50px); }
}

.corner-decoration {
  position: absolute;
  width: 100px;
  height: 100px;
  border: 2px solid #007AFF;
  box-shadow: 0 0 20px #007AFF80;
}

.corner-decoration.top-left { top: 20px; left: 20px; border-right: none; border-bottom: none; }
.corner-decoration.top-right { top: 20px; right: 20px; border-left: none; border-bottom: none; }
.corner-decoration.bottom-left { bottom: 20px; left: 20px; border-right: none; border-top: none; }
.corner-decoration.bottom-right { bottom: 20px; right: 20px; border-left: none; border-top: none; }

/* 顶部标题栏 */
.screen-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding: 0 20px;
  position: relative;
  z-index: 1;
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 8px;
  position: relative;
}

.title-decoration {
  position: absolute;
  left: -20px;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 60px;
  background: linear-gradient(to bottom, #007AFF, #3B9FFF);
  box-shadow: 0 0 10px #007AFFCC;
}

.screen-title {
  font-size: 42px;
  font-weight: 700;
  margin: 0;
  background: linear-gradient(135deg, #007AFF, #3B9FFF);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  text-shadow: 0 0 30px #007AFF80;
  letter-spacing: 2px;
}

.screen-subtitle {
  font-size: 16px;
  color: #66aaff;
  font-weight: 300;
  letter-spacing: 4px;
  text-transform: uppercase;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 30px;
}

.time-panel {
  text-align: right;
  border: 1px solid #007AFF;
  padding: 15px 20px;
  background: #001428CC;
  box-shadow: 0 0 20px #007AFF4D;
}

.current-time {
  font-size: 24px;
  font-weight: 600;
  color: #007AFF;
  text-shadow: 0 0 10px #007AFFCC;
}

.time-label {
  font-size: 12px;
  color: #66aaff;
  margin-top: 5px;
  letter-spacing: 1px;
}

.exit-btn {
  color: #007AFF !important;
  border: 1px solid #007AFF !important;
  background: #001428CC !important;
  box-shadow: 0 0 15px #007AFF4D !important;
}

.exit-btn:hover {
  background: #007AFF33 !important;
  box-shadow: 0 0 25px #007AFF99 !important;
}

/* 主要内容区域 */
.main-content { position: relative; z-index: 1; }

/* 顶部指标面板 */
.top-metrics {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 30px;
}

.metric-panel {
  position: relative;
  background: #001428CC;
  padding: 25px;
  text-align: center;
  overflow: hidden;
}

.panel-border {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  border: 1px solid #007AFF;
  box-shadow: 0 0 20px #007AFF4D, inset 0 0 20px #007AFF1A;
  pointer-events: none;
}

.panel-border::before {
  content: '';
  position: absolute;
  top: -1px; left: -1px; right: -1px; bottom: -1px;
  background: linear-gradient(45deg, #007AFF, #3B9FFF, #007AFF);
  z-index: -1;
  opacity: 0.3;
}

.panel-content { position: relative; z-index: 1; }

.panel-header {
  font-size: 16px;
  color: #66aaff;
  margin-bottom: 15px;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.panel-value { margin-bottom: 10px; }

.number {
  font-size: 48px;
  font-weight: 700;
  color: #007AFF;
  text-shadow: 0 0 20px #007AFFCC;
}

.unit {
  font-size: 18px;
  color: #007AFF;
  margin-left: 8px;
}

.panel-trend {
  font-size: 14px;
  color: #66aaff;
}

/* 中间图表区域 */
.middle-section {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 20px;
  margin-bottom: 30px;
}

.bottom-section { margin-bottom: 20px; }

/* 图表面板通用样式 */
.chart-panel {
  position: relative;
  background: #001428CC;
  overflow: hidden;
}

.chart-panel .panel-border {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  border: 1px solid #007AFF;
  box-shadow: 0 0 20px #007AFF4D, inset 0 0 20px #007AFF1A;
  pointer-events: none;
}

.chart-panel .panel-header {
  padding: 15px 20px;
  border-bottom: 1px solid #003366;
  display: flex;
  align-items: center;
  gap: 15px;
  position: relative;
  z-index: 1;
}

.header-decoration {
  width: 4px;
  height: 20px;
  background: linear-gradient(to bottom, #007AFF, #3B9FFF);
  box-shadow: 0 0 5px #007AFFCC;
}

.panel-title {
  font-size: 18px;
  font-weight: 600;
  color: #007AFF;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.header-line {
  flex: 1;
  height: 1px;
  background: linear-gradient(to right, #007AFF, transparent);
}

.chart-content {
  padding: 20px;
  position: relative;
  z-index: 1;
}

/* 透明图表样式 */
:deep(.transparent-chart .n-card) {
  background: transparent !important;
  border: none !important;
  box-shadow: none !important;
}

:deep(.transparent-chart .n-card__header),
:deep(.transparent-chart .n-card-header) {
  display: none !important;
}

/* 响应式设计 */
@media (max-width: 1600px) {
  .screen-title { font-size: 36px; }
  .number { font-size: 40px; }
}

@media (max-width: 1200px) {
  .top-metrics { grid-template-columns: repeat(2, 1fr); }
  .middle-section { grid-template-columns: 1fr; gap: 15px; }
  .screen-title { font-size: 32px; }
}

@media (max-width: 768px) {
  .big-screen { padding: 15px; }
  .top-metrics { grid-template-columns: 1fr; gap: 15px; }
  .screen-title { font-size: 28px; }
  .number { font-size: 36px; }
}
</style>
