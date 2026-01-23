<template>
  <div>
    <div class="flex justify-between items-center mb-6">
      <h2 class="text-xl font-semibold">{{ isEdit ? '编辑文章' : '新建文章' }}</h2>
      <NuxtLink to="/admin/articles" class="btn btn-secondary">
        返回列表
      </NuxtLink>
    </div>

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

const submitting = ref(false)
const categories = ref<Category[]>([])
const allTags = ref<string[]>([])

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
  }
})

const handleSubmit = async () => {
  submitting.value = true

  try {
    if (isEdit.value) {
      await api.updateArticle(articleId, form)
    } else {
      await api.createArticle(form)
    }

    router.push('/admin/articles')
  } catch (e: any) {
    alert(e.message)
  } finally {
    submitting.value = false
  }
}
</script>
