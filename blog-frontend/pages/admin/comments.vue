<template>
  <div>
    <div class="flex justify-between items-center mb-6">
      <h2 class="text-xl font-semibold">评论管理</h2>
      <div class="flex gap-2">
        <button
          @click="filter = 'all'"
          :class="['btn text-sm', filter === 'all' ? 'btn-primary' : 'btn-secondary']"
        >
          全部
        </button>
        <button
          @click="filter = 'pending'"
          :class="['btn text-sm', filter === 'pending' ? 'btn-primary' : 'btn-secondary']"
        >
          待审核
        </button>
      </div>
    </div>

    <div class="space-y-4">
      <div
        v-for="comment in comments"
        :key="comment.id"
        class="card p-4"
      >
        <div class="flex justify-between items-start">
          <div class="flex gap-3">
            <div class="w-10 h-10 rounded-full bg-primary-100 dark:bg-primary-900 flex items-center justify-center text-primary-600 font-medium">
              {{ comment.nickname.charAt(0).toUpperCase() }}
            </div>
            <div>
              <div class="flex items-center gap-2 mb-1">
                <span class="font-medium">{{ comment.nickname }}</span>
                <span class="text-sm text-gray-500">{{ comment.email }}</span>
                <span
                  :class="[
                    'px-2 py-0.5 rounded text-xs',
                    comment.status === 'APPROVED'
                      ? 'bg-green-100 text-green-800'
                      : comment.status === 'PENDING'
                      ? 'bg-yellow-100 text-yellow-800'
                      : 'bg-red-100 text-red-800'
                  ]"
                >
                  {{ statusText(comment.status) }}
                </span>
              </div>
              <p class="text-gray-700 dark:text-gray-300 mb-2">{{ comment.content }}</p>
              <div class="text-sm text-gray-500">
                {{ formatDate(comment.createdAt) }}
              </div>
            </div>
          </div>

          <div class="flex gap-2">
            <button
              v-if="comment.status === 'PENDING'"
              @click="handleApprove(comment.id)"
              class="btn btn-primary text-sm py-1"
            >
              通过
            </button>
            <button
              v-if="comment.status === 'PENDING'"
              @click="handleReject(comment.id)"
              class="btn btn-secondary text-sm py-1"
            >
              拒绝
            </button>
            <button
              @click="handleDelete(comment.id)"
              class="text-red-600 hover:underline text-sm"
            >
              删除
            </button>
          </div>
        </div>
      </div>

      <div v-if="!comments.length" class="card p-8 text-center text-gray-500">
        暂无评论
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { Comment } from '~/types'

definePageMeta({
  layout: 'admin',
  middleware: 'auth',
})

const api = useApi()
const filter = ref('all')
const comments = ref<Comment[]>([])

const loadComments = async () => {
  try {
    const data = filter.value === 'pending'
      ? await api.getPendingComments()
      : await api.getAdminComments()
    comments.value = data?.content || []
  } catch (e) {
    console.error('Failed to load comments:', e)
  }
}

onMounted(loadComments)
watch(filter, loadComments)

const statusText = (status: string) => {
  switch (status) {
    case 'APPROVED': return '已通过'
    case 'PENDING': return '待审核'
    case 'SPAM': return '垃圾'
    default: return status
  }
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN')
}

const handleApprove = async (id: string) => {
  try {
    await api.approveComment(id)
    loadComments()
  } catch (e: any) {
    alert(e.message)
  }
}

const handleReject = async (id: string) => {
  try {
    await api.rejectComment(id)
    loadComments()
  } catch (e: any) {
    alert(e.message)
  }
}

const handleDelete = async (id: string) => {
  if (!confirm('确定删除该评论吗？')) return

  try {
    await api.deleteComment(id)
    loadComments()
  } catch (e: any) {
    alert(e.message)
  }
}
</script>
