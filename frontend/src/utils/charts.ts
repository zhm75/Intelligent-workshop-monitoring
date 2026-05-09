// 图表配置工具 - 智能车间监控平台

import type { EChartsOption } from 'echarts'

// 主题色彩配置
export const CHART_COLORS = {
  primary: '#007AFF',
  primaryLight: '#3B82F6',
  primaryDark: '#0056CC',
  success: '#00FF88',
  warning: '#FFAA00',
  error: '#FF4444',
  info: '#00D4FF',
  gradient: {
    primary: ['#007AFF', '#3B82F6'],
    success: ['#00FF88', '#00CC6A'],
    warning: ['#FFAA00', '#FF8800'],
    error: ['#FF4444', '#CC3333'],
    info: ['#00D4FF', '#0099CC']
  }
}

// 通用图表配置
export const BASE_CHART_CONFIG: Partial<EChartsOption> = {
  backgroundColor: 'transparent',
  animation: true,
  animationDuration: 1000,
  animationEasing: 'cubicOut',
  textStyle: {
    fontFamily: 'DM Sans, sans-serif',
    color: '#FFFFFF'
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    top: '10%',
    containLabel: true
  },
  tooltip: {
    backgroundColor: 'rgba(0, 0, 0, 0.8)',
    borderColor: 'rgba(255, 255, 255, 0.1)',
    borderWidth: 1,
    textStyle: {
      color: '#FFFFFF',
      fontSize: 12
    },
    extraCssText: 'backdrop-filter: blur(10px); border-radius: 8px; box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);'
  },
  legend: {
    textStyle: {
      color: '#94A3B8',
      fontSize: 12
    },
    itemGap: 20
  }
}

// 折线图配置生成器
export function createLineChartConfig(data: {
  xAxisData: string[]
  series: Array<{
    name: string
    data: number[]
    color?: string
    smooth?: boolean
    area?: boolean
  }>
  title?: string
}): EChartsOption {
  return {
    ...BASE_CHART_CONFIG,
    title: data.title ? {
      text: data.title,
      textStyle: {
        color: '#FFFFFF',
        fontSize: 16,
        fontWeight: 'bold'
      },
      left: 'center'
    } : undefined,
    xAxis: {
      type: 'category',
      data: data.xAxisData,
      axisLine: {
        lineStyle: {
          color: 'rgba(255, 255, 255, 0.1)'
        }
      },
      axisLabel: {
        color: '#94A3B8',
        fontSize: 11
      },
      splitLine: {
        show: false
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        show: false
      },
      axisLabel: {
        color: '#94A3B8',
        fontSize: 11
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(255, 255, 255, 0.05)',
          type: 'dashed'
        }
      }
    },
    series: data.series.map((item, index) => ({
      name: item.name,
      type: 'line',
      data: item.data,
      smooth: item.smooth ?? true,
      symbol: 'circle',
      symbolSize: 6,
      lineStyle: {
        width: 3,
        color: item.color || CHART_COLORS.gradient.primary[index % 2]
      },
      itemStyle: {
        color: item.color || CHART_COLORS.gradient.primary[index % 2],
        borderWidth: 2,
        borderColor: '#FFFFFF'
      },
      areaStyle: item.area ? {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            {
              offset: 0,
              color: item.color || CHART_COLORS.gradient.primary[0] + '40'
            },
            {
              offset: 1,
              color: item.color || CHART_COLORS.gradient.primary[0] + '10'
            }
          ]
        }
      } : undefined,
      emphasis: {
        focus: 'series',
        itemStyle: {
          shadowBlur: 10,
          shadowColor: item.color || CHART_COLORS.primary
        }
      }
    }))
  }
}

// 柱状图配置生成器
export function createBarChartConfig(data: {
  xAxisData: string[]
  series: Array<{
    name: string
    data: number[]
    color?: string
  }>
  title?: string
  horizontal?: boolean
}): EChartsOption {
  const isHorizontal = data.horizontal || false
  
  return {
    ...BASE_CHART_CONFIG,
    title: data.title ? {
      text: data.title,
      textStyle: {
        color: '#FFFFFF',
        fontSize: 16,
        fontWeight: 'bold'
      },
      left: 'center'
    } : undefined,
    xAxis: {
      type: isHorizontal ? 'value' : 'category',
      data: isHorizontal ? undefined : data.xAxisData,
      axisLine: {
        lineStyle: {
          color: 'rgba(255, 255, 255, 0.1)'
        }
      },
      axisLabel: {
        color: '#94A3B8',
        fontSize: 11
      },
      splitLine: {
        show: isHorizontal,
        lineStyle: {
          color: 'rgba(255, 255, 255, 0.05)',
          type: 'dashed'
        }
      }
    },
    yAxis: {
      type: isHorizontal ? 'category' : 'value',
      data: isHorizontal ? data.xAxisData : undefined,
      axisLine: {
        show: false
      },
      axisLabel: {
        color: '#94A3B8',
        fontSize: 11
      },
      splitLine: {
        show: !isHorizontal,
        lineStyle: {
          color: 'rgba(255, 255, 255, 0.05)',
          type: 'dashed'
        }
      }
    },
    series: data.series.map((item, index) => ({
      name: item.name,
      type: 'bar',
      data: item.data,
      itemStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: isHorizontal ? 1 : 0,
          y2: isHorizontal ? 0 : 1,
          colorStops: [
            {
              offset: 0,
              color: item.color || CHART_COLORS.gradient.primary[0]
            },
            {
              offset: 1,
              color: item.color || CHART_COLORS.gradient.primary[1]
            }
          ]
        },
        borderRadius: isHorizontal ? [0, 4, 4, 0] : [4, 4, 0, 0]
      },
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowColor: item.color || CHART_COLORS.primary
        }
      }
    }))
  }
}

// 饼图配置生成器
export function createPieChartConfig(data: {
  data: Array<{
    name: string
    value: number
    color?: string
  }>
  title?: string
  donut?: boolean
  radius?: string | [string, string]
}): EChartsOption {
  const radius = data.radius || (data.donut ? ['40%', '70%'] : '70%')
  
  return {
    ...BASE_CHART_CONFIG,
    title: data.title ? {
      text: data.title,
      textStyle: {
        color: '#FFFFFF',
        fontSize: 16,
        fontWeight: 'bold'
      },
      left: 'center'
    } : undefined,
    series: [
      {
        type: 'pie',
        radius,
        center: ['50%', '50%'],
        data: data.data.map((item, index) => ({
          name: item.name,
          value: item.value,
          itemStyle: {
            color: item.color || Object.values(CHART_COLORS.gradient)[index % 5][0],
            borderWidth: 2,
            borderColor: 'rgba(255, 255, 255, 0.1)'
          }
        })),
        label: {
          color: '#FFFFFF',
          fontSize: 12,
          formatter: '{b}: {c} ({d}%)'
        },
        labelLine: {
          lineStyle: {
            color: 'rgba(255, 255, 255, 0.3)'
          }
        },
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          },
          label: {
            fontSize: 14,
            fontWeight: 'bold'
          }
        }
      }
    ]
  }
}

// 仪表盘配置生成器
export function createGaugeChartConfig(data: {
  value: number
  max?: number
  title?: string
  unit?: string
  color?: string
}): EChartsOption {
  const maxValue = data.max || 100
  const color = data.color || CHART_COLORS.primary
  
  return {
    ...BASE_CHART_CONFIG,
    series: [
      {
        type: 'gauge',
        center: ['50%', '60%'],
        startAngle: 200,
        endAngle: -40,
        min: 0,
        max: maxValue,
        splitNumber: 5,
        itemStyle: {
          color: color
        },
        progress: {
          show: true,
          width: 8,
          itemStyle: {
            color: {
              type: 'linear',
              x: 0,
              y: 0,
              x2: 1,
              y2: 0,
              colorStops: [
                { offset: 0, color: color + '40' },
                { offset: 1, color: color }
              ]
            }
          }
        },
        pointer: {
          show: false
        },
        axisLine: {
          lineStyle: {
            width: 8,
            color: [[1, 'rgba(255, 255, 255, 0.1)']]
          }
        },
        axisTick: {
          show: false
        },
        splitLine: {
          show: false
        },
        axisLabel: {
          show: false
        },
        title: {
          fontSize: 14,
          color: '#94A3B8',
          offsetCenter: [0, '20%']
        },
        detail: {
          fontSize: 24,
          fontWeight: 'bold',
          color: '#FFFFFF',
          offsetCenter: [0, '0%'],
          formatter: `{value}${data.unit || '%'}`
        },
        data: [
          {
            value: data.value,
            name: data.title || ''
          }
        ]
      }
    ]
  }
}

// 雷达图配置生成器
export function createRadarChartConfig(data: {
  indicators: Array<{
    name: string
    max: number
  }>
  series: Array<{
    name: string
    data: number[]
    color?: string
  }>
  title?: string
}): EChartsOption {
  return {
    ...BASE_CHART_CONFIG,
    title: data.title ? {
      text: data.title,
      textStyle: {
        color: '#FFFFFF',
        fontSize: 16,
        fontWeight: 'bold'
      },
      left: 'center'
    } : undefined,
    radar: {
      indicator: data.indicators,
      center: ['50%', '50%'],
      radius: '70%',
      axisName: {
        color: '#94A3B8',
        fontSize: 12
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(255, 255, 255, 0.1)'
        }
      },
      splitArea: {
        show: false
      },
      axisLine: {
        lineStyle: {
          color: 'rgba(255, 255, 255, 0.1)'
        }
      }
    },
    series: [
      {
        type: 'radar',
        data: data.series.map((item, index) => ({
          name: item.name,
          value: item.data,
          itemStyle: {
            color: item.color || Object.values(CHART_COLORS.gradient)[index % 5][0]
          },
          lineStyle: {
            color: item.color || Object.values(CHART_COLORS.gradient)[index % 5][0],
            width: 2
          },
          areaStyle: {
            color: (item.color || Object.values(CHART_COLORS.gradient)[index % 5][0]) + '20'
          }
        }))
      }
    ]
  }
}

// 热力图配置生成器
export function createHeatmapChartConfig(data: {
  xAxisData: string[]
  yAxisData: string[]
  data: Array<[number, number, number]>
  title?: string
}): EChartsOption {
  return {
    ...BASE_CHART_CONFIG,
    title: data.title ? {
      text: data.title,
      textStyle: {
        color: '#FFFFFF',
        fontSize: 16,
        fontWeight: 'bold'
      },
      left: 'center'
    } : undefined,
    xAxis: {
      type: 'category',
      data: data.xAxisData,
      splitArea: {
        show: true,
        areaStyle: {
          color: ['rgba(255, 255, 255, 0.02)', 'rgba(255, 255, 255, 0.05)']
        }
      },
      axisLabel: {
        color: '#94A3B8',
        fontSize: 11
      }
    },
    yAxis: {
      type: 'category',
      data: data.yAxisData,
      splitArea: {
        show: true,
        areaStyle: {
          color: ['rgba(255, 255, 255, 0.02)', 'rgba(255, 255, 255, 0.05)']
        }
      },
      axisLabel: {
        color: '#94A3B8',
        fontSize: 11
      }
    },
    visualMap: {
      min: 0,
      max: Math.max(...data.data.map(item => item[2])),
      calculable: true,
      orient: 'horizontal',
      left: 'center',
      bottom: '5%',
      inRange: {
        color: [CHART_COLORS.info + '40', CHART_COLORS.info, CHART_COLORS.warning, CHART_COLORS.error]
      },
      textStyle: {
        color: '#94A3B8'
      }
    },
    series: [
      {
        type: 'heatmap',
        data: data.data,
        label: {
          show: true,
          color: '#FFFFFF',
          fontSize: 10
        },
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }
}

// 响应式图表配置
export function makeChartResponsive(option: EChartsOption): EChartsOption {
  return {
    ...option,
    media: [
      {
        query: { maxWidth: 768 },
        option: {
          grid: {
            left: '5%',
            right: '5%',
            bottom: '5%',
            top: '15%'
          },
          legend: {
            orient: 'horizontal',
            bottom: 0,
            itemGap: 10
          },
          title: {
            textStyle: {
              fontSize: 14
            }
          }
        }
      },
      {
        query: { maxWidth: 480 },
        option: {
          grid: {
            left: '8%',
            right: '8%',
            bottom: '8%',
            top: '20%'
          },
          title: {
            textStyle: {
              fontSize: 12
            }
          },
          legend: {
            itemGap: 5
          }
        }
      }
    ]
  }
}

// 图表主题配置
export const CHART_THEME = {
  color: [
    CHART_COLORS.primary,
    CHART_COLORS.success,
    CHART_COLORS.warning,
    CHART_COLORS.error,
    CHART_COLORS.info,
    CHART_COLORS.primaryLight
  ],
  backgroundColor: 'transparent',
  textStyle: {
    fontFamily: 'DM Sans, sans-serif',
    color: '#FFFFFF'
  },
  title: {
    textStyle: {
      color: '#FFFFFF',
      fontFamily: 'Space Grotesk, sans-serif'
    }
  },
  line: {
    itemStyle: {
      borderWidth: 2
    },
    lineStyle: {
      width: 3
    },
    symbolSize: 6,
    symbol: 'circle',
    smooth: true
  },
  radar: {
    itemStyle: {
      borderWidth: 2
    },
    lineStyle: {
      width: 2
    },
    symbolSize: 4,
    symbol: 'circle',
    smooth: false
  },
  bar: {
    itemStyle: {
      barBorderWidth: 0,
      barBorderColor: '#ccc'
    }
  },
  pie: {
    itemStyle: {
      borderWidth: 2,
      borderColor: 'rgba(255, 255, 255, 0.1)'
    }
  },
  scatter: {
    itemStyle: {
      borderWidth: 2,
      borderColor: '#ccc'
    }
  },
  boxplot: {
    itemStyle: {
      borderWidth: 2,
      borderColor: '#ccc'
    }
  },
  parallel: {
    itemStyle: {
      borderWidth: 2,
      borderColor: '#ccc'
    }
  },
  sankey: {
    itemStyle: {
      borderWidth: 0,
      borderColor: '#ccc'
    }
  },
  funnel: {
    itemStyle: {
      borderWidth: 0,
      borderColor: '#ccc'
    }
  },
  gauge: {
    itemStyle: {
      borderWidth: 0,
      borderColor: '#ccc'
    }
  },
  candlestick: {
    itemStyle: {
      color: CHART_COLORS.success,
      color0: CHART_COLORS.error,
      borderColor: CHART_COLORS.success,
      borderColor0: CHART_COLORS.error,
      borderWidth: 2
    }
  },
  graph: {
    itemStyle: {
      borderWidth: 0,
      borderColor: '#ccc'
    },
    lineStyle: {
      width: 1,
      color: '#aaa'
    },
    symbolSize: 6,
    symbol: 'circle',
    smooth: false,
    color: [
      CHART_COLORS.primary,
      CHART_COLORS.success,
      CHART_COLORS.warning,
      CHART_COLORS.error,
      CHART_COLORS.info
    ],
    label: {
      color: '#FFFFFF'
    }
  },
  map: {
    itemStyle: {
      areaColor: '#eee',
      borderColor: '#444',
      borderWidth: 0.5
    },
    label: {
      color: '#000'
    },
    emphasis: {
      itemStyle: {
        areaColor: 'rgba(255,215,0,0.8)',
        borderColor: '#444',
        borderWidth: 1
      },
      label: {
        color: 'rgb(100,0,0)'
      }
    }
  },
  geo: {
    itemStyle: {
      areaColor: '#eee',
      borderColor: '#444',
      borderWidth: 0.5
    },
    label: {
      color: '#000'
    },
    emphasis: {
      itemStyle: {
        areaColor: 'rgba(255,215,0,0.8)',
        borderColor: '#444',
        borderWidth: 1
      },
      label: {
        color: 'rgb(100,0,0)'
      }
    }
  },
  categoryAxis: {
    axisLine: {
      show: true,
      lineStyle: {
        color: 'rgba(255, 255, 255, 0.1)'
      }
    },
    axisTick: {
      show: true,
      lineStyle: {
        color: 'rgba(255, 255, 255, 0.1)'
      }
    },
    axisLabel: {
      show: true,
      color: '#94A3B8'
    },
    splitLine: {
      show: false,
      lineStyle: {
        color: ['rgba(255, 255, 255, 0.05)']
      }
    },
    splitArea: {
      show: false,
      areaStyle: {
        color: ['rgba(255, 255, 255, 0.02)', 'rgba(255, 255, 255, 0.05)']
      }
    }
  },
  valueAxis: {
    axisLine: {
      show: false,
      lineStyle: {
        color: 'rgba(255, 255, 255, 0.1)'
      }
    },
    axisTick: {
      show: false,
      lineStyle: {
        color: 'rgba(255, 255, 255, 0.1)'
      }
    },
    axisLabel: {
      show: true,
      color: '#94A3B8'
    },
    splitLine: {
      show: true,
      lineStyle: {
        color: ['rgba(255, 255, 255, 0.05)'],
        type: 'dashed'
      }
    },
    splitArea: {
      show: false,
      areaStyle: {
        color: ['rgba(255, 255, 255, 0.02)', 'rgba(255, 255, 255, 0.05)']
      }
    }
  },
  logAxis: {
    axisLine: {
      show: false,
      lineStyle: {
        color: 'rgba(255, 255, 255, 0.1)'
      }
    },
    axisTick: {
      show: false,
      lineStyle: {
        color: 'rgba(255, 255, 255, 0.1)'
      }
    },
    axisLabel: {
      show: true,
      color: '#94A3B8'
    },
    splitLine: {
      show: true,
      lineStyle: {
        color: ['rgba(255, 255, 255, 0.05)']
      }
    },
    splitArea: {
      show: false,
      areaStyle: {
        color: ['rgba(255, 255, 255, 0.02)', 'rgba(255, 255, 255, 0.05)']
      }
    }
  },
  timeAxis: {
    axisLine: {
      show: true,
      lineStyle: {
        color: 'rgba(255, 255, 255, 0.1)'
      }
    },
    axisTick: {
      show: true,
      lineStyle: {
        color: 'rgba(255, 255, 255, 0.1)'
      }
    },
    axisLabel: {
      show: true,
      color: '#94A3B8'
    },
    splitLine: {
      show: false,
      lineStyle: {
        color: ['rgba(255, 255, 255, 0.05)']
      }
    },
    splitArea: {
      show: false,
      areaStyle: {
        color: ['rgba(255, 255, 255, 0.02)', 'rgba(255, 255, 255, 0.05)']
      }
    }
  },
  toolbox: {
    iconStyle: {
      borderColor: '#94A3B8'
    },
    emphasis: {
      iconStyle: {
        borderColor: '#FFFFFF'
      }
    }
  },
  legend: {
    textStyle: {
      color: '#94A3B8'
    }
  },
  tooltip: {
    axisPointer: {
      lineStyle: {
        color: 'rgba(255, 255, 255, 0.2)',
        width: 1
      },
      crossStyle: {
        color: 'rgba(255, 255, 255, 0.2)',
        width: 1
      }
    }
  },
  timeline: {
    lineStyle: {
      color: 'rgba(255, 255, 255, 0.1)',
      width: 2
    },
    itemStyle: {
      color: CHART_COLORS.primary,
      borderWidth: 1
    },
    controlStyle: {
      color: CHART_COLORS.primary,
      borderColor: CHART_COLORS.primary,
      borderWidth: 1
    },
    checkpointStyle: {
      color: CHART_COLORS.primary,
      borderColor: 'rgba(255, 255, 255, 0.3)'
    },
    label: {
      color: '#94A3B8'
    },
    emphasis: {
      itemStyle: {
        color: CHART_COLORS.primaryLight
      },
      controlStyle: {
        color: CHART_COLORS.primaryLight,
        borderColor: CHART_COLORS.primaryLight,
        borderWidth: 2
      },
      label: {
        color: '#FFFFFF'
      }
    }
  },
  visualMap: {
    color: [CHART_COLORS.error, CHART_COLORS.warning, CHART_COLORS.success]
  },
  dataZoom: {
    backgroundColor: 'rgba(255, 255, 255, 0.05)',
    dataBackgroundColor: 'rgba(255, 255, 255, 0.1)',
    fillerColor: 'rgba(0, 122, 255, 0.2)',
    handleColor: CHART_COLORS.primary,
    handleSize: '100%',
    textStyle: {
      color: '#94A3B8'
    }
  },
  markPoint: {
    label: {
      color: '#FFFFFF'
    },
    emphasis: {
      label: {
        color: '#FFFFFF'
      }
    }
  }
}