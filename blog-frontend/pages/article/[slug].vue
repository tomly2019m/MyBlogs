<template>
  <div class="max-w-7xl mx-auto px-4 py-8">
    <!-- 阅读进度条 -->
    <ReadingProgress v-if="article" />

    <div class="flex gap-8">
      <!-- 左侧边栏目录 -->
      <aside
        v-if="article"
        :class="[
          'fixed left-0 top-16 h-[calc(100vh-4rem)] z-40 transition-transform duration-300 bg-white dark:bg-gray-900 border-r dark:border-gray-700 shadow-lg lg:shadow-none',
          showToc ? 'translate-x-0' : '-translate-x-full'
        ]"
      >
        <div class="w-64 h-full p-4 overflow-y-auto">
          <div class="flex justify-between items-center mb-4">
            <h3 class="text-lg font-semibold text-gray-900 dark:text-gray-100">
              <Icon name="heroicons:list-bullet" class="w-5 h-5 inline mr-2" />
              目录
            </h3>
            <button
              @click="showToc = false"
              class="p-1 hover:bg-gray-100 dark:hover:bg-gray-800 rounded"
            >
              <Icon name="heroicons:x-mark" class="w-5 h-5" />
            </button>
          </div>
          <TableOfContents :content="article.content" />
        </div>
      </aside>

      <!-- 目录切换按钮 -->
      <button
        v-if="article && !showToc"
        @click="showToc = true"
        class="fixed left-4 top-24 z-50 p-2 bg-white dark:bg-gray-800 border dark:border-gray-700 rounded-lg shadow-md hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors"
        title="显示目录"
      >
        <Icon name="heroicons:bars-3-bottom-left" class="w-5 h-5" />
      </button>

      <!-- 遮罩层（移动端） -->
      <div
        v-if="showToc"
        @click="showToc = false"
        class="fixed inset-0 bg-black/30 z-30 lg:hidden"
      />

      <!-- 主内容区 -->
      <div class="flex-1 min-w-0 max-w-4xl mx-auto">
        <article v-if="article">
          <!-- Header -->
          <header class="mb-8">
            <h1 class="text-3xl md:text-4xl font-bold mb-4">{{ article.title }}</h1>

            <div class="flex flex-wrap items-center gap-4 text-gray-500 dark:text-gray-400">
              <time>{{ formatDate(article.publishedAt) }}</time>
              <span v-if="article.categoryName" class="flex items-center gap-1">
                <Icon name="heroicons:folder" class="w-4 h-4" />
                {{ article.categoryName }}
              </span>
              <span class="flex items-center gap-1">
                <Icon name="heroicons:eye" class="w-4 h-4" />
                {{ article.viewCount }} 阅读
              </span>
            </div>

            <!-- Tags -->
            <div class="flex flex-wrap gap-2 mt-4">
              <NuxtLink
                v-for="tag in article.tags"
                :key="tag"
                :to="`/tag/${tag}`"
                class="px-3 py-1 bg-gray-100 dark:bg-gray-800 rounded-full text-sm hover:bg-primary-100 dark:hover:bg-primary-900 transition-colors"
              >
                #{{ tag }}
              </NuxtLink>
            </div>
          </header>

          <!-- Cover Image -->
          <img
            v-if="article.coverImage"
            :src="article.coverImage"
            :alt="article.title"
            class="w-full rounded-xl mb-8"
          />

          <!-- Content -->
          <ArticleContent :content="article.content" class="mb-12" />

          <!-- Comments -->
          <CommentSection :article-id="article.id" />
        </article>

        <!-- Loading -->
        <div v-else-if="pending" class="text-center py-12">
          <Icon name="heroicons:arrow-path" class="w-8 h-8 animate-spin" />
        </div>

        <!-- Not Found -->
        <div v-else class="text-center py-12">
          <h1 class="text-2xl font-bold mb-4">文章不存在</h1>
          <NuxtLink to="/" class="text-primary-600 hover:underline">返回首页</NuxtLink>
        </div>
      </div>
    </div>

    <!-- 回到顶部按钮 -->
    <BackToTop />
  </div>
</template>

<script setup lang="ts">
const route = useRoute()
const api = useApi()
const slug = route.params.slug as string

const showToc = ref(false)

const { data: article, pending } = await useAsyncData(
  `article-${slug}`,
  () => api.getArticleBySlug(slug),
  { getCachedData: () => undefined }
)

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

useSeoMeta({
  title: () => article.value ? `${article.value.title} - 我的博客` : '加载中...',
  description: () => article.value?.summary || '',
})
</script>
