# 前端技术文档

## 目录

1. [技术栈概览](#技术栈概览)
2. [项目结构](#项目结构)
3. [核心依赖详解](#核心依赖详解)
4. [Nuxt 3 框架详解](#nuxt-3-框架详解)
5. [状态管理](#状态管理)
6. [样式系统](#样式系统)
7. [API 通信](#api-通信)
8. [路由与中间件](#路由与中间件)
9. [Markdown 渲染](#markdown-渲染)
10. [开发指南](#开发指南)
11. [部署说明](#部署说明)

---

## 技术栈概览

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4.15 | 渐进式 JavaScript 框架 |
| Nuxt | 3.9.3 | Vue 全栈框架，支持 SSR/SSG |
| TypeScript | 5.3.3 | 类型安全的 JavaScript 超集 |
| Pinia | 2.1.7 | Vue 官方状态管理库 |
| Vue Router | 4.2.5 | 官方路由管理器 |
| Tailwind CSS | 3.x | 原子化 CSS 框架 |
| VueUse | 10.7.2 | Vue 组合式函数工具集 |
| markdown-it | 14.0.0 | Markdown 解析器 |
| highlight.js | 11.11.1 | 代码语法高亮 |
| Shiki | 1.0.0 | 高质量代码高亮 |
| KaTeX | 0.16.27 | 数学公式渲染 |

---

## 项目结构

```
blog-frontend/
├── assets/                     # 静态资源
│   └── css/
│       └── tailwind.css        # Tailwind 入口文件
├── components/                 # Vue 组件（自动导入）
│   ├── ArticleCard.vue         # 文章卡片
│   ├── ArticleList.vue         # 文章列表
│   ├── CategoryList.vue        # 分类列表
│   ├── TagCloud.vue            # 标签云
│   ├── CommentList.vue         # 评论列表
│   ├── CommentForm.vue         # 评论表单
│   ├── Navbar.vue              # 导航栏
│   ├── Footer.vue              # 页脚
│   ├── Sidebar.vue             # 侧边栏
│   ├── SearchModal.vue         # 搜索弹窗
│   ├── TableOfContents.vue     # 文章目录
│   └── admin/                  # 管理端组件
│       ├── AdminHeader.vue
│       ├── AdminSidebar.vue
│       └── ArticleEditor.vue
├── composables/                # 组合式函数（自动导入）
│   ├── useApi.ts               # API 请求封装
│   ├── useAuth.ts              # 认证状态管理
│   ├── useMarkdown.ts          # Markdown 渲染
│   └── useTheme.ts             # 主题切换
├── layouts/                    # 布局组件
│   ├── default.vue             # 默认布局（前台）
│   └── admin.vue               # 管理后台布局
├── middleware/                 # 路由中间件
│   └── auth.ts                 # 认证中间件
├── pages/                      # 页面（文件路由）
│   ├── index.vue               # 首页
│   ├── articles/
│   │   └── [slug].vue          # 文章详情
│   ├── categories/
│   │   ├── index.vue           # 分类列表
│   │   └── [slug].vue          # 分类文章
│   ├── tags/
│   │   ├── index.vue           # 标签列表
│   │   └── [slug].vue          # 标签文章
│   ├── archives.vue            # 归档页
│   ├── about.vue               # 关于页
│   ├── search.vue              # 搜索页
│   └── admin/                  # 管理后台
│       ├── index.vue           # 仪表盘
│       ├── login.vue           # 登录页
│       ├── articles/
│       │   ├── index.vue       # 文章管理
│       │   ├── new.vue         # 新建文章
│       │   └── [id].vue        # 编辑文章
│       ├── categories.vue      # 分类管理
│       ├── tags.vue            # 标签管理
│       └── comments.vue        # 评论管理
├── plugins/                    # 插件
│   └── markdown.client.ts      # Markdown 客户端插件
├── public/                     # 公共静态文件
│   └── favicon.ico
├── stores/                     # Pinia 状态存储
│   ├── auth.ts                 # 认证状态
│   └── article.ts              # 文章状态
├── types/                      # TypeScript 类型定义
│   └── index.d.ts
├── utils/                      # 工具函数
│   ├── date.ts                 # 日期格式化
│   └── string.ts               # 字符串处理
├── nuxt.config.ts              # Nuxt 配置
├── tailwind.config.js          # Tailwind 配置
├── tsconfig.json               # TypeScript 配置
├── package.json                # 项目依赖
└── Dockerfile                  # Docker 构建文件
```

---

## 核心依赖详解

### 1. Vue 3

Vue 3 是一个渐进式 JavaScript 框架，核心特性：

**Composition API**
```vue
<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

// 响应式状态
const count = ref(0)

// 计算属性
const doubled = computed(() => count.value * 2)

// 生命周期
onMounted(() => {
  console.log('组件已挂载')
})

// 方法
const increment = () => {
  count.value++
}
</script>

<template>
  <button @click="increment">{{ count }} x 2 = {{ doubled }}</button>
</template>
```

**响应式系统**
- `ref()` - 基本类型响应式
- `reactive()` - 对象响应式
- `computed()` - 计算属性
- `watch()` / `watchEffect()` - 侦听器

### 2. Nuxt 3

Nuxt 3 是 Vue 的全栈框架，提供：

**核心特性**
- 服务端渲染 (SSR)
- 静态站点生成 (SSG)
- 文件系统路由
- 自动导入
- 服务端 API 路由

**配置文件 (nuxt.config.ts)**
```typescript
export default defineNuxtConfig({
  devtools: { enabled: true },

  modules: [
    '@nuxtjs/tailwindcss',
    '@nuxtjs/color-mode',
    '@pinia/nuxt',
    '@vueuse/nuxt',
    'nuxt-icon',
  ],

  runtimeConfig: {
    public: {
      apiBase: process.env.NUXT_PUBLIC_API_BASE || 'http://localhost:8090/api',
    },
  },

  app: {
    head: {
      title: '我的博客',
      meta: [
        { charset: 'utf-8' },
        { name: 'viewport', content: 'width=device-width, initial-scale=1' },
      ],
    },
  },
})
```

### 3. TypeScript

TypeScript 提供类型安全：

**类型定义**
```typescript
// types/index.d.ts
interface Article {
  id: string
  title: string
  slug: string
  content: string
  summary: string
  coverImage?: string
  categoryId: string
  tags: string[]
  status: 'draft' | 'published'
  viewCount: number
  createdAt: string
  updatedAt: string
  publishedAt?: string
}

interface Category {
  id: string
  name: string
  slug: string
  description?: string
  articleCount: number
}

interface Tag {
  id: string
  name: string
  slug: string
  articleCount: number
}

interface Comment {
  id: string
  articleId: string
  content: string
  nickname: string
  email: string
  website?: string
  parentId?: string
  status: 'pending' | 'approved' | 'spam'
  createdAt: string
  replies?: Comment[]
}

interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

interface PageResult<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
}
```

### 4. Pinia

Vue 官方状态管理库：

```typescript
// stores/auth.ts
import { defineStore } from 'pinia'

interface AuthState {
  token: string | null
  user: User | null
  isAuthenticated: boolean
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    token: null,
    user: null,
    isAuthenticated: false,
  }),

  getters: {
    isAdmin: (state) => state.user?.role === 'admin',
  },

  actions: {
    setToken(token: string) {
      this.token = token
      this.isAuthenticated = true
      localStorage.setItem('token', token)
    },

    logout() {
      this.token = null
      this.user = null
      this.isAuthenticated = false
      localStorage.removeItem('token')
    },

    async login(username: string, password: string) {
      const { data } = await useApi('/admin/auth/login', {
        method: 'POST',
        body: { username, password },
      })
      this.setToken(data.token)
    },
  },

  // 持久化
  persist: true,
})
```

### 5. VueUse

Vue 组合式工具集：

```typescript
import {
  useDark,
  useToggle,
  useLocalStorage,
  useIntersectionObserver,
  useDebounceFn,
  useEventListener,
} from '@vueuse/core'

// 暗黑模式
const isDark = useDark()
const toggleDark = useToggle(isDark)

// 本地存储
const token = useLocalStorage('token', '')

// 防抖搜索
const search = useDebounceFn((query: string) => {
  // 搜索逻辑
}, 300)

// 无限滚动
const target = ref<HTMLElement | null>(null)
const { stop } = useIntersectionObserver(
  target,
  ([{ isIntersecting }]) => {
    if (isIntersecting) {
      loadMore()
    }
  }
)
```

---

## Nuxt 3 框架详解

### 自动导入

Nuxt 3 自动导入以下内容：

```vue
<script setup lang="ts">
// Vue API - 自动导入
const count = ref(0)
const doubled = computed(() => count.value * 2)

// Vue Router - 自动导入
const route = useRoute()
const router = useRouter()

// Nuxt - 自动导入
const config = useRuntimeConfig()
const { data } = await useFetch('/api/articles')

// 自定义 Composables - 自动导入
const { token, login, logout } = useAuth()
</script>
```

### 文件系统路由

```
pages/
├── index.vue                 → /
├── about.vue                 → /about
├── articles/
│   ├── index.vue             → /articles
│   └── [slug].vue            → /articles/:slug
├── categories/
│   └── [slug].vue            → /categories/:slug
└── admin/
    ├── index.vue             → /admin
    └── articles/
        ├── index.vue         → /admin/articles
        └── [id].vue          → /admin/articles/:id
```

**动态路由参数**
```vue
<!-- pages/articles/[slug].vue -->
<script setup lang="ts">
const route = useRoute()
const slug = route.params.slug as string

const { data: article } = await useFetch<ApiResponse<Article>>(
  `/api/articles/${slug}`
)
</script>
```

### 数据获取

**useFetch - 自动处理 SSR**
```typescript
// 在服务端和客户端都执行
const { data, pending, error, refresh } = await useFetch<ApiResponse<Article[]>>(
  '/api/articles',
  {
    query: { page: 0, size: 10 },
  }
)
```

**useAsyncData - 自定义数据获取**
```typescript
const { data } = await useAsyncData('articles', () =>
  $fetch<ApiResponse<Article[]>>('/api/articles')
)
```

**$fetch - 直接请求**
```typescript
// 用于事件处理、非 SSR 场景
const createArticle = async (article: ArticleRequest) => {
  const response = await $fetch<ApiResponse<Article>>('/api/admin/articles', {
    method: 'POST',
    body: article,
  })
  return response.data
}
```

### 布局系统

**layouts/default.vue**
```vue
<template>
  <div class="min-h-screen bg-gray-50 dark:bg-gray-900">
    <Navbar />
    <main class="container mx-auto px-4 py-8">
      <slot />
    </main>
    <Footer />
  </div>
</template>
```

**layouts/admin.vue**
```vue
<template>
  <div class="flex min-h-screen">
    <AdminSidebar />
    <div class="flex-1">
      <AdminHeader />
      <main class="p-6">
        <slot />
      </main>
    </div>
  </div>
</template>
```

**使用布局**
```vue
<!-- pages/admin/index.vue -->
<script setup lang="ts">
definePageMeta({
  layout: 'admin',
  middleware: 'auth',
})
</script>
```

---

## 状态管理

### Pinia Store 结构

```typescript
// stores/article.ts
import { defineStore } from 'pinia'

interface ArticleState {
  articles: Article[]
  currentArticle: Article | null
  loading: boolean
  pagination: {
    page: number
    size: number
    total: number
  }
}

export const useArticleStore = defineStore('article', {
  state: (): ArticleState => ({
    articles: [],
    currentArticle: null,
    loading: false,
    pagination: {
      page: 0,
      size: 10,
      total: 0,
    },
  }),

  getters: {
    hasMore: (state) =>
      state.pagination.page < Math.ceil(state.pagination.total / state.pagination.size) - 1,
  },

  actions: {
    async fetchArticles(page = 0) {
      this.loading = true
      try {
        const { data } = await $fetch<ApiResponse<PageResult<Article>>>(
          '/api/articles',
          { query: { page, size: this.pagination.size } }
        )
        this.articles = page === 0 ? data.content : [...this.articles, ...data.content]
        this.pagination.page = data.number
        this.pagination.total = data.totalElements
      } finally {
        this.loading = false
      }
    },

    async fetchArticle(slug: string) {
      this.loading = true
      try {
        const { data } = await $fetch<ApiResponse<Article>>(`/api/articles/${slug}`)
        this.currentArticle = data
      } finally {
        this.loading = false
      }
    },
  },
})
```

### Composables 模式

```typescript
// composables/useAuth.ts
export const useAuth = () => {
  const store = useAuthStore()
  const router = useRouter()
  const config = useRuntimeConfig()

  const token = computed(() => store.token)
  const isAuthenticated = computed(() => store.isAuthenticated)
  const user = computed(() => store.user)

  const login = async (username: string, password: string) => {
    try {
      const response = await $fetch<ApiResponse<{ token: string }>>(
        `${config.public.apiBase}/admin/auth/login`,
        {
          method: 'POST',
          body: { username, password },
        }
      )
      store.setToken(response.data.token)
      router.push('/admin')
    } catch (error) {
      throw new Error('登录失败')
    }
  }

  const logout = () => {
    store.logout()
    router.push('/admin/login')
  }

  return {
    token,
    isAuthenticated,
    user,
    login,
    logout,
  }
}
```

---

## 样式系统

### Tailwind CSS 配置

**tailwind.config.js**
```javascript
/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    './components/**/*.{js,vue,ts}',
    './layouts/**/*.vue',
    './pages/**/*.vue',
    './plugins/**/*.{js,ts}',
    './nuxt.config.{js,ts}',
    './app.vue',
  ],
  darkMode: 'class',
  theme: {
    extend: {
      colors: {
        primary: {
          50: '#f0f9ff',
          100: '#e0f2fe',
          500: '#0ea5e9',
          600: '#0284c7',
          700: '#0369a1',
        },
      },
      typography: (theme) => ({
        DEFAULT: {
          css: {
            maxWidth: 'none',
            color: theme('colors.gray.700'),
            a: {
              color: theme('colors.primary.600'),
              '&:hover': {
                color: theme('colors.primary.700'),
              },
            },
            code: {
              backgroundColor: theme('colors.gray.100'),
              padding: '0.2em 0.4em',
              borderRadius: '0.25rem',
            },
          },
        },
        dark: {
          css: {
            color: theme('colors.gray.300'),
            a: {
              color: theme('colors.primary.400'),
            },
            code: {
              backgroundColor: theme('colors.gray.800'),
            },
          },
        },
      }),
    },
  },
  plugins: [require('@tailwindcss/typography')],
}
```

### 暗黑模式

**使用 @nuxtjs/color-mode**
```vue
<script setup lang="ts">
const colorMode = useColorMode()

const toggleTheme = () => {
  colorMode.preference = colorMode.value === 'dark' ? 'light' : 'dark'
}
</script>

<template>
  <button @click="toggleTheme">
    <Icon
      :name="colorMode.value === 'dark' ? 'heroicons:sun' : 'heroicons:moon'"
      class="w-5 h-5"
    />
  </button>
</template>
```

### 组件样式示例

```vue
<!-- components/ArticleCard.vue -->
<template>
  <article
    class="group bg-white dark:bg-gray-800 rounded-lg shadow-md
           hover:shadow-lg transition-shadow duration-300 overflow-hidden"
  >
    <NuxtLink :to="`/articles/${article.slug}`">
      <!-- 封面图 -->
      <div class="aspect-video overflow-hidden">
        <img
          :src="article.coverImage || '/default-cover.jpg'"
          :alt="article.title"
          class="w-full h-full object-cover
                 group-hover:scale-105 transition-transform duration-300"
        />
      </div>

      <!-- 内容 -->
      <div class="p-5">
        <!-- 分类标签 -->
        <span
          class="inline-block px-2 py-1 text-xs font-medium
                 bg-primary-100 text-primary-700
                 dark:bg-primary-900 dark:text-primary-300
                 rounded-full mb-3"
        >
          {{ article.category?.name }}
        </span>

        <!-- 标题 -->
        <h2
          class="text-xl font-bold text-gray-900 dark:text-white
                 group-hover:text-primary-600 dark:group-hover:text-primary-400
                 transition-colors line-clamp-2 mb-2"
        >
          {{ article.title }}
        </h2>

        <!-- 摘要 -->
        <p class="text-gray-600 dark:text-gray-400 line-clamp-3 mb-4">
          {{ article.summary }}
        </p>

        <!-- 元信息 -->
        <div class="flex items-center text-sm text-gray-500 dark:text-gray-400">
          <Icon name="heroicons:calendar" class="w-4 h-4 mr-1" />
          <time>{{ formatDate(article.createdAt) }}</time>
          <span class="mx-2">·</span>
          <Icon name="heroicons:eye" class="w-4 h-4 mr-1" />
          <span>{{ article.viewCount }}</span>
        </div>
      </div>
    </NuxtLink>
  </article>
</template>

<script setup lang="ts">
defineProps<{
  article: Article
}>()

const formatDate = (date: string) => {
  return new Date(date).toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
  })
}
</script>
```

---

## API 通信

### 封装 API 请求

```typescript
// composables/useApi.ts
export const useApi = () => {
  const config = useRuntimeConfig()
  const authStore = useAuthStore()

  const baseURL = config.public.apiBase

  const apiFetch = async <T>(
    url: string,
    options: RequestInit & { query?: Record<string, any> } = {}
  ): Promise<T> => {
    const { query, ...fetchOptions } = options

    // 构建 URL
    let fullUrl = `${baseURL}${url}`
    if (query) {
      const params = new URLSearchParams()
      Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null) {
          params.append(key, String(value))
        }
      })
      fullUrl += `?${params.toString()}`
    }

    // 设置请求头
    const headers: HeadersInit = {
      'Content-Type': 'application/json',
      ...options.headers,
    }

    // 添加认证 Token
    if (authStore.token) {
      headers['Authorization'] = `Bearer ${authStore.token}`
    }

    const response = await $fetch<ApiResponse<T>>(fullUrl, {
      ...fetchOptions,
      headers,
    })

    if (response.code !== 200) {
      throw new Error(response.message)
    }

    return response.data
  }

  return {
    get: <T>(url: string, query?: Record<string, any>) =>
      apiFetch<T>(url, { method: 'GET', query }),

    post: <T>(url: string, body?: any) =>
      apiFetch<T>(url, { method: 'POST', body: JSON.stringify(body) }),

    put: <T>(url: string, body?: any) =>
      apiFetch<T>(url, { method: 'PUT', body: JSON.stringify(body) }),

    delete: <T>(url: string) =>
      apiFetch<T>(url, { method: 'DELETE' }),
  }
}
```

### 使用示例

```typescript
// 在组件中使用
const api = useApi()

// 获取文章列表
const articles = await api.get<PageResult<Article>>('/articles', {
  page: 0,
  size: 10,
})

// 创建文章
const newArticle = await api.post<Article>('/admin/articles', {
  title: '新文章',
  content: '内容...',
  categoryId: 'xxx',
  tags: ['tag1', 'tag2'],
})

// 更新文章
await api.put<Article>(`/admin/articles/${id}`, articleData)

// 删除文章
await api.delete(`/admin/articles/${id}`)
```

---

## 路由与中间件

### 路由守卫

```typescript
// middleware/auth.ts
export default defineNuxtRouteMiddleware((to, from) => {
  const authStore = useAuthStore()

  // 检查是否已登录
  if (!authStore.isAuthenticated) {
    // 保存目标路由
    return navigateTo({
      path: '/admin/login',
      query: { redirect: to.fullPath },
    })
  }
})
```

### 使用中间件

```vue
<!-- pages/admin/index.vue -->
<script setup lang="ts">
definePageMeta({
  layout: 'admin',
  middleware: 'auth',
})
</script>
```

### 全局中间件

```typescript
// middleware/auth.global.ts
export default defineNuxtRouteMiddleware((to) => {
  // 所有 /admin 路由（除了登录页）都需要认证
  if (to.path.startsWith('/admin') && to.path !== '/admin/login') {
    const authStore = useAuthStore()
    if (!authStore.isAuthenticated) {
      return navigateTo('/admin/login')
    }
  }
})
```

### 导航守卫

```typescript
// plugins/router.ts
export default defineNuxtPlugin(() => {
  const router = useRouter()

  router.beforeEach((to, from) => {
    // 页面切换时显示加载状态
    NProgress.start()
  })

  router.afterEach(() => {
    NProgress.done()
  })
})
```

---

## Markdown 渲染

### 配置 markdown-it

```typescript
// composables/useMarkdown.ts
import MarkdownIt from 'markdown-it'
import hljs from 'highlight.js'
import markdownItAnchor from 'markdown-it-anchor'
import markdownItKatex from 'markdown-it-katex'

export const useMarkdown = () => {
  const md = new MarkdownIt({
    html: true,
    linkify: true,
    typographer: true,
    highlight: (str: string, lang: string) => {
      if (lang && hljs.getLanguage(lang)) {
        try {
          return `<pre class="hljs"><code>${
            hljs.highlight(str, { language: lang, ignoreIllegals: true }).value
          }</code></pre>`
        } catch (__) {}
      }
      return `<pre class="hljs"><code>${md.utils.escapeHtml(str)}</code></pre>`
    },
  })
    .use(markdownItAnchor, {
      permalink: markdownItAnchor.permalink.headerLink(),
      slugify: (s: string) => encodeURIComponent(String(s).trim().toLowerCase().replace(/\s+/g, '-')),
    })
    .use(markdownItKatex)

  const render = (content: string): string => {
    return md.render(content)
  }

  const extractToc = (content: string): TocItem[] => {
    const tokens = md.parse(content, {})
    const toc: TocItem[] = []

    tokens.forEach((token, index) => {
      if (token.type === 'heading_open') {
        const level = parseInt(token.tag.slice(1))
        const text = tokens[index + 1]?.content || ''
        const id = encodeURIComponent(text.trim().toLowerCase().replace(/\s+/g, '-'))

        toc.push({ level, text, id })
      }
    })

    return toc
  }

  return {
    render,
    extractToc,
  }
}

interface TocItem {
  level: number
  text: string
  id: string
}
```

### 使用示例

```vue
<!-- pages/articles/[slug].vue -->
<template>
  <article class="max-w-4xl mx-auto">
    <!-- 文章标题 -->
    <header class="mb-8">
      <h1 class="text-3xl font-bold mb-4">{{ article.title }}</h1>
      <div class="flex items-center text-gray-500 dark:text-gray-400">
        <time>{{ formatDate(article.publishedAt) }}</time>
        <span class="mx-2">·</span>
        <span>{{ article.viewCount }} 阅读</span>
      </div>
    </header>

    <div class="flex gap-8">
      <!-- 文章内容 -->
      <div
        class="prose dark:prose-dark max-w-none flex-1"
        v-html="renderedContent"
      />

      <!-- 目录 -->
      <aside class="hidden lg:block w-64 shrink-0">
        <TableOfContents :items="toc" />
      </aside>
    </div>
  </article>
</template>

<script setup lang="ts">
const route = useRoute()
const slug = route.params.slug as string

const { data } = await useFetch<ApiResponse<Article>>(`/api/articles/${slug}`)
const article = computed(() => data.value?.data)

const { render, extractToc } = useMarkdown()

const renderedContent = computed(() =>
  article.value ? render(article.value.content) : ''
)

const toc = computed(() =>
  article.value ? extractToc(article.value.content) : []
)
</script>
```

---

## 开发指南

### 环境准备

1. **安装 Node.js 18+**
   ```bash
   # 使用 nvm
   nvm install 18
   nvm use 18
   ```

2. **安装依赖**
   ```bash
   cd blog-frontend
   npm install
   ```

### 本地开发

```bash
# 启动开发服务器
npm run dev

# 访问 http://localhost:3000
```

### 代码规范

1. **组件命名**：PascalCase，如 `ArticleCard.vue`
2. **Composables**：以 `use` 开头，如 `useAuth.ts`
3. **类型定义**：使用 TypeScript 接口
4. **样式**：使用 Tailwind CSS 工具类

### 组件开发流程

1. **创建组件**
   ```vue
   <!-- components/MyComponent.vue -->
   <template>
     <div class="my-component">
       {{ message }}
     </div>
   </template>

   <script setup lang="ts">
   interface Props {
     message: string
     count?: number
   }

   const props = withDefaults(defineProps<Props>(), {
     count: 0,
   })

   const emit = defineEmits<{
     update: [value: string]
   }>()
   </script>
   ```

2. **使用组件**（自动导入）
   ```vue
   <template>
     <MyComponent message="Hello" @update="handleUpdate" />
   </template>
   ```

### 添加新页面

1. **创建页面文件**
   ```vue
   <!-- pages/new-page.vue -->
   <template>
     <div>
       <h1>新页面</h1>
     </div>
   </template>

   <script setup lang="ts">
   // 设置页面元信息
   useHead({
     title: '新页面 - 我的博客',
   })
   </script>
   ```

2. **动态路由页面**
   ```vue
   <!-- pages/users/[id].vue -->
   <script setup lang="ts">
   const route = useRoute()
   const userId = route.params.id
   </script>
   ```

---

## 部署说明

### 构建生产版本

```bash
# SSR 模式构建
npm run build

# 静态站点生成
npm run generate
```

### Docker 部署

**Dockerfile**
```dockerfile
FROM node:18-alpine AS builder

WORKDIR /app

COPY package*.json ./
RUN npm ci

COPY . .
RUN npm run build

FROM node:18-alpine

WORKDIR /app

COPY --from=builder /app/.output ./.output

ENV HOST=0.0.0.0
ENV PORT=3000

EXPOSE 3000

CMD ["node", ".output/server/index.mjs"]
```

**构建并运行**
```bash
# 构建镜像
docker build -t blog-frontend:latest .

# 运行容器
docker run -d \
  --name blog-frontend \
  -p 3000:3000 \
  -e NUXT_PUBLIC_API_BASE=http://backend:8080/api \
  blog-frontend:latest
```

### 环境变量

| 变量 | 说明 | 默认值 |
|------|------|--------|
| `NUXT_PUBLIC_API_BASE` | 后端 API 地址 | `http://localhost:8090/api` |
| `HOST` | 服务监听地址 | `0.0.0.0` |
| `PORT` | 服务端口 | `3000` |

### Nginx 反向代理配置

```nginx
server {
    listen 80;
    server_name blog.example.com;

    location / {
        proxy_pass http://localhost:3000;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection 'upgrade';
        proxy_set_header Host $host;
        proxy_cache_bypass $http_upgrade;
    }

    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

### 生产环境检查清单

- [ ] 配置正确的 API 地址
- [ ] 启用 HTTPS
- [ ] 配置 CDN 加速静态资源
- [ ] 配置 SEO 元信息
- [ ] 添加 Google Analytics
- [ ] 配置错误监控（Sentry）
- [ ] 启用 GZIP/Brotli 压缩
- [ ] 配置缓存策略

---

## 常见问题

### 1. 开发环境热更新不生效

```bash
# 尝试清除缓存
rm -rf .nuxt node_modules/.cache
npm run dev
```

### 2. TypeScript 类型错误

```bash
# 重新生成类型
npm run postinstall
```

### 3. 构建失败

```bash
# 检查 Node 版本
node -v  # 需要 18+

# 清理并重新安装
rm -rf node_modules .nuxt .output
npm install
npm run build
```

### 4. API 请求跨域

确保后端已正确配置 CORS，或在开发环境使用 Nuxt 代理：

```typescript
// nuxt.config.ts
export default defineNuxtConfig({
  nitro: {
    devProxy: {
      '/api': {
        target: 'http://localhost:8090',
        changeOrigin: true,
      },
    },
  },
})
```

---

## 参考资料

- [Vue 3 官方文档](https://cn.vuejs.org/)
- [Nuxt 3 官方文档](https://nuxt.com/docs)
- [Pinia 文档](https://pinia.vuejs.org/zh/)
- [Tailwind CSS 文档](https://tailwindcss.com/docs)
- [VueUse 文档](https://vueuse.org/)
- [TypeScript 手册](https://www.typescriptlang.org/docs/handbook/)
- [markdown-it 文档](https://github.com/markdown-it/markdown-it)
