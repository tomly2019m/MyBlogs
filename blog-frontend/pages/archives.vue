<template>
  <div class="max-w-6xl mx-auto px-4 py-8">
    <h1 class="text-3xl font-bold mb-8">文章归档</h1>

    <div v-if="Object.keys(archives).length" class="space-y-8">
      <section v-for="(articles, month) in archives" :key="month">
        <h2 class="text-xl font-semibold mb-4 flex items-center gap-2">
          <Icon name="heroicons:calendar" class="w-5 h-5" />
          {{ month }}
          <span class="text-gray-500 text-sm font-normal">({{ articles.length }}篇)</span>
        </h2>

        <ul class="space-y-3 pl-4 border-l-2 border-gray-200 dark:border-gray-700">
          <li v-for="article in articles" :key="article.id">
            <NuxtLink
              :to="`/article/${article.slug}`"
              class="flex items-center gap-3 group"
            >
              <time class="text-sm text-gray-500 w-28 flex-shrink-0">
                {{ formatDate(article.publishedAt) }}
              </time>
              <span class="group-hover:text-primary-600 dark:group-hover:text-primary-400 transition-colors">
                {{ article.title }}
              </span>
            </NuxtLink>
          </li>
        </ul>
      </section>
    </div>

    <div v-else class="text-center py-12 text-gray-500">
      暂无文章
    </div>
  </div>
</template>

<script setup lang="ts">
const api = useApi()

const { data: archives } = await useAsyncData('archives', () => api.getArchives())

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hour = String(date.getHours()).padStart(2, '0')
  const minute = String(date.getMinutes()).padStart(2, '0')
  return `${month}-${day} ${hour}:${minute}`
}

useSeoMeta({
  title: '归档 - 我的博客',
})
</script>
