<!-- 设备状态变更弹窗 -->
<script setup lang="ts">
import { ref, watch } from 'vue'
import { NModal, NForm, NFormItem, NSelect, NInput, useMessage } from 'naive-ui'
import type { Equipment, EquipmentStatus } from '@/types'
import { equipmentApi } from '@/api/equipment'

const props = defineProps<{ show: boolean; equipment: Equipment | null }>()
const emit = defineEmits<{ (e: 'update:show', v: boolean): void; (e: 'success'): void }>()

const message = useMessage()
const loading = ref(false)
const form = ref({ status: 'RUNNING' as EquipmentStatus, reason: '' })

// 状态选项
const statusOptions = [
  { label: '运行中', value: 'RUNNING' },
  { label: '空闲', value: 'IDLE' },
  { label: '故障', value: 'FAULT' },
  { label: '维护中', value: 'MAINTENANCE' }
]

// 监听设备变化，初始化表单
watch(() => props.equipment, (eq) => {
  if (eq) form.value = { status: eq.status, reason: '' }
})

// 提交状态变更
async function handleSubmit() {
  if (!props.equipment) return
  loading.value = true
  try {
    await equipmentApi.changeStatus(props.equipment.id, form.value)
    message.success('状态变更成功')
    emit('update:show', false)
    emit('success')
  } catch {
    // 错误已在请求拦截器中处理，这里不再重复提示
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <NModal :show="show" title="状态变更" preset="dialog" positive-text="确定" negative-text="取消"
    :loading="loading" @positive-click="handleSubmit" @negative-click="emit('update:show', false)" @close="emit('update:show', false)">
    <NForm :model="form" label-placement="left" label-width="80" class="mt-4">
      <NFormItem label="新状态">
        <NSelect v-model:value="form.status" :options="statusOptions" />
      </NFormItem>
      <NFormItem label="变更原因">
        <NInput v-model:value="form.reason" type="textarea" placeholder="请输入变更原因（可选）" />
      </NFormItem>
    </NForm>
  </NModal>
</template>
