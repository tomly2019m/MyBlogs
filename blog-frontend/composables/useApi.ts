import type { ApiResponse, PageData, Article, Category, Comment, LoginResponse, DashboardData, SiteConfig, ImageUploadResponse } from '~/types'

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

  /**
   * 下载文件的通用方法 (GET 请求)
   */
  const downloadFile = async (url: string, defaultFileName: string) => {
    const token = useCookie('token').value

    const response = await fetch(`${apiBase}${url}`, {
      headers: {
        'Authorization': token ? `Bearer ${token}` : '',
      },
    })

    if (!response.ok) {
      let errorMessage = `下载失败: ${response.status}`
      try {
        const errorData = await response.json()
        if (errorData.message) {
          errorMessage = errorData.message
        }
      } catch {
        // 忽略解析错误
      }
      throw new Error(errorMessage)
    }

    // 从 Content-Disposition 获取文件名
    const contentDisposition = response.headers.get('Content-Disposition')
    let fileName = defaultFileName
    if (contentDisposition) {
      const utf8Match = contentDisposition.match(/filename\*=UTF-8''(.+)/i)
      if (utf8Match) {
        fileName = decodeURIComponent(utf8Match[1])
      } else {
        const match = contentDisposition.match(/filename="?(.+?)"?$/i)
        if (match) {
          fileName = match[1]
        }
      }
    }

    // 创建 Blob 并触发下载
    const blob = await response.blob()
    const downloadUrl = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = downloadUrl
    link.download = fileName
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(downloadUrl)
  }

  /**
   * 下载文件 (POST 请求，带请求体)
   */
  const downloadFilePost = async (url: string, body: any, defaultFileName: string) => {
    const token = useCookie('token').value

    const response = await fetch(`${apiBase}${url}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : '',
      },
      body: JSON.stringify(body),
    })

    if (!response.ok) {
      let errorMessage = `下载失败: ${response.status}`
      try {
        const errorData = await response.json()
        if (errorData.message) {
          errorMessage = errorData.message
        }
      } catch {
        // 忽略解析错误
      }
      throw new Error(errorMessage)
    }

    // 从 Content-Disposition 获取文件名
    const contentDisposition = response.headers.get('Content-Disposition')
    let fileName = defaultFileName
    if (contentDisposition) {
      const utf8Match = contentDisposition.match(/filename\*=UTF-8''(.+)/i)
      if (utf8Match) {
        fileName = decodeURIComponent(utf8Match[1])
      } else {
        const match = contentDisposition.match(/filename="?(.+?)"?$/i)
        if (match) {
          fileName = match[1]
        }
      }
    }

    // 创建 Blob 并触发下载
    const blob = await response.blob()
    const downloadUrl = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = downloadUrl
    link.download = fileName
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(downloadUrl)
  }

  /**
   * 上传图片
   */
  const uploadImage = async (file: File): Promise<ImageUploadResponse> => {
    const token = useCookie('token').value

    const formData = new FormData()
    formData.append('file', file)

    const response = await fetch(`${apiBase}/admin/images/upload`, {
      method: 'POST',
      headers: {
        'Authorization': token ? `Bearer ${token}` : '',
      },
      body: formData,
    })

    if (!response.ok) {
      let errorMessage = `上传失败: ${response.status}`
      try {
        const errorData = await response.json()
        if (errorData.message) {
          errorMessage = errorData.message
        }
      } catch {
        // 忽略解析错误
      }
      throw new Error(errorMessage)
    }

    const data: ApiResponse<ImageUploadResponse> = await response.json()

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
    getAdminArticles: (page = 0, size = 10, keyword?: string) => {
      let url = `/admin/articles?page=${page}&size=${size}`
      if (keyword) {
        url += `&keyword=${encodeURIComponent(keyword)}`
      }
      return fetchApi<PageData<Article>>(url)
    },

    getAdminArticle: (id: string) =>
      fetchApi<Article>(`/admin/articles/${id}`),

    createArticle: (data: Partial<Article>) =>
      fetchApi<Article>('/admin/articles', { method: 'POST', body: JSON.stringify(data) }),

    updateArticle: (id: string, data: Partial<Article>) =>
      fetchApi<Article>(`/admin/articles/${id}`, { method: 'PUT', body: JSON.stringify(data) }),

    deleteArticle: (id: string) =>
      fetchApi<void>(`/admin/articles/${id}`, { method: 'DELETE' }),

    // Admin Article Export
    exportArticle: (id: string) =>
      downloadFile(`/admin/articles/${id}/export`, 'article.md'),

    exportArticlesBatch: (ids: string[]) =>
      downloadFilePost('/admin/articles/export-batch', { ids }, 'articles-export.zip'),

    // Admin Image Upload
    uploadImage,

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
