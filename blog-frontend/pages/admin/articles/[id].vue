<template>
  <div>
    <div class="flex justify-between items-center mb-6">
      <h2 class="text-xl font-semibold">{{ isEdit ? '编辑文章' : '新建文章' }}</h2>
      <div class="flex items-center gap-4">
        <span v-if="hasDraft && !isEdit" class="text-sm text-amber-600 dark:text-amber-400">
          有未保存的草稿
        </span>
        <NuxtLink to="/admin/articles" class="btn btn-secondary">
          返回列表
        </NuxtLink>
      </div>
    </div>

    <!-- 草稿确认对话框 -->
    <Teleport to="body">
      <div v-if="showDraftDialog" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
        <div class="bg-white dark:bg-gray-800 rounded-lg p-6 max-w-md w-full mx-4 shadow-xl">
          <h3 class="text-lg font-semibold mb-2">{{ draftDialogMode === 'save' ? '保存草稿' : '发现草稿' }}</h3>
          <p class="text-gray-600 dark:text-gray-400 mb-2">
            {{ draftDialogMode === 'save'
              ? '您有未保存的更改，是否保存为草稿？'
              : '检测到之前未保存的草稿，是否加载？' }}
          </p>
          <!-- 草稿详情 -->
          <div v-if="draftDialogMode === 'load' && draftInfo" class="mb-4 p-3 bg-gray-100 dark:bg-gray-700 rounded-lg text-sm">
            <p v-if="draftInfo.title" class="font-medium truncate">{{ draftInfo.title }}</p>
            <p v-else class="text-gray-500">（无标题）</p>
            <p class="text-gray-500 text-xs mt-1">保存于 {{ formatDraftTime(draftInfo.savedAt) }}</p>
          </div>
          <div class="flex justify-end gap-3">
            <button
              v-if="draftDialogMode === 'save'"
              type="button"
              @click="handleDraftDialogDismiss"
              class="btn btn-ghost"
            >
              取消
            </button>
            <button
              type="button"
              @click="handleDraftDialogCancel"
              class="btn btn-secondary"
            >
              {{ draftDialogMode === 'save' ? '不保存' : '忽略草稿' }}
            </button>
            <button
              type="button"
              @click="handleDraftDialogConfirm"
              class="btn btn-primary"
            >
              {{ draftDialogMode === 'save' ? '保存草稿' : '加载草稿' }}
            </button>
          </div>
        </div>
      </div>
    </Teleport>

    <form @submit.prevent="handleSubmit" class="space-y-6">
      <div class="grid gap-6 lg:grid-cols-3">
        <!-- Main Content -->
        <div class="lg:col-span-2 space-y-6">
          <div class="card p-6">
            <div class="space-y-4">
              <div>
                <label class="block text-sm font-medium mb-1">标题</label>
                <input
                  v-model="form.title"
                  type="text"
                  required
                  class="input"
                  placeholder="请输入文章标题"
                />
              </div>

              <div>
                <label class="block text-sm font-medium mb-1">别名 (URL Slug)</label>
                <input
                  v-model="form.slug"
                  type="text"
                  class="input"
                  placeholder="留空自动生成"
                />
              </div>

              <div>
                <ClientOnly>
                  <MarkdownEditor v-model="form.content" :rows="20" />
                  <template #fallback>
                    <div>
                      <label class="block text-sm font-medium mb-1">内容 (Markdown)</label>
                      <div class="input bg-gray-100 dark:bg-gray-700 animate-pulse h-[500px]"></div>
                    </div>
                  </template>
                </ClientOnly>
              </div>

              <div>
                <label class="block text-sm font-medium mb-1">摘要</label>
                <textarea
                  v-model="form.summary"
                  rows="3"
                  class="input"
                  placeholder="文章摘要（可选）"
                />
              </div>
            </div>
          </div>
        </div>

        <!-- Sidebar -->
        <div class="space-y-6">
          <div class="card p-6">
            <h3 class="font-medium mb-4">发布设置</h3>

            <div class="space-y-4">
              <div>
                <label class="block text-sm font-medium mb-1">状态</label>
                <select v-model="form.status" class="input">
                  <option value="DRAFT">草稿</option>
                  <option value="PUBLISHED">发布</option>
                </select>
              </div>

              <div>
                <label class="block text-sm font-medium mb-1">分类</label>
                <select v-model="form.categoryId" class="input">
                  <option value="">无分类</option>
                  <option v-for="cat in categories" :key="cat.id" :value="cat.id">
                    {{ cat.name }}
                  </option>
                </select>
              </div>

              <div>
                <label class="block text-sm font-medium mb-1">标签</label>
                <ClientOnly>
                  <TagInput
                    v-model="form.tags"
                    :suggestions="allTags"
                    placeholder="输入标签后按回车添加"
                  />
                  <template #fallback>
                    <div class="input bg-gray-100 dark:bg-gray-700 animate-pulse h-10"></div>
                  </template>
                </ClientOnly>
              </div>

              <div>
                <label class="block text-sm font-medium mb-1">封面图片</label>
                <input
                  v-model="form.coverImage"
                  type="url"
                  class="input"
                  placeholder="https://example.com/image.jpg"
                />
              </div>

              <div class="flex items-center gap-2">
                <input
                  v-model="form.isTop"
                  type="checkbox"
                  id="isTop"
                  class="rounded"
                />
                <label for="isTop" class="text-sm">置顶文章</label>
              </div>
            </div>
          </div>

          <button
            type="submit"
            class="btn btn-primary w-full"
            :disabled="submitting"
          >
            {{ submitting ? '保存中...' : (isEdit ? '更新文章' : '发布文章') }}
          </button>
        </div>
      </div>
    </form>
  </div>
</template>

<script setup lang="ts">
import type { Article, Category } from '~/types'

definePageMeta({
  layout: 'admin',
  middleware: 'auth',
})

const route = useRoute()
const router = useRouter()
const api = useApi()

const articleId = route.params.id as string
const isEdit = computed(() => articleId && articleId !== 'new')

const DRAFT_KEY = 'article_draft'

const form = reactive({
  title: '',
  slug: '',
  content: '',
  summary: '',
  coverImage: '',
  categoryId: '',
  status: 'DRAFT',
  isTop: false,
  tags: [] as string[],
})

// 保存初始表单状态用于比较
const initialForm = ref<typeof form | null>(null)

const submitting = ref(false)
const categories = ref<Category[]>([])
const allTags = ref<string[]>([])

// 草稿相关状态
const showDraftDialog = ref(false)
const draftDialogMode = ref<'save' | 'load'>('save')
const hasDraft = ref(false)
const draftInfo = ref<{ title?: string; savedAt?: string } | null>(null)
const pendingRoute = ref<string | null>(null)
const skipGuard = ref(false)

// 格式化草稿保存时间
const formatDraftTime = (dateStr?: string) => {
  if (!dateStr) return '未知时间'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    month: 'numeric',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 检查表单是否有更改
const hasUnsavedChanges = computed(() => {
  if (!initialForm.value) return false
  return (
    form.title !== initialForm.value.title ||
    form.slug !== initialForm.value.slug ||
    form.content !== initialForm.value.content ||
    form.summary !== initialForm.value.summary ||
    form.coverImage !== initialForm.value.coverImage ||
    form.categoryId !== initialForm.value.categoryId ||
    form.status !== initialForm.value.status ||
    form.isTop !== initialForm.value.isTop ||
    JSON.stringify(form.tags) !== JSON.stringify(initialForm.value.tags)
  )
})

// 保存草稿到 localStorage
const saveDraft = () => {
  const draft = {
    ...form,
    savedAt: new Date().toISOString()
  }
  localStorage.setItem(DRAFT_KEY, JSON.stringify(draft))
}

// 从 localStorage 加载草稿
const loadDraftFromStorage = () => {
  try {
    const draftStr = localStorage.getItem(DRAFT_KEY)
    if (draftStr) {
      return JSON.parse(draftStr)
    }
  } catch (e) {
    console.error('Failed to load draft:', e)
  }
  return null
}

// 清除草稿
const clearDraft = () => {
  localStorage.removeItem(DRAFT_KEY)
  hasDraft.value = false
}

// 应用草稿到表单
const applyDraft = (draft: any) => {
  Object.assign(form, {
    title: draft.title || '',
    slug: draft.slug || '',
    content: draft.content || '',
    summary: draft.summary || '',
    coverImage: draft.coverImage || '',
    categoryId: draft.categoryId || '',
    status: draft.status || 'DRAFT',
    isTop: draft.isTop || false,
    tags: draft.tags || [],
  })
  // 不更新 initialForm，保持为空表单状态
  // 这样 hasUnsavedChanges 会检测到内容变化，离开时会提示保存草稿
  clearDraft()
}

// 处理草稿对话框确认
const handleDraftDialogConfirm = () => {
  if (draftDialogMode.value === 'save') {
    saveDraft()
    showDraftDialog.value = false
    if (pendingRoute.value) {
      const route = pendingRoute.value
      pendingRoute.value = null
      skipGuard.value = true
      router.push(route)
    }
  } else {
    // 加载草稿
    const draft = loadDraftFromStorage()
    if (draft) {
      applyDraft(draft)
    }
    showDraftDialog.value = false
  }
}

// 处理草稿对话框取消
const handleDraftDialogCancel = () => {
  if (draftDialogMode.value === 'save') {
    // 不保存，直接导航
    showDraftDialog.value = false
    if (pendingRoute.value) {
      const route = pendingRoute.value
      pendingRoute.value = null
      skipGuard.value = true
      router.push(route)
    }
  } else {
    // 忽略草稿
    clearDraft()
    showDraftDialog.value = false
  }
}

// 处理草稿对话框关闭（取消跳转，继续编辑）
const handleDraftDialogDismiss = () => {
  showDraftDialog.value = false
  pendingRoute.value = null
}

// 路由离开守卫
onBeforeRouteLeave((to, from, next) => {
  // 如果设置了跳过守卫，直接通过
  if (skipGuard.value) {
    skipGuard.value = false
    next()
    return
  }

  // 如果正在显示对话框，阻止导航
  if (showDraftDialog.value) {
    next(false)
    return
  }

  // 只在新建文章时检查未保存的更改
  if (!isEdit.value && hasUnsavedChanges.value) {
    showDraftDialog.value = true
    draftDialogMode.value = 'save'
    pendingRoute.value = to.fullPath
    next(false)
  } else {
    next()
  }
})

// Load categories and tags (client-side only)
onMounted(async () => {
  try {
    const [categoriesData, tagsData] = await Promise.all([
      api.getAdminCategories(),
      api.getTags()
    ])
    categories.value = categoriesData
    allTags.value = tagsData
  } catch (e) {
    console.error('Failed to load data:', e)
  }

  // Load article if editing
  if (isEdit.value) {
    try {
      const article = await api.getAdminArticle(articleId)
      if (article) {
        Object.assign(form, {
          title: article.title,
          slug: article.slug,
          content: article.content,
          summary: article.summary || '',
          coverImage: article.coverImage || '',
          categoryId: article.categoryId || '',
          status: article.status,
          isTop: article.isTop,
          tags: article.tags || [],
        })
      }
    } catch (e) {
      console.error('Failed to load article:', e)
    }
    // 设置初始状态
    initialForm.value = { ...form, tags: [...form.tags] }
  } else {
    // 新建文章时检查是否有草稿
    const draft = loadDraftFromStorage()
    if (draft) {
      hasDraft.value = true
      draftInfo.value = {
        title: draft.title,
        savedAt: draft.savedAt
      }
      // 显示加载草稿对话框
      showDraftDialog.value = true
      draftDialogMode.value = 'load'
    }
    // 设置初始状态为空表单
    initialForm.value = { ...form, tags: [...form.tags] }
  }
})

const handleSubmit = async () => {
  submitting.value = true

  try {
    if (isEdit.value) {
      await api.updateArticle(articleId, form)
    } else {
      await api.createArticle(form)
      // 成功创建后清除草稿
      clearDraft()
    }

    // 跳过路由守卫，不弹出保存草稿提示
    skipGuard.value = true
    router.push('/admin/articles')
  } catch (e: any) {
    alert(e.message)
  } finally {
    submitting.value = false
  }
}
</script>
