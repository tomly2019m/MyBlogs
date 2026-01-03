<template>
  <div class="max-w-6xl mx-auto px-4 py-8">
    <h1 class="text-3xl font-bold mb-2">{{ category?.name }}</h1>
    <p v-if="category?.description" class="text-gray-600 dark:text-gray-400 mb-8">
      {{ category.description }}
    </p>

    <div class="grid gap-6 md:grid-cols-2">
      <ArticleCard
        v-for="article in articles"
        :key="article.id"
        :article="article"
      />
    </div>

    <div v-if="!articles.length" class="text-center py-12 text-gray-500">
      该分类下暂无文章
    </div>
  </div>
</template>

<script setup lang="ts">
const route = useRoute()
const api = useApi()
const slug = route.params.slug as string

const { data: category } = await useAsyncData(`category-${slug}`, () => api.getCategoryBySlug(slug))
const { data: articlesData } = await useAsyncData(`category-articles-${slug}`, () => api.getArticlesByCategory(slug))

const articles = computed(() => articlesData.value?.content || [])

useSeoMeta({
  title: () => category.value ? `${category.value.name} - 我的博客` : '分类',
})
</script>
