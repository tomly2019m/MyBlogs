<template>
  <Teleport to="body">
    <div
      v-if="visible"
      ref="menuRef"
      class="fixed z-50 bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-lg shadow-lg py-1 min-w-[160px]"
      :style="{ left: `${position.x}px`, top: `${position.y}px` }"
    >
      <div class="px-3 py-2 text-xs text-gray-500 dark:text-gray-400 border-b border-gray-200 dark:border-gray-700">
        调整图片大小
      </div>
      <button
        v-for="option in sizeOptions"
        :key="option.value"
        class="w-full px-3 py-2 text-left text-sm hover:bg-gray-100 dark:hover:bg-gray-700 flex items-center gap-2"
        @click="selectSize(option.value)"
      >
        <Icon :name="option.icon" class="w-4 h-4" />
        {{ option.label }}
      </button>
    </div>
  </Teleport>
</template>

<script setup lang="ts">
const props = defineProps<{
  visible: boolean
  position: { x: number; y: number }
  imageElement: HTMLImageElement | null
}>()

const emit = defineEmits<{
  'close': []
  'resize': [width: number | null, imageElement: HTMLImageElement]
}>()

const menuRef = ref<HTMLElement | null>(null)

const sizeOptions = [
  { label: '小图 (300px)', value: 300, icon: 'heroicons:photo' },
  { label: '中图 (500px)', value: 500, icon: 'heroicons:photo' },
  { label: '大图 (800px)', value: 800, icon: 'heroicons:photo' },
  { label: '原始大小', value: null, icon: 'heroicons:arrows-pointing-out' },
]

const selectSize = (width: number | null) => {
  if (props.imageElement) {
    emit('resize', width, props.imageElement)
  }
  emit('close')
}

// 监听点击外部关闭菜单
const handleClickOutside = (e: MouseEvent) => {
  if (menuRef.value && !menuRef.value.contains(e.target as Node)) {
    emit('close')
  }
}

// 监听 Escape 键关闭菜单
const handleEscape = (e: KeyboardEvent) => {
  if (e.key === 'Escape') {
    emit('close')
  }
}

watch(() => props.visible, (newVal) => {
  if (newVal) {
    // 延迟添加事件监听，避免立即触发
    setTimeout(() => {
      document.addEventListener('click', handleClickOutside)
      document.addEventListener('keydown', handleEscape)
    }, 0)
  } else {
    document.removeEventListener('click', handleClickOutside)
    document.removeEventListener('keydown', handleEscape)
  }
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
  document.removeEventListener('keydown', handleEscape)
})
</script>
