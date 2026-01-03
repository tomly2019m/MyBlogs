<template>
  <div class="card p-6">
    <h2 class="text-xl font-semibold mb-6">站点设置</h2>

    <div v-if="loading" class="text-center py-8 text-gray-500">
      加载中...
    </div>

    <div v-else class="space-y-6">
      <div class="grid gap-4 md:grid-cols-2">
        <div>
          <label class="block text-sm font-medium mb-1">站点标题</label>
          <input v-model="settings.siteTitle" type="text" class="input" />
        </div>
        <div>
          <label class="block text-sm font-medium mb-1">站点副标题</label>
          <input v-model="settings.siteSubtitle" type="text" class="input" />
        </div>
      </div>

      <div>
        <label class="block text-sm font-medium mb-1">站点描述</label>
        <textarea v-model="settings.siteDescription" rows="3" class="input" />
      </div>

      <div class="grid gap-4 md:grid-cols-2">
        <div>
          <label class="block text-sm font-medium mb-1">作者名称</label>
          <input v-model="settings.authorName" type="text" class="input" />
        </div>
        <div>
          <label class="block text-sm font-medium mb-1">作者邮箱</label>
          <input v-model="settings.authorEmail" type="email" class="input" />
        </div>
      </div>

      <div>
        <label class="block text-sm font-medium mb-1">GitHub</label>
        <input v-model="settings.github" type="url" class="input" placeholder="https://github.com/username" />
      </div>

      <div class="flex justify-end">
        <button @click="saveSettings" class="btn btn-primary" :disabled="saving">
          {{ saving ? '保存中...' : '保存设置' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { SiteConfig } from '~/types'

definePageMeta({
  layout: 'admin',
  middleware: 'auth',
})

const api = useApi()
const loading = ref(true)
const saving = ref(false)

const settings = reactive<SiteConfig>({
  siteTitle: '',
  siteSubtitle: '',
  siteDescription: '',
  authorName: '',
  authorEmail: '',
  github: '',
})

onMounted(async () => {
  try {
    const data = await api.getSiteConfig()
    Object.assign(settings, data)
  } catch (e: any) {
    console.error('Failed to load site config:', e)
  } finally {
    loading.value = false
  }
})

const saveSettings = async () => {
  saving.value = true
  try {
    const data = await api.updateSiteConfig(settings)
    Object.assign(settings, data)
    alert('设置已保存')
  } catch (e: any) {
    alert(e.message)
  } finally {
    saving.value = false
  }
}
</script>
