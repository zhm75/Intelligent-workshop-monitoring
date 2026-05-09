<!-- 完成工单弹窗 -->
<script setup lang="ts">
import { ref } from 'vue'
import { NModal, NForm, NFormItem, NInputNumber, useMessage } from 'naive-ui'
import { useWorkOrderStore } from '@/stores/workOrder'

const props = defineProps<{ show: boolean; workOrderId: number | null }>()
const emit = defineEmits<{ (e: 'update:show', v: boolean): void; (e: 'success'): void }>()

const message = useMessage()
const workOrderStore = useWorkOrderStore()
const loading = ref(false)
const actualQuantity = ref(0)

// 提交完成
async function handleSubmit() {
  if (!props.workOrderId || actualQuantity.value < 0) return
  loading.value = true
  try {
    await workOrderStore.completeWorkOrder(props.workOrderId, { actualQuantity: actualQuantity.value })
    message.success('工单已完成')
    emit('update:show', false)
    emit('success')
    actualQuantity.value = 0
  } catch {
    // 错误已在请求拦截器中处理
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <NModal :show="show" title="完成工单" preset="dialog" positive-text="确认完成" negative-text="取消"
    :loading="loading" @positive-click="handleSubmit" @negative-click="emit('update:show', false)" @close="emit('update:show', false)">
    <NForm label-placement="left" label-width="80" class="mt-4">
      <NFormItem label="实际产量">
        <NInputNumber v-model:value="actualQuantity" :min="0" class="w-full" placeholder="请输入实际产量" />
      </NFormItem>
    </NForm>
  </NModal>
</template>
