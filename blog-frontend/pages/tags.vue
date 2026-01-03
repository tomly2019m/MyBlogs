<template>
  <div class="max-w-6xl mx-auto px-4 py-8">
    <h1 class="text-3xl font-bold mb-8">标签</h1>

    <div class="flex flex-wrap gap-3">
      <NuxtLink
        v-for="tag in tags"
        :key="tag"
        :to="`/tag/${tag}`"
        class="px-4 py-2 bg-gray-100 dark:bg-gray-800 rounded-full hover:bg-primary-100 dark:hover:bg-primary-900 transition-colors"
      >
        #{{ tag }}
      </NuxtLink>
    </div>

    <div v-if="!tags?.length" class="text-center py-12 text-gray-500">
      暂无标签
    </div>
  </div>
</template>

<script setup lang="ts">
const api = useApi()

const { data: tags } = await useAsyncData('tags', () => api.getTags())

useSeoMeta({
  title: '标签 - 我的博客',
})
</script>
