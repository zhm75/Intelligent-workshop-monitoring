<!-- 新建工单弹窗 -->
<script setup lang="ts">
import { ref } from 'vue'
import { NModal, NForm, NFormItem, NInput, NInputNumber, NDatePicker, useMessage } from 'naive-ui'
import { useWorkOrderStore } from '@/stores/workOrder'

const props = defineProps<{ show: boolean }>()
const emit = defineEmits<{ (e: 'update:show', v: boolean): void; (e: 'success'): void }>()

const message = useMessage()
const workOrderStore = useWorkOrderStore()
const loading = ref(false)
const formRef = ref()

// 表单数据
const form = ref({
  productName: '',
  plannedQuantity: 100,
  plannedStartTime: null as number | null,
  plannedEndTime: null as number | null,
  remark: ''
})

// 表单验证规则
const rules = {
  productName: { required: true, message: '请输入产品名称', trigger: 'blur' },
  plannedQuantity: { required: true, type: 'number', min: 1, message: '请输入有效的计划数量', trigger: 'blur' }
}

// 提交表单
async function handleSubmit() {
  try {
    await formRef.value?.validate()
    loading.value = true
    await workOrderStore.createWorkOrder({
      productName: form.value.productName,
      plannedQuantity: form.value.plannedQuantity,
      plannedStartTime: form.value.plannedStartTime ? new Date(form.value.plannedStartTime).toISOString() : undefined,
      plannedEndTime: form.value.plannedEndTime ? new Date(form.value.plannedEndTime).toISOString() : undefined,
      remark: form.value.remark || undefined
    })
    message.success('工单创建成功')
    emit('update:show', false)
    emit('success')
    resetForm()
  } catch (e: any) {
    if (e?.message) message.error(e.message)
  } finally {
    loading.value = false
  }
}

// 重置表单
function resetForm() {
  form.value = { productName: '', plannedQuantity: 100, plannedStartTime: null, plannedEndTime: null, remark: '' }
}
</script>

<template>
  <NModal :show="show" title="新建工单" preset="dialog" positive-text="确定" negative-text="取消"
    :loading="loading" @positive-click="handleSubmit" @negative-click="emit('update:show', false)" @close="emit('update:show', false)">
    <NForm ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="80" class="mt-4">
      <NFormItem label="产品名称" path="productName">
        <NInput v-model:value="form.productName" placeholder="请输入产品名称" />
      </NFormItem>
      <NFormItem label="计划数量" path="plannedQuantity">
        <NInputNumber v-model:value="form.plannedQuantity" :min="1" class="w-full" />
      </NFormItem>
      <NFormItem label="计划开始">
        <NDatePicker v-model:value="form.plannedStartTime" type="datetime" clearable class="w-full" />
      </NFormItem>
      <NFormItem label="计划结束">
        <NDatePicker v-model:value="form.plannedEndTime" type="datetime" clearable class="w-full" />
      </NFormItem>
      <NFormItem label="备注">
        <NInput v-model:value="form.remark" type="textarea" placeholder="请输入备注（可选）" />
      </NFormItem>
    </NForm>
  </NModal>
</template>
