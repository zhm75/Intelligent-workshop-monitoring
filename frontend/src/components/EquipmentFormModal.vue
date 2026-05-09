<!-- 设备表单弹窗：新增/编辑设备 -->
<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { NModal, NForm, NFormItem, NInput, NSelect, useMessage } from 'naive-ui'
import type { Equipment, EquipmentType } from '@/types'
import { equipmentApi } from '@/api/equipment'

const props = defineProps<{ show: boolean; equipment?: Equipment | null }>()
const emit = defineEmits<{ (e: 'update:show', v: boolean): void; (e: 'success'): void }>()

const message = useMessage()
const loading = ref(false)
const formRef = ref()
const form = ref({ code: '', name: '', type: 'CNC_MACHINE' as EquipmentType, location: '' })

// 设备类型选项（从本地存储读取，包含自定义类型）
const typeOptions = ref<{ label: string; value: string }[]>([])

// 加载设备类型选项
function loadTypeOptions() {
  // 默认类型
  const defaultTypes = [
    { label: '数控机床', value: 'CNC_MACHINE' },
    { label: '装配线', value: 'ASSEMBLY_LINE' },
    { label: '焊接机器人', value: 'WELDING_ROBOT' },
    { label: '包装机', value: 'PACKAGING_MACHINE' }
  ]
  
  // 从本地存储读取自定义配置
  const savedConfig = localStorage.getItem('equipmentTypeConfig')
  const config: Record<string, { name?: string }> = savedConfig ? JSON.parse(savedConfig) : {}
  
  // 合并默认类型（应用自定义名称）
  const options = defaultTypes.map(t => ({
    label: config[t.value]?.name || t.label,
    value: t.value
  }))
  
  // 添加自定义类型
  const defaultCodes = defaultTypes.map(t => t.value)
  Object.keys(config).forEach(code => {
    if (!defaultCodes.includes(code) && config[code].name) {
      options.push({
        label: config[code].name!,
        value: code
      })
    }
  })
  
  typeOptions.value = options
}

// 表单验证规则
const rules = {
  code: { required: true, message: '请输入设备编号', trigger: 'blur' },
  name: { required: true, message: '请输入设备名称', trigger: 'blur' },
  type: { required: true, message: '请选择设备类型', trigger: 'change' }
}

// 监听弹窗显示，刷新类型选项
watch(() => props.show, (show) => {
  if (show) {
    loadTypeOptions()
  }
})

// 监听设备数据变化，填充表单
watch(() => props.equipment, (eq) => {
  if (eq) {
    form.value = { code: eq.code, name: eq.name, type: eq.type, location: eq.location || '' }
  } else {
    form.value = { code: '', name: '', type: 'CNC_MACHINE', location: '' }
  }
}, { immediate: true })

// 提交表单
async function handleSubmit() {
  try {
    await formRef.value?.validate()
    loading.value = true
    if (props.equipment) {
      await equipmentApi.update(props.equipment.id, { name: form.value.name, location: form.value.location })
    } else {
      await equipmentApi.create(form.value)
    }
    message.success(props.equipment ? '更新成功' : '创建成功')
    emit('update:show', false)
    emit('success')
  } catch (e: any) {
    if (e?.message) message.error(e.message)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadTypeOptions()
})
</script>

<template>
  <NModal :show="show" :title="equipment ? '编辑设备' : '新增设备'" preset="dialog" positive-text="确定" negative-text="取消"
    :loading="loading" @positive-click="handleSubmit" @negative-click="emit('update:show', false)" @close="emit('update:show', false)">
    <NForm ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="80" class="mt-4">
      <NFormItem label="设备编号" path="code">
        <NInput v-model:value="form.code" :disabled="!!equipment" placeholder="请输入设备编号" />
      </NFormItem>
      <NFormItem label="设备名称" path="name">
        <NInput v-model:value="form.name" placeholder="请输入设备名称" />
      </NFormItem>
      <NFormItem label="设备类型" path="type">
        <NSelect v-model:value="form.type" :options="typeOptions" :disabled="!!equipment" />
      </NFormItem>
      <NFormItem label="位置">
        <NInput v-model:value="form.location" placeholder="请输入设备位置" />
      </NFormItem>
    </NForm>
  </NModal>
</template>
