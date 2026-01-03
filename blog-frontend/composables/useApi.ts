import type { ApiResponse, PageData, Article, Category, Comment, LoginResponse, DashboardData, SiteConfig } from '~/types'

export const useApi = () => {
  const config = useRuntimeConfig()
  const apiBase = config.public.apiBase

  const fetchApi = async <T>(url: string, options: RequestInit = {}): Promise<T> => {
    const token = useCookie('token').value

    const headers: HeadersInit = {
      'Content-Type': 'application/json',
      ...options.headers,
    }

    if (token) {
      (headers as Record<string, string>)['Authorization'] = `Bearer ${token}`
    }

    const response = await fetch(`${apiBase}${url}`, {
      ...options,
      headers,
    })

    // 先检查响应状态，处理非 JSON 响应的错误情况
    if (!response.ok) {
      // 尝试解析错误响应
      let errorMessage = `请求失败: ${response.status}`
      try {
        const errorData = await response.json()
        if (errorData.message) {
          errorMessage = errorData.message
        }
      } catch {
        // 响应体为空或非 JSON 格式
        if (response.status === 401) {
          errorMessage = '未登录或登录已过期'
        } else if (response.status === 403) {
          errorMessage = '没有权限执行此操作'
        }
      }
      throw new Error(errorMessage)
    }

    const data: ApiResponse<T> = await response.json()

    if (data.code !== 200) {
      throw new Error(data.message)
    }

    return data.data
  }

  return {
    // Public APIs
    getArticles: (page = 0, size = 10) =>
      fetchApi<PageData<Article>>(`/articles?page=${page}&size=${size}`),

    getArticleBySlug: (slug: string) =>
      fetchApi<Article>(`/articles/${slug}`),

    getCategories: () =>
      fetchApi<Category[]>('/categories'),

    getCategoryBySlug: (slug: string) =>
      fetchApi<Category>(`/categories/${slug}`),

    getArticlesByCategory: (slug: string, page = 0, size = 10) =>
      fetchApi<PageData<Article>>(`/categories/${slug}/articles?page=${page}&size=${size}`),

    getTags: () =>
      fetchApi<string[]>('/tags'),

    getArticlesByTag: (tag: string, page = 0, size = 10) =>
      fetchApi<PageData<Article>>(`/tags/${tag}/articles?page=${page}&size=${size}`),

    getArchives: () =>
      fetchApi<Record<string, Article[]>>('/archives'),

    getCommentsByArticle: (articleId: string) =>
      fetchApi<Comment[]>(`/comments/${articleId}`),

    createComment: (data: { articleId: string; parentId?: string; nickname: string; email: string; website?: string; content: string }) =>
      fetchApi<Comment>('/comments', { method: 'POST', body: JSON.stringify(data) }),

    searchArticles: (keyword: string, page = 0, size = 10) =>
      fetchApi<PageData<Article>>(`/search?q=${encodeURIComponent(keyword)}&page=${page}&size=${size}`),

    getPublicSiteConfig: () =>
      fetchApi<SiteConfig>('/site-config'),

    // Admin APIs
    login: (username: string, password: string) =>
      fetchApi<LoginResponse>('/admin/auth/login', {
        method: 'POST',
        body: JSON.stringify({ username, password }),
      }),

    getDashboard: () =>
      fetchApi<DashboardData>('/admin/dashboard'),

    // Admin Articles
    getAdminArticles: (page = 0, size = 10) =>
      fetchApi<PageData<Article>>(`/admin/articles?page=${page}&size=${size}`),

    getAdminArticle: (id: string) =>
      fetchApi<Article>(`/admin/articles/${id}`),

    createArticle: (data: Partial<Article>) =>
      fetchApi<Article>('/admin/articles', { method: 'POST', body: JSON.stringify(data) }),

    updateArticle: (id: string, data: Partial<Article>) =>
      fetchApi<Article>(`/admin/articles/${id}`, { method: 'PUT', body: JSON.stringify(data) }),

    deleteArticle: (id: string) =>
      fetchApi<void>(`/admin/articles/${id}`, { method: 'DELETE' }),

    // Admin Categories
    getAdminCategories: () =>
      fetchApi<Category[]>('/admin/categories'),

    createCategory: (data: Partial<Category>) =>
      fetchApi<Category>('/admin/categories', { method: 'POST', body: JSON.stringify(data) }),

    updateCategory: (id: string, data: Partial<Category>) =>
      fetchApi<Category>(`/admin/categories/${id}`, { method: 'PUT', body: JSON.stringify(data) }),

    deleteCategory: (id: string) =>
      fetchApi<void>(`/admin/categories/${id}`, { method: 'DELETE' }),

    // Admin Comments
    getAdminComments: (page = 0, size = 10) =>
      fetchApi<PageData<Comment>>(`/admin/comments?page=${page}&size=${size}`),

    getPendingComments: (page = 0, size = 10) =>
      fetchApi<PageData<Comment>>(`/admin/comments/pending?page=${page}&size=${size}`),

    approveComment: (id: string) =>
      fetchApi<void>(`/admin/comments/${id}/approve`, { method: 'POST' }),

    rejectComment: (id: string) =>
      fetchApi<void>(`/admin/comments/${id}/reject`, { method: 'POST' }),

    deleteComment: (id: string) =>
      fetchApi<void>(`/admin/comments/${id}`, { method: 'DELETE' }),

    // Admin Site Config
    getSiteConfig: () =>
      fetchApi<SiteConfig>('/admin/site-config'),

    updateSiteConfig: (data: SiteConfig) =>
      fetchApi<SiteConfig>('/admin/site-config', { method: 'PUT', body: JSON.stringify(data) }),
  }
}
