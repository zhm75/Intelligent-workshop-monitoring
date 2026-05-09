<!-- 设备类型管理页面 - 只显示系统默认的设备类型 -->
<template>
  <div class="equipment-type-page">
    <!-- 页面标题 -->
    <div class="page-header fade-in">
      <div class="header-title">
        <h2>设备类型管理</h2>
        <span class="subtitle">查看系统中的设备类型配置</span>
      </div>
    </div>

    <!-- 类型列表 -->
    <div class="type-grid slide-up">
      <div v-for="item in typeList" :key="item.code" class="type-card">
        <div class="type-icon" :style="{ background: item.color + '20', color: item.color }">
          <component :is="getIcon(item.code)" />
        </div>
        <div class="type-info">
          <div class="type-name">{{ item.name }}</div>
          <div class="type-code">{{ item.code }}</div>
          <div class="type-desc">{{ item.description }}</div>
        </div>
        <div class="type-stats">
          <div class="stat-item">
            <span class="stat-value">{{ item.count }}</span>
            <span class="stat-label">设备数量</span>
          </div>
        </div>

      </div>
    </div>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import { useMessage } from 'naive-ui'
import { equipmentApi } from '@/api/equipment'

const message = useMessage()

// 设备类型数据结构
interface EquipmentTypeItem {
  code: string
  name: string
  description: string
  color: string
  count: number
}

const typeList = ref<EquipmentTypeItem[]>([])

// 图标组件 - 根据设备类型编码返回对应图标
function getIcon(code: string) {
  const icons: Record<string, any> = {
    CNC_MACHINE: () => h('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': '2' }, [
      h('rect', { x: '2', y: '6', width: '20', height: '12', rx: '2' }),
      h('path', { d: 'M6 10h.01M10 10h.01M14 10h4' })
    ]),
    ASSEMBLY_LINE: () => h('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': '2' }, [
      h('path', { d: 'M4 19h16M4 15h16M12 11V3M8 7l4-4 4 4' })
    ]),
    WELDING_ROBOT: () => h('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': '2' }, [
      h('circle', { cx: '12', cy: '8', r: '5' }),
      h('path', { d: 'M12 13v8M8 21h8' })
    ]),
    PACKAGING_MACHINE: () => h('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': '2' }, [
      h('path', { d: 'M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z' })
    ])
  }
  return icons[code] || icons.CNC_MACHINE
}

// 加载设备类型数据 - 只显示系统默认的4种类型
async function loadTypes() {
  try {
    // 清除旧的 localStorage 自定义配置
    localStorage.removeItem('equipmentTypeConfig')
    
    // 系统默认的4种设备类型（不使用紫色配色）
    const defaultTypes: EquipmentTypeItem[] = [
      { code: 'CNC_MACHINE', name: '数控机床', description: '用于精密加工的数控机床设备', color: '#007AFF', count: 0 },
      { code: 'ASSEMBLY_LINE', name: '装配线', description: '自动化装配生产线设备', color: '#10B981', count: 0 },
      { code: 'WELDING_ROBOT', name: '焊接机器人', description: '工业焊接机器人设备', color: '#F59E0B', count: 0 },
      { code: 'PACKAGING_MACHINE', name: '包装机', description: '自动包装机械设备', color: '#06B6D4', count: 0 }
    ]

    // 从API获取设备列表，统计各类型数量
    try {
      const equipments = await equipmentApi.getAll()
      const countMap: Record<string, number> = {}
      equipments.forEach(eq => {
        countMap[eq.type] = (countMap[eq.type] || 0) + 1
      })
      // 更新统计数据
      typeList.value = defaultTypes.map(t => ({
        ...t,
        count: countMap[t.code] || 0
      }))
    } catch {
      // API调用失败时，仍然显示类型（不含统计数据）
      typeList.value = defaultTypes
    }
  } catch (e) {
    message.error('加载设备类型失败')
  }
}

onMounted(() => {
  loadTypes()
})
</script>

<style scoped>
.equipment-type-page {
  min-height: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-6);
}

.header-title h2 {
  font-size: 1.25rem;
  font-weight: 600;
  color: #F1F5F9;
  margin: 0 0 4px 0;
}

.subtitle {
  font-size: 0.875rem;
  color: #64748B;
}

.btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn svg {
  width: 18px;
  height: 18px;
}

.btn--primary {
  background: linear-gradient(135deg, #007AFF, #0056CC);
  color: white;
  border: none;
}

.btn--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px #007AFF40;
}

.btn--secondary {
  background: #1E293B;
  color: #E2E8F0;
  border: 1px solid #334155;
}

.btn--secondary:hover {
  background: #334155;
}

/* 类型卡片网格 */
.type-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.type-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: linear-gradient(135deg, #1E293B 0%, #0F172A 100%);
  border: 1px solid #334155;
  border-radius: 12px;
  transition: all 0.2s;
}

.type-card:hover {
  border-color: #475569;
  transform: translateY(-2px);
  box-shadow: 0 8px 24px #00000040;
}

.type-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.type-icon svg {
  width: 28px;
  height: 28px;
}

.type-info {
  flex: 1;
  min-width: 0;
}

.type-name {
  font-size: 1rem;
  font-weight: 600;
  color: #F1F5F9;
  margin-bottom: 4px;
}

.type-code {
  font-size: 0.75rem;
  color: #007AFF;
  font-family: monospace;
  margin-bottom: 6px;
}

.type-desc {
  font-size: 0.8125rem;
  color: #64748B;
  line-height: 1.4;
}

.type-stats {
  text-align: center;
  padding: 0 16px;
  border-left: 1px solid #33415580;
}

.stat-value {
  display: block;
  font-size: 1.5rem;
  font-weight: 700;
  color: #F1F5F9;
}

.stat-label {
  font-size: 0.75rem;
  color: #64748B;
}

.type-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}


@media (max-width: 640px) {
  .type-grid {
    grid-template-columns: 1fr;
  }
  
  .type-card {
    flex-wrap: wrap;
  }
  
  .type-stats {
    border-left: none;
    border-top: 1px solid #33415880;
    padding: 12px 0 0 0;
    width: 100%;
    text-align: left;
  }
}
</style>
