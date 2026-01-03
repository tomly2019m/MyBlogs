<template>
  <header class="bg-white dark:bg-gray-800 shadow-sm sticky top-0 z-50">
    <div class="max-w-6xl mx-auto px-4 h-16 flex items-center justify-between">
      <!-- Logo -->
      <NuxtLink to="/" class="text-xl font-bold text-primary-600 dark:text-primary-400">
        My Blog
      </NuxtLink>

      <!-- Navigation -->
      <nav class="hidden md:flex items-center gap-6">
        <NuxtLink
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          class="text-gray-600 dark:text-gray-300 hover:text-primary-600 dark:hover:text-primary-400 transition-colors"
          active-class="text-primary-600 dark:text-primary-400"
        >
          {{ item.label }}
        </NuxtLink>
      </nav>

      <!-- Right side -->
      <div class="flex items-center gap-4">
        <!-- Search -->
        <button @click="showSearch = true" class="p-2 hover:bg-gray-100 dark:hover:bg-gray-700 rounded-lg">
          <ClientOnly>
            <Icon name="heroicons:magnifying-glass" class="w-5 h-5" />
          </ClientOnly>
        </button>

        <!-- Dark mode toggle -->
        <ColorModeToggle />

        <!-- Mobile menu button -->
        <button @click="showMobileMenu = !showMobileMenu" class="md:hidden p-2">
          <ClientOnly>
            <Icon :name="showMobileMenu ? 'heroicons:x-mark' : 'heroicons:bars-3'" class="w-6 h-6" />
          </ClientOnly>
        </button>
      </div>
    </div>

    <!-- Mobile menu -->
    <div v-if="showMobileMenu" class="md:hidden border-t dark:border-gray-700">
      <nav class="px-4 py-2">
        <NuxtLink
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          class="block py-2 text-gray-600 dark:text-gray-300"
          @click="showMobileMenu = false"
        >
          {{ item.label }}
        </NuxtLink>
      </nav>
    </div>

    <!-- Search Modal -->
    <SearchModal v-model="showSearch" />
  </header>
</template>

<script setup lang="ts">
const showMobileMenu = ref(false)
const showSearch = ref(false)

const navItems = [
  { path: '/', label: '首页' },
  { path: '/archives', label: '归档' },
  { path: '/categories', label: '分类' },
  { path: '/tags', label: '标签' },
  { path: '/about', label: '关于' },
]
</script>
