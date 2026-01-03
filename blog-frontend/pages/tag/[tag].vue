<template>
  <div class="max-w-6xl mx-auto px-4 py-8">
    <h1 class="text-3xl font-bold mb-8">
      标签: #{{ tag }}
    </h1>

    <div class="grid gap-6 md:grid-cols-2">
      <ArticleCard
        v-for="article in articles"
        :key="article.id"
        :article="article"
      />
    </div>

    <div v-if="!articles.length" class="text-center py-12 text-gray-500">
      该标签下暂无文章
    </div>
  </div>
</template>

<script setup lang="ts">
const route = useRoute()
const api = useApi()
const tag = route.params.tag as string

const { data: articlesData } = await useAsyncData(`tag-articles-${tag}`, () => api.getArticlesByTag(tag))

const articles = computed(() => articlesData.value?.content || [])

useSeoMeta({
  title: `#${tag} - 我的博客`,
})
</script>
