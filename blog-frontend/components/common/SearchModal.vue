<template>
  <Teleport to="body">
    <Transition name="fade">
      <div
        v-if="modelValue"
        class="fixed inset-0 z-50 flex items-start justify-center pt-20 px-4"
      >
        <!-- Backdrop -->
        <div
          class="absolute inset-0 bg-black/50"
          @click="$emit('update:modelValue', false)"
        />

        <!-- Modal -->
        <div class="relative bg-white dark:bg-gray-800 rounded-xl shadow-2xl w-full max-w-xl">
          <div class="p-4">
            <div class="flex items-center gap-3">
              <Icon name="heroicons:magnifying-glass" class="w-5 h-5 text-gray-400" />
              <input
                ref="searchInput"
                v-model="keyword"
                type="text"
                placeholder="搜索文章..."
                class="flex-1 bg-transparent border-none outline-none text-lg"
                @keyup.enter="search"
                @keyup.escape="$emit('update:modelValue', false)"
              />
              <kbd class="hidden sm:block px-2 py-1 bg-gray-100 dark:bg-gray-700 rounded text-xs">
                ESC
              </kbd>
            </div>
          </div>

          <!-- Results -->
          <div v-if="results.length > 0" class="border-t dark:border-gray-700 max-h-96 overflow-y-auto">
            <NuxtLink
              v-for="article in results"
              :key="article.id"
              :to="`/article/${article.slug}`"
              class="block px-4 py-3 hover:bg-gray-50 dark:hover:bg-gray-700"
              @click="$emit('update:modelValue', false)"
            >
              <h4 class="font-medium">{{ article.title }}</h4>
              <p class="text-sm text-gray-500 line-clamp-1">{{ article.summary }}</p>
            </NuxtLink>
          </div>

          <div v-else-if="keyword && !loading" class="border-t dark:border-gray-700 p-8 text-center text-gray-500">
            未找到相关文章
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
import type { Article } from '~/types'

const props = defineProps<{
  modelValue: boolean
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
}>()

const api = useApi()
const keyword = ref('')
const results = ref<Article[]>([])
const loading = ref(false)
const searchInput = ref<HTMLInputElement>()

watch(() => props.modelValue, (val) => {
  if (val) {
    nextTick(() => searchInput.value?.focus())
  } else {
    keyword.value = ''
    results.value = []
  }
})

const search = useDebounceFn(async () => {
  if (!keyword.value.trim()) {
    results.value = []
    return
  }

  loading.value = true
  try {
    const data = await api.searchArticles(keyword.value)
    results.value = data.content
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}, 300)

watch(keyword, search)
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
