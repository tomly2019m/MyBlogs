<template>
  <div>
    <div class="flex justify-between items-center mb-6">
      <h2 class="text-xl font-semibold">文章管理</h2>
      <NuxtLink to="/admin/articles/new" class="btn btn-primary">
        <Icon name="heroicons:plus" class="w-5 h-5 mr-2" />
        新建文章
      </NuxtLink>
    </div>

    <div class="card overflow-hidden">
      <table class="w-full">
        <thead class="bg-gray-50 dark:bg-gray-700">
          <tr>
            <th class="px-4 py-3 text-left">标题</th>
            <th class="px-4 py-3 text-left">分类</th>
            <th class="px-4 py-3 text-left">状态</th>
            <th class="px-4 py-3 text-left">浏览</th>
            <th class="px-4 py-3 text-left">创建时间</th>
            <th class="px-4 py-3 text-left">操作</th>
          </tr>
        </thead>
        <tbody class="divide-y dark:divide-gray-700">
          <tr v-for="article in articles" :key="article.id" class="hover:bg-gray-50 dark:hover:bg-gray-700">
            <td class="px-4 py-3">
              <div class="flex items-center gap-2">
                <span v-if="article.isTop" class="text-primary-600 text-sm">[置顶]</span>
                {{ article.title }}
              </div>
            </td>
            <td class="px-4 py-3 text-gray-500">{{ article.categoryName || '-' }}</td>
            <td class="px-4 py-3">
              <span
                :class="[
                  'px-2 py-1 rounded text-xs',
                  article.status === 'PUBLISHED'
                    ? 'bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-200'
                    : 'bg-gray-100 text-gray-800 dark:bg-gray-700 dark:text-gray-200'
                ]"
              >
                {{ article.status === 'PUBLISHED' ? '已发布' : '草稿' }}
              </span>
            </td>
            <td class="px-4 py-3 text-gray-500">{{ article.viewCount }}</td>
            <td class="px-4 py-3 text-gray-500">{{ formatDate(article.createdAt) }}</td>
            <td class="px-4 py-3">
              <div class="flex gap-2">
                <NuxtLink
                  :to="`/admin/articles/${article.id}`"
                  class="text-primary-600 hover:underline text-sm"
                >
                  编辑
                </NuxtLink>
                <button
                  @click="handleDelete(article.id)"
                  class="text-red-600 hover:underline text-sm"
                >
                  删除
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-if="!articles.length" class="p-8 text-center text-gray-500">
        暂无文章
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { Article } from '~/types'

definePageMeta({
  layout: 'admin',
  middleware: 'auth',
})

const api = useApi()
const articles = ref<Article[]>([])

const loadArticles = async () => {
  try {
    const data = await api.getAdminArticles()
    articles.value = data?.content || []
  } catch (e) {
    console.error('Failed to load articles:', e)
  }
}

onMounted(loadArticles)

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('zh-CN')
}

const handleDelete = async (id: string) => {
  if (!confirm('确定删除该文章吗？')) return

  try {
    await api.deleteArticle(id)
    loadArticles()
  } catch (e: any) {
    alert(e.message)
  }
}
</script>
