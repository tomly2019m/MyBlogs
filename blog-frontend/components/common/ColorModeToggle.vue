<template>
  <button
    @click="toggleColorMode"
    class="p-2 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors"
    :title="colorMode.value === 'dark' ? '切换到亮色模式' : '切换到暗色模式'"
  >
    <ClientOnly>
      <Icon
        :name="colorMode.value === 'dark' ? 'heroicons:sun' : 'heroicons:moon'"
        class="w-5 h-5"
      />
    </ClientOnly>
  </button>
</template>

<script setup lang="ts">
const colorMode = useColorMode()

const toggleColorMode = () => {
  colorMode.preference = colorMode.value === 'dark' ? 'light' : 'dark'
}
</script>
