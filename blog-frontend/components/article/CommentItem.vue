<template>
  <div class="card p-4">
    <div class="flex gap-3">
      <!-- Avatar -->
      <div class="w-10 h-10 rounded-full bg-primary-100 dark:bg-primary-900 flex items-center justify-center text-primary-600 dark:text-primary-400 font-medium">
        {{ comment.nickname.charAt(0).toUpperCase() }}
      </div>

      <div class="flex-1">
        <!-- Header -->
        <div class="flex items-center gap-2 mb-1">
          <span class="font-medium">{{ comment.nickname }}</span>
          <time class="text-sm text-gray-500">{{ formatDate(comment.createdAt) }}</time>
        </div>

        <!-- Content -->
        <p class="text-gray-700 dark:text-gray-300">{{ comment.content }}</p>

        <!-- Actions -->
        <button
          @click="$emit('reply', comment.id, comment.nickname)"
          class="text-sm text-primary-600 dark:text-primary-400 mt-2 hover:underline"
        >
          回复
        </button>

        <!-- Replies -->
        <div v-if="comment.replies?.length" class="mt-4 space-y-3 pl-4 border-l-2 border-gray-200 dark:border-gray-700">
          <CommentItem
            v-for="reply in comment.replies"
            :key="reply.id"
            :comment="reply"
            @reply="(id, name) => $emit('reply', id, name)"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { Comment } from '~/types'

defineProps<{
  comment: Comment
}>()

defineEmits<{
  reply: [id: string, nickname: string]
}>()

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  })
}
</script>
