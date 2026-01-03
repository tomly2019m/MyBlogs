<template>
  <div>
    <div class="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
      <div class="card p-6">
        <div class="flex items-center gap-4">
          <div class="p-3 bg-blue-100 dark:bg-blue-900 rounded-lg">
            <ClientOnly>
              <Icon name="heroicons:document-text" class="w-6 h-6 text-blue-600 dark:text-blue-400" />
            </ClientOnly>
          </div>
          <div>
            <p class="text-sm text-gray-500">文章总数</p>
            <p class="text-2xl font-bold">{{ dashboard?.totalArticles || 0 }}</p>
          </div>
        </div>
      </div>

      <div class="card p-6">
        <div class="flex items-center gap-4">
          <div class="p-3 bg-green-100 dark:bg-green-900 rounded-lg">
            <ClientOnly>
              <Icon name="heroicons:check-circle" class="w-6 h-6 text-green-600 dark:text-green-400" />
            </ClientOnly>
          </div>
          <div>
            <p class="text-sm text-gray-500">已发布</p>
            <p class="text-2xl font-bold">{{ dashboard?.publishedArticles || 0 }}</p>
          </div>
        </div>
      </div>

      <div class="card p-6">
        <div class="flex items-center gap-4">
          <div class="p-3 bg-purple-100 dark:bg-purple-900 rounded-lg">
            <ClientOnly>
              <Icon name="heroicons:eye" class="w-6 h-6 text-purple-600 dark:text-purple-400" />
            </ClientOnly>
          </div>
          <div>
            <p class="text-sm text-gray-500">总浏览</p>
            <p class="text-2xl font-bold">{{ dashboard?.totalViews || 0 }}</p>
          </div>
        </div>
      </div>

      <div class="card p-6">
        <div class="flex items-center gap-4">
          <div class="p-3 bg-yellow-100 dark:bg-yellow-900 rounded-lg">
            <ClientOnly>
              <Icon name="heroicons:chat-bubble-left-right" class="w-6 h-6 text-yellow-600 dark:text-yellow-400" />
            </ClientOnly>
          </div>
          <div>
            <p class="text-sm text-gray-500">评论总数</p>
            <p class="text-2xl font-bold">{{ dashboard?.totalComments || 0 }}</p>
          </div>
        </div>
      </div>

      <div class="card p-6">
        <div class="flex items-center gap-4">
          <div class="p-3 bg-orange-100 dark:bg-orange-900 rounded-lg">
            <ClientOnly>
              <Icon name="heroicons:clock" class="w-6 h-6 text-orange-600 dark:text-orange-400" />
            </ClientOnly>
          </div>
          <div>
            <p class="text-sm text-gray-500">待审核评论</p>
            <p class="text-2xl font-bold">{{ dashboard?.pendingComments || 0 }}</p>
          </div>
        </div>
      </div>

      <div class="card p-6">
        <div class="flex items-center gap-4">
          <div class="p-3 bg-pink-100 dark:bg-pink-900 rounded-lg">
            <ClientOnly>
              <Icon name="heroicons:folder" class="w-6 h-6 text-pink-600 dark:text-pink-400" />
            </ClientOnly>
          </div>
          <div>
            <p class="text-sm text-gray-500">分类数量</p>
            <p class="text-2xl font-bold">{{ dashboard?.totalCategories || 0 }}</p>
          </div>
        </div>
      </div>
    </div>

    <div class="mt-8 card p-6">
      <h3 class="text-lg font-semibold mb-4">快捷操作</h3>
      <div class="flex gap-4">
        <NuxtLink to="/admin/articles/new" class="btn btn-primary">
          <ClientOnly>
            <Icon name="heroicons:plus" class="w-5 h-5 mr-2" />
          </ClientOnly>
          写文章
        </NuxtLink>
        <NuxtLink to="/admin/comments" class="btn btn-secondary">
          <ClientOnly>
            <Icon name="heroicons:chat-bubble-left-right" class="w-5 h-5 mr-2" />
          </ClientOnly>
          审核评论
        </NuxtLink>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { DashboardData } from '~/types'

definePageMeta({
  layout: 'admin',
  middleware: 'auth',
})

const api = useApi()
const dashboard = ref<DashboardData | null>(null)

onMounted(async () => {
  try {
    dashboard.value = await api.getDashboard()
  } catch (e) {
    console.error('Failed to load dashboard:', e)
  }
})
</script>
