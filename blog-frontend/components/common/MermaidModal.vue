<template>
  <Teleport to="body">
    <div 
      v-if="modelValue" 
      class="fixed inset-0 z-[100] flex items-center justify-center bg-black/90 backdrop-blur-sm select-none"
      @click.self="close"
    >
      <!-- 关闭按钮 -->
      <button 
        class="absolute top-4 right-4 text-white hover:text-gray-300 z-[101] p-2 bg-gray-800/50 hover:bg-gray-700 rounded-full transition-colors" 
        @click="close"
        title="关闭 (Esc)"
      >
        <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <line x1="18" y1="6" x2="6" y2="18"></line>
          <line x1="6" y1="6" x2="18" y2="18"></line>
        </svg>
      </button>

      <!-- 底部工具栏/提示 -->
      <div class="absolute bottom-6 left-1/2 -translate-x-1/2 flex items-center gap-4 px-6 py-2 bg-gray-800/80 backdrop-blur rounded-full text-white/90 text-sm z-[101]">
        <div class="flex items-center gap-2">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><path d="m16 16-4-4-4 4"/></svg>
          <span>滚轮缩放 {{ Math.round(scale * 100) }}%</span>
        </div>
        <div class="w-px h-4 bg-white/20"></div>
        <div class="flex items-center gap-2">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M5 9l4-4 4 4"/><path d="M5 15l4 4 4-4"/><path d="M9 5v14"/><path d="M15 9l4-4 4 4"/><path d="M15 15l4 4 4-4"/><path d="M19 5v14"/></svg>
          <span>拖拽移动</span>
        </div>
        <div class="w-px h-4 bg-white/20"></div>
        <button 
          @click="resetZoom" 
          class="hover:text-primary-400 transition-colors font-medium"
        >
          重置
        </button>
      </div>

      <!-- 内容区域 -->
      <div
        ref="containerRef"
        class="w-full h-full overflow-hidden cursor-move flex items-center justify-center p-8"
        @mousedown="startDrag"
        @wheel.prevent="handleWheel"
      >
        <div
          class="transition-transform duration-75 ease-out origin-center mermaid-modal-content"
          :style="{
            transform: `translate(${position.x}px, ${position.y}px) scale(${scale})`
          }"
          v-html="content"
          @click.stop
        ></div>
      </div>
    </div>
  </Teleport>
</template>

<script setup lang="ts">
const props = defineProps<{
  modelValue: boolean
  content: string
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
}>()

const scale = ref(1.5) // 初始缩放比例调大到 1.5
const position = ref({ x: 0, y: 0 })
const isDragging = ref(false)
const dragStart = ref({ x: 0, y: 0 })
const containerRef = ref<HTMLElement | null>(null)

// 关闭模态框
const close = () => {
  emit('update:modelValue', false)
  // 关闭后重置状态，稍微延迟一点让动画更自然
  setTimeout(resetZoom, 200)
}

// 重置缩放和位置
const resetZoom = () => {
  scale.value = 1
  position.value = { x: 0, y: 0 }
}

// 处理滚轮缩放
const handleWheel = (e: WheelEvent) => {
  const delta = e.deltaY > 0 ? 0.9 : 1.1
  const newScale = scale.value * delta
  
  // 限制缩放范围
  if (newScale >= 0.1 && newScale <= 10) {
    scale.value = newScale
  }
}

// 开始拖拽
const startDrag = (e: MouseEvent) => {
  isDragging.value = true
  dragStart.value = {
    x: e.clientX - position.value.x,
    y: e.clientY - position.value.y
  }
  
  window.addEventListener('mousemove', handleDrag)
  window.addEventListener('mouseup', stopDrag)
}

// 处理拖拽过程
const handleDrag = (e: MouseEvent) => {
  if (!isDragging.value) return
  
  position.value = {
    x: e.clientX - dragStart.value.x,
    y: e.clientY - dragStart.value.y
  }
}

// 停止拖拽
const stopDrag = () => {
  isDragging.value = false
  window.removeEventListener('mousemove', handleDrag)
  window.removeEventListener('mouseup', stopDrag)
}

// 监听键盘事件 (Esc 关闭)
const handleKeydown = (e: KeyboardEvent) => {
  if (e.key === 'Escape' && props.modelValue) {
    close()
  }
}

onMounted(() => {
  window.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleKeydown)
  window.removeEventListener('mousemove', handleDrag)
  window.removeEventListener('mouseup', stopDrag)
})
</script>

<style>
/* 确保传入的 SVG 能够适应，并强制给一个较大的最小宽度 */
.mermaid-modal-content svg {
  width: auto !important;
  height: auto !important;
  max-width: none !important;
  /* 使用 min-width 确保即使是小图在模态框中也足够大 (60% 视口宽度) */
  min-width: 60vw !important; 
}
</style>
