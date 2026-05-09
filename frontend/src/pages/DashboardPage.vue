<template>
  <div class="dashboard">
    <!-- 页面头部 -->
    <header class="dashboard__header fade-in">
      <div class="dashboard__header-content">
        <h1 class="dashboard__title">智能车间监控平台</h1>
        <p class="dashboard__subtitle">实时监控车间运行状态，数据驱动生产决策</p>
      </div>
      <div class="dashboard__actions">
        <button class="btn btn--secondary" @click="loadData" :disabled="loading">
          <RefreshOutline :class="{ rotating: loading }" />
          <span>刷新数据</span>
        </button>
        <button class="btn btn--primary" @click="$router.push('/dashboard-screen')">
          <TvOutline />
          <span>进入大屏</span>
        </button>
      </div>
    </header>

    <!-- 错误提示 -->
    <div v-if="error" class="dashboard__error slide-up">
      <AlertCircleOutline class="dashboard__error-icon" />
      <div class="dashboard__error-content">
        <strong>数据加载失败</strong>
        <span>{{ error }}</span>
      </div>
      <button class="btn btn--error" @click="loadData">重试</button>
    </div>

    <!-- 主内容 -->
    <div v-else class="dashboard__content">
      <!-- KPI 卡片 -->
      <section class="dashboard__stats slide-up">
        <StatCard label="设备总数" :value="stats.totalEquipment" unit="台" :icon="HardwareChipOutline" variant="primary" :change="stats.equipmentChange" :loading="loading" status="running" />
        <StatCard label="运行设备" :value="stats.runningEquipment" unit="台" :icon="PlayCircleOutline" variant="success" :change="stats.runningChange" :loading="loading" status="running" />
        <StatCard label="今日产量" :value="stats.todayOutput" unit="件" :icon="TrendingUpOutline" variant="info" :change="stats.outputChange" :loading="loading" />
        <StatCard label="完成工单" :value="stats.completedOrders" unit="个" :icon="CheckmarkCircleOutline" variant="warning" :change="stats.orderChange" :loading="loading" />
      </section>

      <!-- 图表区域 -->
      <section class="dashboard__charts">
        <div class="dashboard__charts-row slide-up delay-1">
          <ChartContainer title="设备状态分布">
            <div ref="equipmentStatusChart" class="chart"></div>
          </ChartContainer>
          <ChartContainer title="生产效率趋势">
            <div ref="productionTrendChart" class="chart"></div>
          </ChartContainer>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { RefreshOutline, TvOutline, AlertCircleOutline, HardwareChipOutline, PlayCircleOutline, TrendingUpOutline, CheckmarkCircleOutline } from '@vicons/ionicons5'
import { dashboardApi } from '@/api/dashboard'
import StatCard from '@/components/ui/StatCard.vue'
import ChartContainer from '@/components/charts/ChartContainer.vue'
import { createPieChartConfig, createLineChartConfig, CHART_THEME } from '@/utils/charts'

const loading = ref(true)
const error = ref('')

const stats = ref({
  totalEquipment: 0, runningEquipment: 0, todayOutput: 0, completedOrders: 0,
  equipmentChange: 0, runningChange: 0, outputChange: 0, orderChange: 0
})

const chartData = ref({
  equipmentStatus: [] as Array<{ name: string; value: number }>,
  productionTrend: [] as Array<{ time: string; efficiency: number }>
})

const equipmentStatusChart = ref<HTMLElement>()
const productionTrendChart = ref<HTMLElement>()
let charts: Record<string, echarts.ECharts> = {}

const loadData = async () => {
  try {
    loading.value = true
    error.value = ''
    
    const [equipmentStats, productionStats, orderStats] = await Promise.all([
      dashboardApi.getEquipmentStats(),
      dashboardApi.getProductionStats(),
      dashboardApi.getWorkOrderStats()
    ])
    
    stats.value = {
      totalEquipment: equipmentStats.total,
      runningEquipment: equipmentStats.running,
      todayOutput: productionStats.totalOutput,
      completedOrders: orderStats.todayCompleted,
      // 使用后端计算的变化率（较昨日）
      equipmentChange: 0,  // 设备总数一般不变
      runningChange: 0,    // 运行设备数实时变化，不计算较昨日
      outputChange: equipmentStats.outputChange || 0,
      orderChange: equipmentStats.orderChange || 0
    }
    
    chartData.value = {
      equipmentStatus: [
        { name: '运行中', value: equipmentStats.running },
        { name: '空闲', value: equipmentStats.idle },
        { name: '故障', value: equipmentStats.fault },
        { name: '维护中', value: equipmentStats.maintenance }
      ],
      productionTrend: productionStats.efficiencyTrend || []
    }
    
    await nextTick()
    renderCharts()
  } catch (err) {
    console.error('加载数据失败:', err)
    error.value = '数据加载失败，请检查网络连接后重试'
  } finally {
    loading.value = false
  }
}

const getStatusColor = (status: string) => {
  const colors: Record<string, string> = {
    '运行中': '#007AFF', '空闲': '#06B6D4', '故障': '#EF4444', '维护中': '#F59E0B'
  }
  return colors[status] || '#3B82F6'
}

const renderCharts = () => {
  if (equipmentStatusChart.value && chartData.value.equipmentStatus.length) {
    charts.equipmentStatus?.dispose()
    charts.equipmentStatus = echarts.init(equipmentStatusChart.value, CHART_THEME)
    charts.equipmentStatus.setOption(createPieChartConfig({
      data: chartData.value.equipmentStatus.map(item => ({
        name: item.name, value: item.value, color: getStatusColor(item.name)
      })),
      donut: true
    }))
  }

  if (productionTrendChart.value && chartData.value.productionTrend.length) {
    charts.productionTrend?.dispose()
    charts.productionTrend = echarts.init(productionTrendChart.value, CHART_THEME)
    charts.productionTrend.setOption(createLineChartConfig({
      xAxisData: chartData.value.productionTrend.map(item => item.time),
      series: [{ name: '生产效率', data: chartData.value.productionTrend.map(item => item.efficiency), smooth: true, area: true }]
    }))
  }
}

let refreshInterval: NodeJS.Timeout

onMounted(async () => {
  await loadData()
  refreshInterval = setInterval(loadData, 30000)
  window.addEventListener('resize', () => Object.values(charts).forEach(c => c.resize()))
})

onUnmounted(() => {
  clearInterval(refreshInterval)
  Object.values(charts).forEach(c => c.dispose())
})
</script>

<style scoped>
.dashboard {
  min-height: 100%;
}

/* 头部 */
.dashboard__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 32px;
  flex-wrap: wrap;
  gap: 16px;
}

.dashboard__title {
  font-size: 1.75rem;
  font-weight: 700;
  margin: 0 0 4px 0;
  background: linear-gradient(135deg, #60A5FA, #22D3EE);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.dashboard__subtitle {
  font-size: 0.9375rem;
  color: #94A3B8;
  margin: 0;
}

.dashboard__actions {
  display: flex;
  gap: 12px;
}

/* 按钮 */
.btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: 10px;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;
}

.btn svg {
  width: 18px;
  height: 18px;
  flex-shrink: 0;
}

.btn--secondary {
  background: #1E293BF2;
  color: #F8FAFC;
  border: 1px solid #47556980;
}

.btn--secondary:hover {
  background: #334155F2;
  border-color: #3B82F6;
}

.btn--primary {
  background: linear-gradient(135deg, #3B82F6, #60A5FA);
  color: white;
  border: none;
}

.btn--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px #3B82F666;
}

.btn--error {
  background: #EF4444;
  color: white;
  border: none;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 错误提示 */
.dashboard__error {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  background: #EF44441A;
  border: 1px solid #EF44444D;
  border-radius: 12px;
  margin-bottom: 24px;
}

.dashboard__error-icon {
  width: 24px;
  height: 24px;
  color: #EF4444;
  flex-shrink: 0;
}

.dashboard__error-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.dashboard__error-content strong {
  color: #EF4444;
}

.dashboard__error-content span {
  font-size: 0.875rem;
  color: #CBD5E1;
}

/* 统计卡片 */
.dashboard__stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

/* 图表 */
.dashboard__charts-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
}

.chart {
  width: 100%;
  height: 280px;
}

/* 响应式 */
@media (max-width: 768px) {
  .dashboard__header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .dashboard__actions {
    width: 100%;
  }
  
  .dashboard__actions .btn {
    flex: 1;
    justify-content: center;
  }
  
  .dashboard__stats {
    grid-template-columns: 1fr;
  }
  
  .dashboard__charts-row {
    grid-template-columns: 1fr;
  }
}
</style>
