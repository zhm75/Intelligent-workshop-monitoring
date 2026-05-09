<template>
  <div class="dashboard-screen">
    <!-- 头部标题 -->
    <div class="screen-header">
      <div class="header-left">
        <div class="time-display">{{ currentTime }}</div>
      </div>
      <div class="header-center">
        <h1 class="main-title">智能车间监控大屏</h1>
        <div class="subtitle">Workshop Monitoring Dashboard</div>
      </div>
      <div class="header-right">
        <div class="weather-info">
          <span>{{ currentDate }}</span>
        </div>
        <!-- 全屏控制按钮 -->
        <div class="fullscreen-controls">
          <button v-if="!isFullscreen" class="fullscreen-btn" @click="enterFullscreen" title="进入全屏">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M8 3H5a2 2 0 00-2 2v3m18 0V5a2 2 0 00-2-2h-3m0 18h3a2 2 0 002-2v-3M3 16v3a2 2 0 002 2h3"/>
            </svg>
          </button>
          <button v-else class="fullscreen-btn" @click="exitFullscreenMode" title="退出全屏">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M8 3v3a2 2 0 01-2 2H3m18 0h-3a2 2 0 01-2-2V3m0 18v-3a2 2 0 012-2h3M3 16h3a2 2 0 012 2v3"/>
            </svg>
          </button>
          <button class="exit-btn" @click="exitToHome" title="返回首页">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="6" x2="6" y2="18"/>
              <line x1="6" y1="6" x2="18" y2="18"/>
            </svg>
          </button>
        </div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="screen-content">
      <!-- 第一行 -->
      <div class="content-row">
        <!-- 设备总览 -->
        <div class="panel equipment-overview">
          <div class="panel-header">
            <h3>设备总览</h3>
          </div>
          <div class="panel-content">
            <div class="overview-stats">
              <div class="stat-item">
                <div class="stat-number">
                  <AnimatedNumber :value="equipmentStats.total" />
                </div>
                <div class="stat-label">设备总数</div>
              </div>
              <div class="stat-item running">
                <div class="stat-number">
                  <AnimatedNumber :value="equipmentStats.running" />
                </div>
                <div class="stat-label">运行中</div>
              </div>
              <div class="stat-item idle">
                <div class="stat-number">
                  <AnimatedNumber :value="equipmentStats.idle" />
                </div>
                <div class="stat-label">空闲</div>
              </div>
              <div class="stat-item fault">
                <div class="stat-number">
                  <AnimatedNumber :value="equipmentStats.fault" />
                </div>
                <div class="stat-label">故障</div>
              </div>
              <div class="stat-item maintenance">
                <div class="stat-number">
                  <AnimatedNumber :value="equipmentStats.maintenance" />
                </div>
                <div class="stat-label">维护中</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 生产效率趋势 -->
        <div class="panel efficiency-trend">
          <div class="panel-header">
            <h3>生产效率趋势</h3>
          </div>
          <div class="panel-content">
            <div ref="efficiencyChart" class="chart-container"></div>
          </div>
        </div>

        <!-- 设备状态分布 -->
        <div class="panel status-distribution">
          <div class="panel-header">
            <h3>设备状态分布</h3>
          </div>
          <div class="panel-content">
            <div ref="statusChart" class="chart-container"></div>
          </div>
        </div>
      </div>

      <!-- 第二行 -->
      <div class="content-row">
        <!-- 实时产量 -->
        <div class="panel production-output">
          <div class="panel-header">
            <h3>实时产量统计</h3>
          </div>
          <div class="panel-content">
            <div ref="productionChart" class="chart-container"></div>
          </div>
        </div>

        <!-- 设备温度监控 -->
        <div class="panel temperature-monitor">
          <div class="panel-header">
            <h3>设备温度监控</h3>
          </div>
          <div class="panel-content">
            <div ref="temperatureChart" class="chart-container"></div>
          </div>
        </div>

        <!-- 工单完成情况 -->
        <div class="panel work-order-status">
          <div class="panel-header">
            <h3>工单完成情况</h3>
          </div>
          <div class="panel-content">
            <div ref="workOrderChart" class="chart-container"></div>
          </div>
        </div>
      </div>

      <!-- 第三行 -->
      <div class="content-row">
        <!-- 设备运行时长 -->
        <div class="panel running-hours">
          <div class="panel-header">
            <h3>设备运行时长</h3>
          </div>
          <div class="panel-content">
            <div ref="runningHoursChart" class="chart-container"></div>
          </div>
        </div>

        <!-- 报警信息 -->
        <div class="panel alert-info">
          <div class="panel-header">
            <h3>实时报警</h3>
          </div>
          <div class="panel-content">
            <div class="alert-list">
              <div 
                v-for="alert in alerts" 
                :key="alert.id"
                class="alert-item"
                :class="alert.level"
              >
                <div class="alert-time">{{ alert.time }}</div>
                <div class="alert-message">{{ alert.message }}</div>
                <div class="alert-level">{{ alert.levelText }}</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 生产计划进度 -->
        <div class="panel production-progress">
          <div class="panel-header">
            <h3>生产计划进度</h3>
          </div>
          <div class="panel-content">
            <div class="progress-list">
              <div 
                v-for="plan in productionPlans" 
                :key="plan.id"
                class="progress-item"
              >
                <div class="plan-name">{{ plan.name }}</div>
                <div class="progress-bar">
                  <div 
                    class="progress-fill" 
                    :style="{ width: plan.progress + '%' }"
                  ></div>
                </div>
                <div class="progress-text">{{ plan.progress }}%</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { dashboardApi } from '@/api/dashboard'
import AnimatedNumber from '@/components/AnimatedNumber.vue'

const router = useRouter()

// 全屏状态
const isFullscreen = ref(false)

// 响应式数据
const currentTime = ref('')
const currentDate = ref('')
const equipmentStats = ref({
  total: 0,
  running: 0,
  idle: 0,
  fault: 0,
  maintenance: 0
})

// 图表引用
const efficiencyChart = ref()
const statusChart = ref()
const productionChart = ref()
const temperatureChart = ref()
const workOrderChart = ref()
const runningHoursChart = ref()

// 报警信息（从API获取）
const alerts = ref<any[]>([])

// 生产计划（从API获取）
const productionPlans = ref<any[]>([])

// 效率趋势数据
const efficiencyTrendData = ref<{time: string, efficiency: number}[]>([])

// 温度数据
const temperatureData = ref<{name: string, temperature: number}[]>([])

// 产量数据
const productionData = ref<{types: string[], planned: number[], actual: number[]}>({
  types: [],
  planned: [],
  actual: []
})

// 工单数据
const workOrderData = ref({
  completed: 0,
  inProgress: 0,
  dispatched: 0,
  pending: 0
})

// 运行时长数据
const runningHoursData = ref<{code: string, runningHours: number}[]>([])

let timeInterval: NodeJS.Timeout
let dataInterval: NodeJS.Timeout
// 更新所有图表
const updateAllCharts = () => {
  updateStatusChart()
  updateEfficiencyChart(efficiencyTrendData.value)
  updateProductionChartFromData()
  updateTemperatureChartFromData()
  updateWorkOrderChartFromData()
  updateRunningHoursChartFromData()
}

// 更新效率趋势图
const updateEfficiencyChartFromData = () => {
  const chartDom = efficiencyChart.value
  if (!chartDom) return
  const chart = echarts.getInstanceByDom(chartDom) || echarts.init(chartDom)
  
  const times = efficiencyTrendData.value.map(item => item.time)
  const efficiencies = efficiencyTrendData.value.map(item => item.efficiency)
  
  chart.setOption({
    series: [{ data: efficiencies }],
    xAxis: { data: times }
  })
}

// 更新产量图
const updateProductionChartFromData = () => {
  const chartDom = productionChart.value
  if (!chartDom) return
  const chart = echarts.getInstanceByDom(chartDom) || echarts.init(chartDom)
  
  chart.setOption({
    xAxis: [{ data: productionData.value.types }],
    series: [
      { data: productionData.value.planned },
      { data: productionData.value.actual }
    ]
  })
}

// 更新温度图
const updateTemperatureChartFromData = () => {
  const chartDom = temperatureChart.value
  if (!chartDom) return
  const chart = echarts.getInstanceByDom(chartDom) || echarts.init(chartDom)
  
  const names = temperatureData.value.map(item => item.name?.substring(0, 6))
  const temperatures = temperatureData.value.map(item => item.temperature)
  
  chart.setOption({
    xAxis: { data: names },
    series: [{ data: temperatures }]
  })
}

// 更新工单图
const updateWorkOrderChartFromData = () => {
  const chartDom = workOrderChart.value
  if (!chartDom) return
  const chart = echarts.getInstanceByDom(chartDom) || echarts.init(chartDom)
  
  chart.setOption({
    series: [{
      data: [
        { value: workOrderData.value.completed, name: '已完成' },
        { value: workOrderData.value.inProgress, name: '进行中' },
        { value: workOrderData.value.dispatched, name: '已派工' },
        { value: workOrderData.value.pending, name: '待派工' }
      ]
    }]
  })
}

// 更新运行时长图
const updateRunningHoursChartFromData = () => {
  const chartDom = runningHoursChart.value
  if (!chartDom) return
  const chart = echarts.getInstanceByDom(chartDom) || echarts.init(chartDom)
  
  const codes = runningHoursData.value.map(item => item.code)
  const hours = runningHoursData.value.map(item => Math.round(item.runningHours * 100) / 100)
  
  chart.setOption({
    xAxis: { data: codes },
    series: [{ data: hours }]
  })
}

// 进入浏览器全屏
const enterFullscreen = () => {
  const elem = document.documentElement
  if (elem.requestFullscreen) {
    elem.requestFullscreen()
  } else if ((elem as any).webkitRequestFullscreen) {
    (elem as any).webkitRequestFullscreen()
  } else if ((elem as any).msRequestFullscreen) {
    (elem as any).msRequestFullscreen()
  }
}

// 退出浏览器全屏
const exitFullscreenMode = () => {
  if (document.exitFullscreen) {
    document.exitFullscreen()
  } else if ((document as any).webkitExitFullscreen) {
    (document as any).webkitExitFullscreen()
  } else if ((document as any).msExitFullscreen) {
    (document as any).msExitFullscreen()
  }
}

// 监听全屏状态变化
const handleFullscreenChange = () => {
  isFullscreen.value = !!document.fullscreenElement
}

// 返回首页
const exitToHome = () => {
  if (document.fullscreenElement) {
    exitFullscreenMode()
  }
  router.push('/dashboard')
}

// 更新时间
const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN', { hour12: false })
  currentDate.value = now.toLocaleDateString('zh-CN', { 
    year: 'numeric', 
    month: 'long', 
    day: 'numeric',
    weekday: 'long'
  })
}

// 加载大屏数据（从数据库获取真实数据）
const loadScreenData = async () => {
  try {
    const data = await dashboardApi.getScreenData()
    
    // 更新设备统计
    equipmentStats.value = {
      total: data.equipment.total || 0,
      running: data.equipment.running || 0,
      idle: data.equipment.idle || 0,
      fault: data.equipment.fault || 0,
      maintenance: data.equipment.maintenance || 0
    }
    
    // 更新报警信息（从API获取）
    alerts.value = data.alerts?.alerts || []
    
    // 更新生产计划（从API获取）
    productionPlans.value = data.productionPlans || []
    
    // 更新效率趋势数据
    efficiencyTrendData.value = data.production?.efficiencyTrend || []
    
    // 更新温度数据
    temperatureData.value = data.equipment?.temperatureData || []
    
    // 更新工单数据
    workOrderData.value = {
      completed: data.workOrder?.completed || 0,
      inProgress: data.workOrder?.inProgress || 0,
      dispatched: data.workOrder?.dispatched || 0,
      pending: data.workOrder?.pending || 0
    }
    
    // 更新运行时长数据
    runningHoursData.value = data.equipment?.runningHoursData || []
    
    // 更新产量数据（按设备类型）
    const outputByType = data.production?.outputByType || {}
    const planVsActual = data.production?.planVsActual || []
    productionData.value = {
      types: planVsActual.map((item: any) => item.type) || Object.keys(outputByType),
      planned: planVsActual.map((item: any) => item.planned) || [],
      actual: planVsActual.map((item: any) => item.actual) || Object.values(outputByType)
    }
    
    // 更新图表
    updateCharts(data)
  } catch (error) {
    console.error('加载大屏数据失败:', error)
  }
}

// 更新图表
const updateCharts = (data: any) => {
  updateStatusChart()
  updateEfficiencyChart(data.production.efficiencyTrend)
  updateProductionChart(data.production.outputByType)
  updateTemperatureChart(data.equipment.temperatureData)
  updateWorkOrderChart(data.workOrder)
  updateRunningHoursChart(data.equipment.runningHoursData)
}

// 设备状态分布图
const updateStatusChart = () => {
  const chart = echarts.init(statusChart.value)
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 5,
      top: 'center',
      textStyle: {
        color: '#fff',
        fontSize: 10
      },
      itemWidth: 10,
      itemHeight: 10,
      itemGap: 8
    },
    series: [
      {
        name: '设备状态',
        type: 'pie',
        radius: ['35%', '60%'],
        center: ['65%', '50%'],
        data: [
          { value: equipmentStats.value.running, name: '运行中', itemStyle: { color: '#007AFF' } },
          { value: equipmentStats.value.idle, name: '空闲', itemStyle: { color: '#0088ff' } },
          { value: equipmentStats.value.fault, name: '故障', itemStyle: { color: '#ff4444' } },
          { value: equipmentStats.value.maintenance, name: '维护中', itemStyle: { color: '#ffaa00' } }
        ],
        label: {
          show: false
        },
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }
  chart.setOption(option)
}

// 生产效率趋势图
const updateEfficiencyChart = (trendData: any[]) => {
  const chart = echarts.init(efficiencyChart.value)
  
  const times = trendData?.map(item => item.time) || []
  const efficiencies = trendData?.map(item => item.efficiency) || []
  
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['生产效率'],
      textStyle: {
        color: '#fff',
        fontSize: 10
      },
      top: 0,
      right: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '10%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: times,
      axisLine: {
        lineStyle: {
          color: '#4a90e2'
        }
      },
      axisLabel: {
        color: '#fff',
        fontSize: 10
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        lineStyle: {
          color: '#4a90e2'
        }
      },
      axisLabel: {
        color: '#fff',
        fontSize: 10
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(74, 144, 226, 0.3)'
        }
      }
    },
    series: [
      {
        name: '生产效率',
        type: 'line',
        stack: 'Total',
        smooth: true,
        data: efficiencies,
        lineStyle: {
          color: '#007AFF'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            {
              offset: 0,
              color: 'rgba(0, 122, 255, 0.3)'
            },
            {
              offset: 1,
              color: 'rgba(0, 122, 255, 0.1)'
            }
          ])
        }
      }
    ]
  }
  chart.setOption(option)
}

// 实时产量统计图（使用真实数据）
const updateProductionChart = (outputData: any) => {
  const chart = echarts.init(productionChart.value)
  
  // 从planVsActual获取数据
  const types = productionData.value.types.length > 0 ? productionData.value.types : ['数控机床', '装配线', '焊接机', '包装机']
  const planned = productionData.value.planned.length > 0 ? productionData.value.planned : []
  const actual = productionData.value.actual.length > 0 ? productionData.value.actual : []
  
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    legend: {
      data: ['计划产量', '实际产量'],
      textStyle: {
        color: '#fff',
        fontSize: 10
      },
      top: 0,
      right: 10,
      itemWidth: 12,
      itemHeight: 8
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: '15%',
      containLabel: true
    },
    xAxis: [
      {
        type: 'category',
        data: types,
        axisPointer: {
          type: 'shadow'
        },
        axisLine: {
          lineStyle: {
            color: '#4a90e2'
          }
        },
        axisLabel: {
          color: '#fff',
          fontSize: 9,
          interval: 0,
          rotate: 30
        }
      }
    ],
    yAxis: [
      {
        type: 'value',
        axisLine: {
          lineStyle: {
            color: '#4a90e2'
          }
        },
        axisLabel: {
          color: '#fff',
          fontSize: 10
        },
        splitLine: {
          lineStyle: {
            color: 'rgba(74, 144, 226, 0.3)'
          }
        }
      }
    ],
    series: [
      {
        name: '计划产量',
        type: 'bar',
        barMaxWidth: 20,
        data: planned,
        itemStyle: {
          color: '#0088ff'
        }
      },
      {
        name: '实际产量',
        type: 'bar',
        barMaxWidth: 20,
        data: actual,
        itemStyle: {
          color: '#007AFF'
        }
      }
    ]
  }
  chart.setOption(option)
}

// 设备温度监控图
const updateTemperatureChart = (temperatureData: any[]) => {
  const chart = echarts.init(temperatureChart.value)
  
  const equipmentNames = temperatureData?.map(item => item.name?.substring(0, 6)) || []
  const temperatures = temperatureData?.map(item => item.temperature) || []
  
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['设备温度'],
      textStyle: {
        color: '#fff',
        fontSize: 10
      },
      top: 0,
      right: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: equipmentNames,
      axisLine: {
        lineStyle: {
          color: '#4a90e2'
        }
      },
      axisLabel: {
        color: '#fff',
        rotate: 45,
        fontSize: 9,
        interval: 0,
        overflow: 'truncate',
        width: 50
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        lineStyle: {
          color: '#4a90e2'
        }
      },
      axisLabel: {
        color: '#fff',
        fontSize: 10
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(74, 144, 226, 0.3)'
        }
      }
    },
    series: [
      {
        name: '设备温度',
        type: 'bar',
        data: temperatures,
        barMaxWidth: 30,
        itemStyle: {
          // 根据温度值返回不同颜色：高温红色、中温黄色、正常蓝色
          color: function(params: any) {
            const temp = params.value
            if (temp > 80) return '#ff4444'
            if (temp > 60) return '#ffaa00'
            return '#007AFF'
          }
        }
      }
    ]
  }
  chart.setOption(option)
}

// 工单完成情况图（使用真实数据）
const updateWorkOrderChart = (workOrderStats: any) => {
  const chart = echarts.init(workOrderChart.value)
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 5,
      top: 'center',
      textStyle: {
        color: '#fff',
        fontSize: 10
      },
      itemWidth: 10,
      itemHeight: 10,
      itemGap: 8
    },
    series: [
      {
        name: '工单状态',
        type: 'pie',
        radius: ['35%', '60%'],
        center: ['65%', '50%'],
        data: [
          { value: workOrderStats?.completed || 0, name: '已完成', itemStyle: { color: '#007AFF' } },
          { value: workOrderStats?.inProgress || 0, name: '进行中', itemStyle: { color: '#0088ff' } },
          { value: workOrderStats?.dispatched || 0, name: '已派工', itemStyle: { color: '#ffaa00' } },
          { value: workOrderStats?.pending || 0, name: '待派工', itemStyle: { color: '#888888' } }
        ],
        label: {
          show: false
        },
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }
  chart.setOption(option)
}

// 设备运行时长图
const updateRunningHoursChart = (runningHoursData: any[]) => {
  const chart = echarts.init(runningHoursChart.value)
  
  const equipmentNames = runningHoursData?.map(item => item.code) || []
  const runningHours = runningHoursData?.map(item => item.runningHours) || []
  
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '10%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: equipmentNames,
      axisLine: {
        lineStyle: {
          color: '#4a90e2'
        }
      },
      axisLabel: {
        color: '#fff',
        fontSize: 9,
        interval: 0
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        lineStyle: {
          color: '#4a90e2'
        }
      },
      axisLabel: {
        color: '#fff',
        fontSize: 10
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(74, 144, 226, 0.3)'
        }
      }
    },
    series: [
      {
        name: '运行时长',
        type: 'bar',
        barMaxWidth: 25,
        data: runningHours,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#0088ff' },
            { offset: 1, color: '#004488' }
          ])
        }
      }
    ]
  }
  chart.setOption(option)
}

onMounted(() => {
  // 初始化时间显示
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
  
  // 初始化数据（从数据库获取）
  loadScreenData()
  dataInterval = setInterval(loadScreenData, 30000) // 30秒从API刷新一次
  
  // 监听全屏状态变化
  document.addEventListener('fullscreenchange', handleFullscreenChange)
  document.addEventListener('webkitfullscreenchange', handleFullscreenChange)
  
  // 监听窗口大小变化
  window.addEventListener('resize', () => {
    // 重新调整所有图表大小
    setTimeout(() => {
      const charts = [
        efficiencyChart.value,
        statusChart.value,
        productionChart.value,
        temperatureChart.value,
        workOrderChart.value,
        runningHoursChart.value
      ]
      
      charts.forEach(chartRef => {
        if (chartRef) {
          const chart = echarts.getInstanceByDom(chartRef)
          if (chart) {
            chart.resize()
          }
        }
      })
    }, 100)
  })
})

onUnmounted(() => {
  // 清理所有定时器
  if (timeInterval) {
    clearInterval(timeInterval)
  }
  if (dataInterval) {
    clearInterval(dataInterval)
  }
  document.removeEventListener('fullscreenchange', handleFullscreenChange)
  document.removeEventListener('webkitfullscreenchange', handleFullscreenChange)
})
</script>

<style scoped>
/* 导入全局样式 */
@import '@/styles/globals.css';

.dashboard-screen {
  width: 100vw;
  height: 100vh;
  background: linear-gradient(135deg, var(--bg-primary) 0%, var(--bg-secondary) 50%, var(--bg-primary) 100%);
  color: var(--text-primary);
  overflow: hidden;
  font-family: var(--font-body);
  position: relative;
}

/* 全屏控制按钮 - 放在头部右侧日期旁边 */
.fullscreen-controls {
  display: flex;
  gap: 8px;
}

.fullscreen-btn,
.exit-btn {
  width: 32px;
  height: 32px;
  background: #1E293BCC;
  border: 1px solid #47556980;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
  backdrop-filter: blur(10px);
  color: #CBD5E1;
}

.fullscreen-btn svg,
.exit-btn svg {
  width: 16px;
  height: 16px;
}

.fullscreen-btn:hover {
  background: #3B82F64D;
  border-color: #3B82F6;
  color: #60A5FA;
  transform: scale(1.05);
}

.exit-btn:hover {
  background: #EF44444D;
  border-color: #EF4444;
  color: #F87171;
  transform: scale(1.05);
}

.screen-header {
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 40px;
  background: linear-gradient(90deg, #0088FF1A 0%, #007AFF1A 100%);
  border-bottom: 2px solid #4A90E24D;
}

.header-left, .header-right {
  flex: 1;
}

.header-right {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 15px;
}

.header-center {
  flex: 2;
  text-align: center;
}

.time-display {
  font-size: 24px;
  font-weight: bold;
  color: #007AFF;
  text-shadow: 0 0 10px #007AFF80;
}

.main-title {
  font-size: 36px;
  font-weight: bold;
  margin: 0;
  background: linear-gradient(45deg, #007AFF, #0088ff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  text-shadow: 0 0 20px #007AFF4D;
}

.subtitle {
  font-size: 14px;
  color: #4a90e2;
  margin-top: 5px;
}

.weather-info {
  text-align: right;
  font-size: 16px;
  color: #4a90e2;
}

.screen-content {
  height: calc(100vh - 80px);
  padding: 15px;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.content-row {
  flex: 1;
  display: flex;
  gap: 15px;
  min-height: 0;
}

.panel {
  flex: 1;
  background: #1E293BE6;
  border: 1px solid #47556566;
  border-radius: 12px;
  backdrop-filter: blur(10px);
  display: flex;
  flex-direction: column;
  min-height: 0;
  overflow: hidden;
}

.panel:hover {
  border-color: #64748B99;
}

@keyframes panelFadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.panel-header {
  height: 40px;
  display: flex;
  align-items: center;
  padding: 0 16px;
  background: linear-gradient(90deg, #0088FF26 0%, #007AFF26 100%);
  border-bottom: 1px solid #4A90E24D;
  flex-shrink: 0;
}

.panel-header h3 {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
  color: #ffffff;
}

.panel-content {
  flex: 1;
  padding: 12px;
  min-height: 0;
  overflow: hidden;
}

.chart-container {
  width: 100%;
  height: 100%;
  min-height: 100px;
}

/* 中间行特殊处理 - 温度监控图表 */
.temperature-monitor .chart-container {
  min-height: 120px;
}

.equipment-overview {
  flex: 0.8;
}

.overview-stats {
  display: flex;
  justify-content: space-around;
  align-items: center;
  height: 100%;
}

.stat-item {
  text-align: center;
  padding: 12px 16px;
  border-radius: 8px;
  background: #0088FF1A;
  border: 1px solid #0088FF4D;
  min-width: 70px;
  transition: all 0.3s ease;
}

.stat-item:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 15px #0088FF4D;
}

@keyframes statItemPulse {
  0%, 100% {
    box-shadow: 0 0 5px #0088FF4D;
  }
  50% {
    box-shadow: 0 0 20px #0088FF99;
  }
}

.stat-item.running {
  background: #007AFF1A;
  border-color: #007AFF4D;
}

.stat-item.running:hover {
  box-shadow: 0 4px 15px #007AFF4D;
}

.stat-item.idle {
  background: #0088FF1A;
  border-color: #0088FF4D;
}

.stat-item.idle:hover {
  box-shadow: 0 4px 15px #0088FF4D;
}

.stat-item.fault {
  background: #FF44441A;
  border-color: #FF44444D;
  animation: faultBlink 1s ease-in-out infinite;
}

.stat-item.fault:hover {
  box-shadow: 0 4px 15px #FF44444D;
}

@keyframes faultBlink {
  0%, 100% {
    border-color: #FF44444D;
  }
  50% {
    border-color: #FF4444CC;
  }
}

.stat-item.maintenance {
  background: #FFAA001A;
  border-color: #FFAA004D;
}

.stat-item.maintenance:hover {
  box-shadow: 0 4px 15px #FFAA004D;
}

.stat-number {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 12px;
  color: #4a90e2;
}

.alert-list {
  height: 100%;
  overflow-y: auto;
}

.alert-item {
  display: flex;
  align-items: center;
  padding: 8px 10px;
  margin-bottom: 8px;
  border-radius: 6px;
  border-left: 3px solid;
  font-size: 12px;
}

.alert-item.info {
  background: #0088FF1A;
  border-left-color: #0088ff;
}

.alert-item.warning {
  background: #FFAA001A;
  border-left-color: #ffaa00;
}

.alert-item.error {
  background: #FF44441A;
  border-left-color: #ff4444;
}

.alert-time {
  font-size: 11px;
  color: #4a90e2;
  margin-right: 10px;
  min-width: 55px;
}

.alert-message {
  flex: 1;
  font-size: 12px;
}

.alert-level {
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 4px;
  background: #4A90E233;
}

.progress-list {
  height: 100%;
  overflow-y: auto;
}

.progress-item {
  margin-bottom: 12px;
}

.plan-name {
  font-size: 12px;
  margin-bottom: 4px;
  color: #ffffff;
}

.progress-bar {
  height: 16px;
  background: #4A90E233;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 2px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #0088ff, #007AFF);
  border-radius: 8px;
  transition: width 0.3s ease;
}

.progress-text {
  font-size: 11px;
  color: #4a90e2;
  text-align: right;
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 6px;
}

::-webkit-scrollbar-track {
  background: #4A90E21A;
}

::-webkit-scrollbar-thumb {
  background: #4A90E280;
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: #4A90E2B3;
}

/* 响应式样式 - 小屏幕适配 */
@media screen and (max-width: 1400px) {
  .screen-header {
    height: 60px;
    padding: 0 20px;
  }
  
  .main-title {
    font-size: 28px;
  }
  
  .time-display {
    font-size: 18px;
  }
  
  .screen-content {
    height: calc(100vh - 60px);
    padding: 10px;
    gap: 10px;
  }
  
  .content-row {
    gap: 10px;
  }
  
  .panel-header {
    height: 32px;
    padding: 0 12px;
  }
  
  .panel-header h3 {
    font-size: 12px;
  }
  
  .panel-content {
    padding: 8px;
  }
  
  .stat-item {
    padding: 8px 10px;
    min-width: 55px;
  }
  
  .stat-number {
    font-size: 18px;
  }
  
  .stat-label {
    font-size: 10px;
  }
}

@media screen and (max-width: 1200px) {
  .screen-header {
    height: 50px;
    padding: 0 15px;
  }
  
  .main-title {
    font-size: 22px;
  }
  
  .subtitle {
    font-size: 11px;
  }
  
  .time-display {
    font-size: 16px;
  }
  
  .weather-info {
    font-size: 12px;
  }
  
  .screen-content {
    height: calc(100vh - 50px);
    padding: 8px;
    gap: 8px;
  }
  
  .content-row {
    gap: 8px;
  }
  
  .panel-header {
    height: 28px;
    padding: 0 10px;
  }
  
  .panel-header h3 {
    font-size: 11px;
  }
  
  .panel-content {
    padding: 6px;
  }
  
  .stat-item {
    padding: 6px 8px;
    min-width: 45px;
  }
  
  .stat-number {
    font-size: 16px;
  }
  
  .stat-label {
    font-size: 9px;
  }
  
  .alert-item {
    padding: 6px 8px;
    margin-bottom: 6px;
  }
  
  .alert-time {
    font-size: 9px;
    min-width: 45px;
  }
  
  .alert-message {
    font-size: 10px;
  }
  
  .progress-item {
    margin-bottom: 8px;
  }
  
  .plan-name {
    font-size: 10px;
  }
  
  .progress-bar {
    height: 12px;
  }
  
  .progress-text {
    font-size: 9px;
  }
}
</style>