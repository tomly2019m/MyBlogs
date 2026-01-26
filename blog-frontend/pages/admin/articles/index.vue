<template>
  <div>
    <div class="flex justify-between items-center mb-6">
      <h2 class="text-xl font-semibold">文章管理</h2>
      <div class="flex gap-2">
        <!-- 批量导出按钮 -->
        <button
          v-if="selectedIds.length > 0"
          @click="handleBatchExport"
          :disabled="exporting"
          class="btn btn-secondary"
        >
          <Icon name="heroicons:arrow-down-tray" class="w-5 h-5 mr-2" />
          {{ exporting ? '导出中...' : `导出选中 (${selectedIds.length})` }}
        </button>
        <NuxtLink to="/admin/articles/new" class="btn btn-primary">
          <Icon name="heroicons:plus" class="w-5 h-5 mr-2" />
          新建文章
        </NuxtLink>
      </div>
    </div>

    <!-- 搜索框 -->
    <div class="mb-4">
      <div class="relative max-w-md">
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索文章标题、内容、标签..."
          class="input pl-10"
          @keyup.enter="handleSearch"
        />
        <Icon
          name="heroicons:magnifying-glass"
          class="w-5 h-5 absolute left-3 top-1/2 -translate-y-1/2 text-gray-400"
        />
        <button
          v-if="searchKeyword"
          @click="clearSearch"
          class="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600"
        >
          <Icon name="heroicons:x-mark" class="w-5 h-5" />
        </button>
      </div>
      <div v-if="isSearching" class="mt-2 text-sm text-gray-500">
        搜索 "{{ currentKeyword }}" 的结果，共 {{ totalElements }} 篇
        <button @click="clearSearch" class="text-primary-600 hover:underline ml-2">清除搜索</button>
      </div>
    </div>

    <div class="card overflow-hidden">
      <table class="w-full">
        <thead class="bg-gray-50 dark:bg-gray-700">
          <tr>
            <!-- 全选复选框 -->
            <th class="px-4 py-3 w-10">
              <input
                type="checkbox"
                :checked="isAllSelected"
                :indeterminate="isIndeterminate"
                @change="toggleSelectAll"
                class="checkbox"
              />
            </th>
            <th class="px-4 py-3 text-left">标题</th>
            <th class="px-4 py-3 text-left">分类</th>
            <th class="px-4 py-3 text-left">状态</th>
            <th class="px-4 py-3 text-left">浏览</th>
            <th class="px-4 py-3 text-left">创建时间</th>
            <th class="px-4 py-3 text-left">操作</th>
          </tr>
        </thead>
        <tbody class="divide-y dark:divide-gray-700">
          <tr
            v-for="article in articles"
            :key="article.id"
            class="hover:bg-gray-50 dark:hover:bg-gray-700"
            :class="{ 'bg-primary-50 dark:bg-primary-900/20': selectedIds.includes(article.id) }"
          >
            <!-- 行复选框 -->
            <td class="px-4 py-3">
              <input
                type="checkbox"
                :checked="selectedIds.includes(article.id)"
                @change="toggleSelect(article.id)"
                class="checkbox"
              />
            </td>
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
                <!-- 单篇导出按钮 -->
                <button
                  @click="handleExport(article.id)"
                  class="text-blue-600 hover:underline text-sm"
                >
                  导出
                </button>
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

      <div v-if="!articles.length && !loading" class="p-8 text-center text-gray-500">
        暂无文章
      </div>

      <div v-if="loading" class="p-8 text-center text-gray-500">
        <Icon name="heroicons:arrow-path" class="w-6 h-6 animate-spin inline" />
        加载中...
      </div>
    </div>

    <!-- 分页 -->
    <div v-if="totalPages > 1" class="flex items-center justify-between mt-4">
      <div class="text-sm text-gray-500">
        共 {{ totalElements }} 篇文章，第 {{ currentPage + 1 }} / {{ totalPages }} 页
      </div>
      <div class="flex gap-2">
        <button
          @click="goToPage(0)"
          :disabled="currentPage === 0"
          class="btn btn-secondary btn-sm"
          title="首页"
        >
          <Icon name="heroicons:chevron-double-left" class="w-4 h-4" />
        </button>
        <button
          @click="goToPage(currentPage - 1)"
          :disabled="currentPage === 0"
          class="btn btn-secondary btn-sm"
          title="上一页"
        >
          <Icon name="heroicons:chevron-left" class="w-4 h-4" />
        </button>

        <!-- 页码按钮 -->
        <template v-for="page in visiblePages" :key="page">
          <span v-if="page === '...'" class="px-2 py-1 text-gray-400">...</span>
          <button
            v-else
            @click="goToPage(page as number)"
            :class="[
              'btn btn-sm min-w-[36px]',
              currentPage === page ? 'btn-primary' : 'btn-secondary'
            ]"
          >
            {{ (page as number) + 1 }}
          </button>
        </template>

        <button
          @click="goToPage(currentPage + 1)"
          :disabled="currentPage >= totalPages - 1"
          class="btn btn-secondary btn-sm"
          title="下一页"
        >
          <Icon name="heroicons:chevron-right" class="w-4 h-4" />
        </button>
        <button
          @click="goToPage(totalPages - 1)"
          :disabled="currentPage >= totalPages - 1"
          class="btn btn-secondary btn-sm"
          title="末页"
        >
          <Icon name="heroicons:chevron-double-right" class="w-4 h-4" />
        </button>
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
const selectedIds = ref<string[]>([])
const exporting = ref(false)
const loading = ref(false)

// 搜索状态
const searchKeyword = ref('')
const currentKeyword = ref('')
const isSearching = computed(() => !!currentKeyword.value)

// 分页状态
const currentPage = ref(0)
const pageSize = ref(10)
const totalElements = ref(0)
const totalPages = ref(0)

// 计算可见的页码
const visiblePages = computed(() => {
  const pages: (number | string)[] = []
  const total = totalPages.value
  const current = currentPage.value

  if (total <= 7) {
    // 总页数较少，显示全部
    for (let i = 0; i < total; i++) {
      pages.push(i)
    }
  } else {
    // 总是显示第一页
    pages.push(0)

    if (current > 3) {
      pages.push('...')
    }

    // 显示当前页附近的页码
    const start = Math.max(1, current - 1)
    const end = Math.min(total - 2, current + 1)
    for (let i = start; i <= end; i++) {
      pages.push(i)
    }

    if (current < total - 4) {
      pages.push('...')
    }

    // 总是显示最后一页
    pages.push(total - 1)
  }

  return pages
})

// 计算属性：是否全选
const isAllSelected = computed(() => {
  return articles.value.length > 0 && selectedIds.value.length === articles.value.length
})

// 计算属性：是否部分选中
const isIndeterminate = computed(() => {
  return selectedIds.value.length > 0 && selectedIds.value.length < articles.value.length
})

const loadArticles = async (page = 0, keyword?: string) => {
  loading.value = true
  try {
    const data = await api.getAdminArticles(page, pageSize.value, keyword)
    articles.value = data?.content || []
    totalElements.value = data?.totalElements || 0
    totalPages.value = data?.totalPages || 0
    currentPage.value = data?.number || 0
    // 重置选择状态
    selectedIds.value = []
  } catch (e) {
    console.error('Failed to load articles:', e)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  const keyword = searchKeyword.value.trim()
  currentKeyword.value = keyword
  loadArticles(0, keyword || undefined)
}

// 清除搜索
const clearSearch = () => {
  searchKeyword.value = ''
  currentKeyword.value = ''
  loadArticles(0)
}

const goToPage = (page: number) => {
  if (page >= 0 && page < totalPages.value) {
    loadArticles(page, currentKeyword.value || undefined)
  }
}

onMounted(() => loadArticles(0))

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('zh-CN')
}

// 切换单行选择
const toggleSelect = (id: string) => {
  const index = selectedIds.value.indexOf(id)
  if (index > -1) {
    selectedIds.value.splice(index, 1)
  } else {
    selectedIds.value.push(id)
  }
}

// 切换全选
const toggleSelectAll = () => {
  if (isAllSelected.value) {
    selectedIds.value = []
  } else {
    selectedIds.value = articles.value.map(a => a.id)
  }
}

// 单篇文章导出
const handleExport = async (id: string) => {
  try {
    await api.exportArticle(id)
  } catch (e: any) {
    alert(e.message)
  }
}

// 批量导出
const handleBatchExport = async () => {
  if (selectedIds.value.length === 0) {
    alert('请选择要导出的文章')
    return
  }

  exporting.value = true
  try {
    await api.exportArticlesBatch(selectedIds.value)
    // 导出成功后清空选择
    selectedIds.value = []
  } catch (e: any) {
    alert(e.message)
  } finally {
    exporting.value = false
  }
}

const handleDelete = async (id: string) => {
  if (!confirm('确定删除该文章吗？')) return

  try {
    await api.deleteArticle(id)
    // 删除后重新加载当前页，保持搜索状态
    loadArticles(currentPage.value, currentKeyword.value || undefined)
  } catch (e: any) {
    alert(e.message)
  }
}
</script>

<style scoped>
.checkbox {
  @apply w-4 h-4 rounded border-gray-300 text-primary-600 focus:ring-primary-500;
}
</style>
