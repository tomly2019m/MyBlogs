<template>
  <div class="max-w-6xl mx-auto px-4 py-8">
    <h1 class="text-3xl font-bold mb-8">分类</h1>

    <div class="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
      <NuxtLink
        v-for="category in categories"
        :key="category.id"
        :to="`/category/${category.slug}`"
        class="card p-6 hover:shadow-md transition-shadow"
      >
        <h2 class="text-xl font-semibold mb-2">{{ category.name }}</h2>
        <p v-if="category.description" class="text-gray-600 dark:text-gray-400 text-sm">
          {{ category.description }}
        </p>
      </NuxtLink>
    </div>

    <div v-if="!categories?.length" class="text-center py-12 text-gray-500">
      暂无分类
    </div>
  </div>
</template>

<script setup lang="ts">
const api = useApi()

const { data: categories } = await useAsyncData('categories', () => api.getCategories())

useSeoMeta({
  title: '分类 - 我的博客',
})
</script>
