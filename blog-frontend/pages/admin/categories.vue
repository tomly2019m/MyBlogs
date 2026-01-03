<template>
  <div>
    <div class="flex justify-between items-center mb-6">
      <h2 class="text-xl font-semibold">分类管理</h2>
      <button @click="showModal = true" class="btn btn-primary">
        <Icon name="heroicons:plus" class="w-5 h-5 mr-2" />
        新建分类
      </button>
    </div>

    <div class="card overflow-hidden">
      <table class="w-full">
        <thead class="bg-gray-50 dark:bg-gray-700">
          <tr>
            <th class="px-4 py-3 text-left">名称</th>
            <th class="px-4 py-3 text-left">别名</th>
            <th class="px-4 py-3 text-left">描述</th>
            <th class="px-4 py-3 text-left">排序</th>
            <th class="px-4 py-3 text-left">操作</th>
          </tr>
        </thead>
        <tbody class="divide-y dark:divide-gray-700">
          <tr v-for="category in categories" :key="category.id" class="hover:bg-gray-50 dark:hover:bg-gray-700">
            <td class="px-4 py-3 font-medium">{{ category.name }}</td>
            <td class="px-4 py-3 text-gray-500">{{ category.slug }}</td>
            <td class="px-4 py-3 text-gray-500">{{ category.description || '-' }}</td>
            <td class="px-4 py-3 text-gray-500">{{ category.order }}</td>
            <td class="px-4 py-3">
              <div class="flex gap-2">
                <button
                  @click="editCategory(category)"
                  class="text-primary-600 hover:underline text-sm"
                >
                  编辑
                </button>
                <button
                  @click="handleDelete(category.id)"
                  class="text-red-600 hover:underline text-sm"
                >
                  删除
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-if="!categories?.length" class="p-8 text-center text-gray-500">
        暂无分类
      </div>
    </div>

    <!-- Modal -->
    <Teleport to="body">
      <div v-if="showModal" class="fixed inset-0 z-50 flex items-center justify-center p-4">
        <div class="absolute inset-0 bg-black/50" @click="closeModal" />
        <div class="relative card p-6 w-full max-w-md">
          <h3 class="text-lg font-semibold mb-4">{{ editingId ? '编辑分类' : '新建分类' }}</h3>

          <form @submit.prevent="handleSubmit" class="space-y-4">
            <div>
              <label class="block text-sm font-medium mb-1">名称</label>
              <input v-model="form.name" type="text" required class="input" />
            </div>
            <div>
              <label class="block text-sm font-medium mb-1">别名</label>
              <input v-model="form.slug" type="text" class="input" placeholder="留空自动生成" />
            </div>
            <div>
              <label class="block text-sm font-medium mb-1">描述</label>
              <textarea v-model="form.description" rows="3" class="input" />
            </div>
            <div>
              <label class="block text-sm font-medium mb-1">排序</label>
              <input v-model.number="form.order" type="number" class="input" />
            </div>

            <div class="flex justify-end gap-3">
              <button type="button" @click="closeModal" class="btn btn-secondary">
                取消
              </button>
              <button type="submit" class="btn btn-primary" :disabled="submitting">
                {{ submitting ? '保存中...' : '保存' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup lang="ts">
import type { Category } from '~/types'

definePageMeta({
  layout: 'admin',
  middleware: 'auth',
})

const api = useApi()
const categories = ref<Category[]>([])

const loadCategories = async () => {
  try {
    categories.value = await api.getAdminCategories()
  } catch (e) {
    console.error('Failed to load categories:', e)
  }
}

onMounted(loadCategories)

const showModal = ref(false)
const editingId = ref('')
const submitting = ref(false)

const form = reactive({
  name: '',
  slug: '',
  description: '',
  order: 0,
})

const editCategory = (category: Category) => {
  editingId.value = category.id
  Object.assign(form, {
    name: category.name,
    slug: category.slug,
    description: category.description || '',
    order: category.order,
  })
  showModal.value = true
}

const closeModal = () => {
  showModal.value = false
  editingId.value = ''
  Object.assign(form, { name: '', slug: '', description: '', order: 0 })
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    if (editingId.value) {
      await api.updateCategory(editingId.value, form)
    } else {
      await api.createCategory(form)
    }
    closeModal()
    loadCategories()
  } catch (e: any) {
    alert(e.message)
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (id: string) => {
  if (!confirm('确定删除该分类吗？')) return

  try {
    await api.deleteCategory(id)
    loadCategories()
  } catch (e: any) {
    alert(e.message)
  }
}
</script>
