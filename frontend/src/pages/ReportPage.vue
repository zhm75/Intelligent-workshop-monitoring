<template>
  <div class="report-page">
    <!-- 工具栏 -->
    <div class="page-toolbar fade-in">
      <NDatePicker v-model:value="dateRange" type="daterange" clearable class="date-picker" />
      <div class="toolbar-actions">
        <button class="btn btn--primary" @click="fetchReport">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="11" cy="11" r="8"/>
            <line x1="21" y1="21" x2="16.65" y2="16.65"/>
          </svg>
          查询
        </button>
        <button class="btn btn--secondary" @click="handleExport">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 15v4a2 2 0 01-2 2H5a2 2 0 01-2-2v-4"/>
            <polyline points="7,10 12,15 17,10"/>
            <line x1="12" y1="15" x2="12" y2="3"/>
          </svg>
          导出
        </button>
      </div>
    </div>

    <!-- 报表内容 -->
    <NSpin :show="loading">
      <NTabs v-model:value="activeTab" type="line" class="report-tabs slide-up">
        <NTabPane name="production" tab="生产报表">
          <div class="report-content">
            <ChartPanel v-if="productionData.length" title="生产趋势" :option="productionChartOption" class="chart-panel" />
            <div class="table-container glass-card">
              <NDataTable :columns="productionColumns" :data="productionData" :bordered="false" />
            </div>
          </div>
        </NTabPane>
        <NTabPane name="efficiency" tab="效率报表">
          <div class="report-content">
            <ChartPanel v-if="efficiencyData.length" title="设备效率" :option="efficiencyChartOption" class="chart-panel" />
            <div class="table-container glass-card">
              <NDataTable :columns="efficiencyColumns" :data="efficiencyData" :bordered="false" />
            </div>
          </div>
        </NTabPane>
      </NTabs>
    </NSpin>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { NTabs, NTabPane, NDatePicker, NDataTable, NSpin, useMessage } from 'naive-ui'
import { reportApi, type ProductionReport, type EfficiencyReport } from '@/api/report'
import ChartPanel from '@/components/ChartPanel.vue'

const message = useMessage()
const activeTab = ref('production')
const loading = ref(false)

// 默认日期范围：最近7天
const getDefaultDateRange = (): [number, number] => {
  const end = new Date()
  const start = new Date()
  start.setDate(start.getDate() - 7)
  return [start.getTime(), end.getTime()]
}

const dateRange = ref<[number, number] | null>(getDefaultDateRange())

const productionData = ref<ProductionReport[]>([])
const efficiencyData = ref<EfficiencyReport[]>([])

// 生产报表表格列定义
// 注意：后端返回的 completionRate 已经是百分比值（如 95.5），无需再乘以 100
const productionColumns = [
  { title: '日期', key: 'date', width: 120 },
  { title: '设备编号', key: 'equipmentCode', width: 120 },
  { title: '设备名称', key: 'equipmentName' },
  { title: '计划产量', key: 'plannedQuantity', width: 100 },
  { title: '实际产量', key: 'actualQuantity', width: 100 },
  { title: '完成工单', key: 'completedOrders', width: 100 },
  { title: '完成率', key: 'completionRate', width: 100, render: (row: ProductionReport) => `${row.completionRate.toFixed(1)}%` }
]

// 效率报表表格列定义
const efficiencyColumns = [
  { title: '设备编号', key: 'equipmentCode', width: 120 },
  { title: '设备名称', key: 'equipmentName' },
  { title: '设备类型', key: 'equipmentType', width: 200 },
  { title: '利用率', key: 'utilizationRate', width: 140, render: (row: EfficiencyReport) => `${(row.utilizationRate * 100).toFixed(1)}%` },
  { title: '故障率', key: 'faultRate', width: 100, render: (row: EfficiencyReport) => `${(row.faultRate * 100).toFixed(1)}%` },
  { title: '运行时长(h)', key: 'totalRunningHours', width: 110 },
  { title: '总产量', key: 'totalOutput', width: 100 },
  { title: '故障次数', key: 'faultCount', width: 100 }
]

// 生产趋势图表配置
const productionChartOption = computed(() => ({
  tooltip: { trigger: 'axis' as const },
  legend: { data: ['计划产量', '实际产量'], textStyle: { color: '#94A3B8' } },
  xAxis: { type: 'category' as const, data: productionData.value.map(d => d.date), axisLine: { lineStyle: { color: '#334155' } }, axisLabel: { color: '#94A3B8' } },
  yAxis: { type: 'value' as const, axisLine: { lineStyle: { color: '#334155' } }, axisLabel: { color: '#94A3B8' }, splitLine: { lineStyle: { color: '#1E293B' } } },
  series: [
    { name: '计划产量', type: 'bar' as const, data: productionData.value.map(d => d.plannedQuantity), itemStyle: { color: '#3B82F6' } },
    { name: '实际产量', type: 'bar' as const, data: productionData.value.map(d => d.actualQuantity), itemStyle: { color: '#10B981' } }
  ]
}))

// 效率图表配置
const efficiencyChartOption = computed(() => ({
  tooltip: { trigger: 'axis' as const },
  legend: { data: ['利用率', '故障率'], textStyle: { color: '#94A3B8' } },
  xAxis: { type: 'category' as const, data: efficiencyData.value.map(d => d.equipmentName), axisLabel: { rotate: 30, color: '#94A3B8' }, axisLine: { lineStyle: { color: '#334155' } } },
  yAxis: { type: 'value' as const, max: 100, axisLabel: { formatter: '{value}%', color: '#94A3B8' }, axisLine: { lineStyle: { color: '#334155' } }, splitLine: { lineStyle: { color: '#1E293B' } } },
  series: [
    { name: '利用率', type: 'bar' as const, data: efficiencyData.value.map(d => (d.utilizationRate * 100).toFixed(1)), itemStyle: { color: '#007AFF' } },
    { name: '故障率', type: 'bar' as const, data: efficiencyData.value.map(d => (d.faultRate * 100).toFixed(1)), itemStyle: { color: '#EF4444' } }
  ]
}))

// 获取报表数据
async function fetchReport() {
  if (!dateRange.value) {
    message.warning('请选择日期范围')
    return
  }
  const [start, end] = dateRange.value
  const params = {
    startDate: new Date(start).toISOString().split('T')[0],
    endDate: new Date(end).toISOString().split('T')[0]
  }
  loading.value = true
  try {
    // 同时获取两种报表数据
    const [prodData, effData] = await Promise.all([
      reportApi.getProductionReport(params),
      reportApi.getEfficiencyReport(params)
    ])
    productionData.value = prodData
    efficiencyData.value = effData
  } catch (e: any) {
    message.error(e?.message || '获取报表失败')
  } finally {
    loading.value = false
  }
}

// 导出报表
async function handleExport() {
  if (!dateRange.value) {
    message.warning('请选择日期范围')
    return
  }
  const [start, end] = dateRange.value
  const params = {
    startDate: new Date(start).toISOString().split('T')[0],
    endDate: new Date(end).toISOString().split('T')[0],
    format: 'excel'
  }
  try {
    const response: any = activeTab.value === 'production'
      ? await reportApi.exportProductionReport(params)
      : await reportApi.exportEfficiencyReport(params)
    // 从axios响应中获取blob数据
    const blob = new Blob([response.data], { 
      type: response.headers['content-type'] || 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' 
    })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    // 尝试从响应头获取文件名，否则使用默认名称
    const contentDisposition = response.headers['content-disposition']
    let filename = `${activeTab.value}_report.xlsx`
    if (contentDisposition) {
      const match = contentDisposition.match(/filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/)
      if (match && match[1]) {
        filename = decodeURIComponent(match[1].replace(/['"]/g, ''))
      }
    }
    a.download = filename
    a.click()
    URL.revokeObjectURL(url)
    message.success('导出成功')
  } catch {
    message.error('导出失败')
  }
}

// 页面加载时自动查询数据
onMounted(() => {
  fetchReport()
})
</script>

<style scoped>
.report-page {
  min-height: 100%;
}

.page-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-6);
  gap: var(--space-4);
  flex-wrap: wrap;
}

.date-picker {
  min-width: 280px;
}

.toolbar-actions {
  display: flex;
  gap: var(--space-3);
}

.btn {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-3) var(--space-5);
  border-radius: var(--radius-lg);
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-normal);
}

.btn svg {
  width: 18px;
  height: 18px;
}

.btn--primary {
  background: linear-gradient(135deg, var(--primary), var(--primary-light));
  color: white;
  border: none;
}

.btn--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px var(--primary-glow);
}

.btn--secondary {
  background: var(--bg-glass);
  color: var(--text-primary);
  border: 1px solid var(--border);
}

.btn--secondary:hover {
  background: var(--bg-card-hover);
  border-color: var(--border-hover);
}

.report-tabs {
  background: transparent;
}

.report-content {
  display: flex;
  flex-direction: column;
  gap: var(--space-5);
}

.chart-panel {
  margin-bottom: var(--space-4);
}

.table-container {
  padding: var(--space-5);
  background: #1E293BF2;
  border: 1px solid #47556566;
  border-radius: var(--radius-lg);
}

@media (max-width: 640px) {
  .page-toolbar {
    flex-direction: column;
    align-items: stretch;
  }
  
  .date-picker {
    width: 100%;
  }
  
  .toolbar-actions {
    justify-content: flex-end;
  }
}
</style>
