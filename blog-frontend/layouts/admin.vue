<template>
  <div class="min-h-screen flex">
    <!-- Sidebar -->
    <aside class="w-64 bg-gray-800 text-white">
      <div class="p-4">
        <h1 class="text-xl font-bold">博客管理</h1>
      </div>
      <nav class="mt-4">
        <NuxtLink
          v-for="item in menuItems"
          :key="item.path"
          :to="item.path"
          class="flex items-center px-4 py-3 hover:bg-gray-700 transition-colors"
          active-class="bg-gray-700 border-l-4 border-primary-500"
        >
          <ClientOnly>
            <Icon :name="item.icon" class="w-5 h-5 mr-3" />
          </ClientOnly>
          {{ item.label }}
        </NuxtLink>
      </nav>
    </aside>

    <!-- Main Content -->
    <div class="flex-1 flex flex-col">
      <header class="bg-white dark:bg-gray-800 shadow px-6 py-4 flex justify-between items-center">
        <h2 class="text-xl font-semibold">{{ pageTitle }}</h2>
        <div class="flex items-center gap-4">
          <ColorModeToggle />
          <button @click="logout" class="btn btn-secondary text-sm">
            退出登录
          </button>
        </div>
      </header>
      <main class="flex-1 p-6 bg-gray-100 dark:bg-gray-900">
        <slot />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
const route = useRoute()
const { logout } = useAuth()

const menuItems = [
  { path: '/admin', label: '仪表盘', icon: 'heroicons:home' },
  { path: '/admin/articles', label: '文章管理', icon: 'heroicons:document-text' },
  { path: '/admin/categories', label: '分类管理', icon: 'heroicons:folder' },
  { path: '/admin/comments', label: '评论管理', icon: 'heroicons:chat-bubble-left-right' },
  { path: '/admin/settings', label: '站点设置', icon: 'heroicons:cog-6-tooth' },
]

const pageTitle = computed(() => {
  const item = menuItems.find(m => m.path === route.path)
  return item?.label || '管理后台'
})
</script>
