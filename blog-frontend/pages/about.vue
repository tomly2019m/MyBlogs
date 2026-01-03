<template>
  <div class="max-w-4xl mx-auto px-4 py-8">
    <h1 class="text-3xl font-bold mb-8">关于我</h1>

    <div class="card p-8">
      <div class="flex flex-col md:flex-row items-center gap-8">
        <div class="w-32 h-32 rounded-full bg-primary-100 dark:bg-primary-900 flex items-center justify-center">
          <ClientOnly>
            <Icon name="heroicons:user" class="w-16 h-16 text-primary-600 dark:text-primary-400" />
          </ClientOnly>
        </div>

        <div class="flex-1 text-center md:text-left">
          <h2 class="text-2xl font-bold mb-2">{{ siteConfig?.authorName || '博主' }}</h2>
          <p class="text-gray-600 dark:text-gray-400 mb-4">
            {{ siteConfig?.siteDescription || '一名热爱技术的开发者，喜欢分享和记录。' }}
          </p>

          <div class="flex justify-center md:justify-start gap-4">
            <a v-if="siteConfig?.github" :href="siteConfig.github" target="_blank" class="text-gray-600 dark:text-gray-400 hover:text-primary-600">
              <ClientOnly>
                <Icon name="mdi:github" class="w-6 h-6" />
              </ClientOnly>
            </a>
            <a v-if="siteConfig?.authorEmail" :href="`mailto:${siteConfig.authorEmail}`" class="text-gray-600 dark:text-gray-400 hover:text-primary-600">
              <ClientOnly>
                <Icon name="mdi:email" class="w-6 h-6" />
              </ClientOnly>
            </a>
          </div>
        </div>
      </div>

      <hr class="my-8 dark:border-gray-700" />

      <div class="prose dark:prose-dark max-w-none">
        <h3>关于本站</h3>
        <p>
          {{ siteConfig?.siteSubtitle || '这是一个使用 Vue 3 + Nuxt 3 + Spring Boot + MongoDB 构建的个人博客系统。' }}
        </p>

        <h3>技术栈</h3>
        <ul>
          <li>前端：Vue 3, Nuxt 3, TypeScript, Tailwind CSS</li>
          <li>后端：Java 17, Spring Boot 3, Spring Security</li>
          <li>数据库：MongoDB</li>
          <li>部署：Docker, Nginx</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { SiteConfig } from '~/types'

const api = useApi()
const siteConfig = ref<SiteConfig | null>(null)

onMounted(async () => {
  try {
    siteConfig.value = await api.getPublicSiteConfig()
  } catch (e) {
    console.error('Failed to load site config:', e)
  }
})

useSeoMeta({
  title: '关于 - 我的博客',
})
</script>
