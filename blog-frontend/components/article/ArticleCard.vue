<template>
  <article class="card overflow-hidden hover:shadow-md transition-shadow">
    <NuxtLink :to="`/article/${article.slug}`">
      <!-- Cover Image -->
      <div v-if="article.coverImage" class="aspect-video overflow-hidden">
        <img
          :src="article.coverImage"
          :alt="article.title"
          class="w-full h-full object-cover hover:scale-105 transition-transform duration-300"
        />
      </div>

      <div class="p-5">
        <!-- Meta -->
        <div class="flex items-center gap-3 text-sm text-gray-500 dark:text-gray-400 mb-3">
          <span v-if="article.isTop" class="text-primary-600 dark:text-primary-400 font-medium">
            置顶
          </span>
          <time>{{ formatDate(article.publishedAt) }}</time>
          <span v-if="article.categoryName">{{ article.categoryName }}</span>
        </div>

        <!-- Title -->
        <h2 class="text-xl font-semibold mb-2 line-clamp-2 hover:text-primary-600 dark:hover:text-primary-400">
          {{ article.title }}
        </h2>

        <!-- Summary -->
        <p class="text-gray-600 dark:text-gray-400 line-clamp-3 mb-4">
          {{ article.summary }}
        </p>

        <!-- Tags -->
        <div class="flex flex-wrap gap-2">
          <span
            v-for="tag in article.tags"
            :key="tag"
            class="px-2 py-1 bg-gray-100 dark:bg-gray-700 text-sm rounded"
          >
            #{{ tag }}
          </span>
        </div>

        <!-- Stats -->
        <div class="flex items-center gap-4 mt-4 text-sm text-gray-500 dark:text-gray-400">
          <span class="flex items-center gap-1">
            <ClientOnly>
              <Icon name="heroicons:eye" class="w-4 h-4" />
            </ClientOnly>
            {{ article.viewCount }}
          </span>
          <span class="flex items-center gap-1">
            <ClientOnly>
              <Icon name="heroicons:heart" class="w-4 h-4" />
            </ClientOnly>
            {{ article.likeCount }}
          </span>
        </div>
      </div>
    </NuxtLink>
  </article>
</template>

<script setup lang="ts">
import type { Article } from '~/types'

defineProps<{
  article: Article
}>()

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
</script>
