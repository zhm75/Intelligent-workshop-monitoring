<!-- 工单派工弹窗 -->
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { NModal, NForm, NFormItem, NSelect, useMessage } from 'naive-ui'
import { useWorkOrderStore } from '@/stores/workOrder'
import { useEquipmentStore } from '@/stores/equipment'
import { authApi } from '@/api/auth'
import type { User } from '@/types'

const props = defineProps<{ show: boolean; workOrderId: number | null }>()
const emit = defineEmits<{ (e: 'update:show', v: boolean): void; (e: 'success'): void }>()

const message = useMessage()
const workOrderStore = useWorkOrderStore()
const equipmentStore = useEquipmentStore()
const loading = ref(false)
const operators = ref<User[]>([])
const form = ref({ equipmentId: null as number | null, operatorId: null as number | null })

// 表单验证规则
const rules = {
  equipmentId: { required: true, type: 'number', message: '请选择设备', trigger: 'change' },
  operatorId: { required: true, type: 'number', message: '请选择操作员', trigger: 'change' }
}

// 下拉选项
const equipmentOptions = ref<{ label: string; value: number }[]>([])
const operatorOptions = ref<{ label: string; value: number }[]>([])

// 加载设备和操作员数据
async function loadData() {
  await equipmentStore.fetchList()
  equipmentOptions.value = equipmentStore.list
    .filter(e => e.status === 'IDLE' || e.status === 'RUNNING')
    .map(e => ({ label: `${e.name} (${e.code})`, value: e.id }))
  
  try {
    operators.value = await authApi.getOperators()
    operatorOptions.value = operators.value.map(u => ({ label: u.realName, value: u.id }))
  } catch { /* ignore */ }
}

// 提交派工
async function handleSubmit() {
  if (!props.workOrderId || !form.value.equipmentId || !form.value.operatorId) return
  loading.value = true
  try {
    await workOrderStore.dispatchWorkOrder(props.workOrderId, {
      equipmentId: form.value.equipmentId,
      operatorId: form.value.operatorId
    })
    message.success('派工成功')
    emit('update:show', false)
    emit('success')
    form.value = { equipmentId: null, operatorId: null }
  } catch {
    // 错误已在请求拦截器中处理
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <NModal :show="show" title="工单派工" preset="dialog" positive-text="确定" negative-text="取消"
    :loading="loading" @positive-click="handleSubmit" @negative-click="emit('update:show', false)" @close="emit('update:show', false)">
    <NForm :model="form" :rules="rules" label-placement="left" label-width="80" class="mt-4">
      <NFormItem label="选择设备" path="equipmentId">
        <NSelect v-model:value="form.equipmentId" :options="equipmentOptions" placeholder="请选择设备" filterable />
      </NFormItem>
      <NFormItem label="操作员" path="operatorId">
        <NSelect v-model:value="form.operatorId" :options="operatorOptions" placeholder="请选择操作员" filterable />
      </NFormItem>
    </NForm>
  </NModal>
</template>
