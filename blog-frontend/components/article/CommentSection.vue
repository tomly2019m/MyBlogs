<template>
  <div class="space-y-6">
    <h3 class="text-lg font-semibold">评论 ({{ comments.length }})</h3>

    <!-- Comment Form -->
    <form @submit.prevent="submitComment" class="card p-4 space-y-4">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
        <input
          v-model="form.nickname"
          type="text"
          placeholder="昵称 *"
          required
          class="input"
        />
        <input
          v-model="form.email"
          type="email"
          placeholder="邮箱"
          class="input"
        />
        <input
          v-model="form.website"
          type="url"
          placeholder="网站"
          class="input"
        />
      </div>
      <textarea
        v-model="form.content"
        placeholder="写下你的评论..."
        required
        rows="4"
        class="input"
      />
      <div class="flex justify-end">
        <button type="submit" class="btn btn-primary" :disabled="submitting">
          {{ submitting ? '提交中...' : '发表评论' }}
        </button>
      </div>
    </form>

    <!-- Comments List -->
    <div class="space-y-4">
      <CommentItem
        v-for="comment in comments"
        :key="comment.id"
        :comment="comment"
        @reply="replyTo"
      />
    </div>

    <p v-if="comments.length === 0" class="text-center text-gray-500 py-8">
      暂无评论，来抢沙发吧~
    </p>
  </div>
</template>

<script setup lang="ts">
import type { Comment } from '~/types'

const props = defineProps<{
  articleId: string
}>()

const api = useApi()
const comments = ref<Comment[]>([])
const submitting = ref(false)

const form = reactive({
  nickname: '',
  email: '',
  website: '',
  content: '',
  parentId: undefined as string | undefined,
})

const loadComments = async () => {
  try {
    comments.value = await api.getCommentsByArticle(props.articleId)
  } catch (e) {
    console.error(e)
  }
}

const submitComment = async () => {
  submitting.value = true
  try {
    await api.createComment({
      articleId: props.articleId,
      parentId: form.parentId,
      nickname: form.nickname,
      email: form.email,
      website: form.website,
      content: form.content,
    })
    form.content = ''
    form.parentId = undefined
    alert('评论已提交，等待审核')
  } catch (e: any) {
    alert(e.message)
  } finally {
    submitting.value = false
  }
}

const replyTo = (commentId: string, nickname: string) => {
  form.parentId = commentId
  form.content = `@${nickname} `
}

onMounted(loadComments)
</script>
