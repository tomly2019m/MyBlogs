import type { User } from '~/types'

export const useAuth = () => {
  const user = useState<User | null>('user', () => null)
  const token = useCookie('token', {
    maxAge: 60 * 60 * 24,  // 24 hours
    path: '/',             // 确保 cookie 在所有路径可用
    sameSite: 'lax'
  })
  const api = useApi()

  const isLoggedIn = computed(() => !!token.value && !!user.value)

  const login = async (username: string, password: string) => {
    const response = await api.login(username, password)
    token.value = response.token
    user.value = {
      username: response.username,
      nickname: response.nickname,
      avatar: response.avatar,
      role: response.role,
    }
    return response
  }

  const logout = () => {
    token.value = null
    user.value = null
    navigateTo('/admin/login')
  }

  const checkAuth = () => {
    if (!token.value) {
      return false
    }
    return true
  }

  return {
    user,
    token,
    isLoggedIn,
    login,
    logout,
    checkAuth,
  }
}
