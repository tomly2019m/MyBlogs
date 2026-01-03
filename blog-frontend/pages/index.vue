<template>
  <div class="max-w-6xl mx-auto px-4 py-8">
    <!-- Hero Section -->
    <section class="text-center mb-12">
      <h1 class="text-4xl font-bold mb-4">欢迎来到我的博客</h1>
      <p class="text-gray-600 dark:text-gray-400 text-lg">
        记录技术成长与生活点滴
      </p>
    </section>

    <!-- Articles -->
    <section>
      <div class="grid gap-6 md:grid-cols-2">
        <ArticleCard
          v-for="article in articles"
          :key="article.id"
          :article="article"
        />
      </div>

      <!-- Pagination -->
      <div v-if="totalPages > 1" class="flex justify-center gap-2 mt-8">
        <button
          v-for="p in totalPages"
          :key="p"
          @click="page = p - 1"
          :class="[
            'px-4 py-2 rounded-lg transition-colors',
            page === p - 1
              ? 'bg-primary-600 text-white'
              : 'bg-gray-100 dark:bg-gray-800 hover:bg-gray-200 dark:hover:bg-gray-700'
          ]"
        >
          {{ p }}
        </button>
      </div>

      <!-- Loading -->
      <div v-if="pending" class="text-center py-12">
        <Icon name="heroicons:arrow-path" class="w-8 h-8 animate-spin" />
      </div>

      <!-- Empty -->
      <div v-else-if="articles.length === 0" class="text-center py-12 text-gray-500">
        暂无文章
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
const api = useApi()
const page = ref(0)
const pageSize = 10

const { data, pending } = await useAsyncData(
  () => api.getArticles(page.value, pageSize),
  { watch: [page] }
)

const articles = computed(() => data.value?.content || [])
const totalPages = computed(() => data.value?.totalPages || 0)

useSeoMeta({
  title: '首页 - 我的博客',
  description: '个人技术博客，记录技术成长与生活点滴',
})
</script>
