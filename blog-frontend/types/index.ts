export interface Article {
  id: string
  title: string
  slug: string
  content: string
  summary: string
  coverImage: string
  categoryId: string
  categoryName: string
  tags: string[]
  status: 'DRAFT' | 'PUBLISHED'
  viewCount: number
  likeCount: number
  isTop: boolean
  createdAt: string
  updatedAt: string
  publishedAt: string
}

export interface Category {
  id: string
  name: string
  slug: string
  description: string
  order: number
  createdAt: string
}

export interface Comment {
  id: string
  articleId: string
  parentId: string | null
  nickname: string
  email: string
  website: string
  content: string
  status: 'PENDING' | 'APPROVED' | 'SPAM'
  createdAt: string
  replies: Comment[]
}

export interface User {
  username: string
  nickname: string
  avatar: string
  role: string
}

export interface LoginResponse {
  token: string
  username: string
  nickname: string
  avatar: string
  role: string
}

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export interface PageData<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
}

export interface DashboardData {
  totalArticles: number
  publishedArticles: number
  totalComments: number
  pendingComments: number
  totalViews: number
  totalCategories: number
}

export interface SiteConfig {
  siteTitle: string
  siteSubtitle: string
  siteDescription: string
  authorName: string
  authorEmail: string
  github: string
}

export interface ImageUploadResponse {
  url: string
  filename: string
  originalFilename: string
  size: number
  contentType: string
}
