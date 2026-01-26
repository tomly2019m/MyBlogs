<template>
  <div
    class="fixed top-0 left-0 w-full h-1 z-50 bg-gray-200 dark:bg-gray-700"
  >
    <div
      class="h-full bg-gradient-to-r from-primary-500 to-primary-600 transition-all duration-150 ease-out"
      :style="{ width: `${progress}%` }"
    />
  </div>
</template>

<script setup lang="ts">
const progress = ref(0)

const updateProgress = () => {
  const scrollTop = window.scrollY
  const docHeight = document.documentElement.scrollHeight - window.innerHeight

  if (docHeight <= 0) {
    progress.value = 100
    return
  }

  progress.value = Math.min(100, Math.max(0, (scrollTop / docHeight) * 100))
}

onMounted(() => {
  window.addEventListener('scroll', updateProgress, { passive: true })
  updateProgress()
})

onUnmounted(() => {
  window.removeEventListener('scroll', updateProgress)
})
</script>
