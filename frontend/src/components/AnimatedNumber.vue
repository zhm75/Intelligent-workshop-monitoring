<template>
  <span class="animated-number">{{ displayValue }}</span>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'

interface Props {
  value: number
  duration?: number
  decimals?: number
}

const props = withDefaults(defineProps<Props>(), {
  duration: 1000,
  decimals: 0
})

const displayValue = ref(0)

const animateNumber = (from: number, to: number) => {
  const startTime = Date.now()
  const difference = to - from
  
  const animate = () => {
    const elapsed = Date.now() - startTime
    const progress = Math.min(elapsed / props.duration, 1)
    
    // 使用缓动函数
    const easeOutQuart = 1 - Math.pow(1 - progress, 4)
    const current = from + difference * easeOutQuart
    
    displayValue.value = Number(current.toFixed(props.decimals))
    
    if (progress < 1) {
      requestAnimationFrame(animate)
    }
  }
  
  animate()
}

watch(() => props.value, (newValue, oldValue) => {
  animateNumber(oldValue || 0, newValue)
}, { immediate: true })

onMounted(() => {
  animateNumber(0, props.value)
})
</script>

<style scoped>
.animated-number {
  font-variant-numeric: tabular-nums;
}
</style>