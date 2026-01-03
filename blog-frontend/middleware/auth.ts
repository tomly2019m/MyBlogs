export default defineNuxtRouteMiddleware((to) => {
  const token = useCookie('token')

  // 如果没有 token，跳转到登录页
  if (!token.value) {
    return navigateTo('/admin/login')
  }
})
