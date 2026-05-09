// 设备状态管理
import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Equipment, EquipmentStatus, EquipmentType } from '@/types'
import { equipmentApi } from '@/api/equipment'

export const useEquipmentStore = defineStore('equipment', () => {
  const list = ref<Equipment[]>([])   // 设备列表
  const loading = ref(false)          // 加载状态

  // 获取设备列表
  async function fetchList(status?: EquipmentStatus) {
    loading.value = true
    try {
      list.value = await equipmentApi.getAll(status)
    } finally {
      loading.value = false
    }
  }

  // 创建设备
  async function createEquipment(data: { code: string; name: string; type: EquipmentType; location?: string }) {
    const equipment = await equipmentApi.create(data)
    list.value.push(equipment)
    return equipment
  }

  // 更新设备
  async function updateEquipment(id: number, data: { name?: string; location?: string; status?: EquipmentStatus }) {
    const equipment = await equipmentApi.update(id, data)
    const index = list.value.findIndex(e => e.id === id)
    if (index !== -1) list.value[index] = equipment
    return equipment
  }

  // 删除设备
  async function deleteEquipment(id: number) {
    await equipmentApi.delete(id)
    list.value = list.value.filter(e => e.id !== id)
  }

  return { list, loading, fetchList, createEquipment, updateEquipment, deleteEquipment }
})
