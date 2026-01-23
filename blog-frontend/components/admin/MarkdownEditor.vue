<template>
  <div class="markdown-editor">
    <!-- Toolbar -->
    <div class="flex items-center justify-between mb-2">
      <span class="text-sm font-medium">内容 (Markdown)</span>
      <div class="flex items-center gap-1 bg-gray-100 dark:bg-gray-700 rounded-lg p-1">
        <button
          type="button"
          @click="viewMode = 'edit'"
          :class="[
            'px-3 py-1 text-sm rounded-md transition-colors',
            viewMode === 'edit'
              ? 'bg-white dark:bg-gray-600 shadow-sm text-gray-900 dark:text-white'
              : 'text-gray-600 dark:text-gray-400 hover:text-gray-900 dark:hover:text-white'
          ]"
        >
          <span class="flex items-center gap-1">
            <Icon name="heroicons:pencil-square" class="w-4 h-4" />
            编辑
          </span>
        </button>
        <button
          type="button"
          @click="viewMode = 'split'"
          :class="[
            'px-3 py-1 text-sm rounded-md transition-colors',
            viewMode === 'split'
              ? 'bg-white dark:bg-gray-600 shadow-sm text-gray-900 dark:text-white'
              : 'text-gray-600 dark:text-gray-400 hover:text-gray-900 dark:hover:text-white'
          ]"
        >
          <span class="flex items-center gap-1">
            <Icon name="heroicons:view-columns" class="w-4 h-4" />
            分屏
          </span>
        </button>
        <button
          type="button"
          @click="viewMode = 'preview'"
          :class="[
            'px-3 py-1 text-sm rounded-md transition-colors',
            viewMode === 'preview'
              ? 'bg-white dark:bg-gray-600 shadow-sm text-gray-900 dark:text-white'
              : 'text-gray-600 dark:text-gray-400 hover:text-gray-900 dark:hover:text-white'
          ]"
        >
          <span class="flex items-center gap-1">
            <Icon name="heroicons:eye" class="w-4 h-4" />
            预览
          </span>
        </button>
      </div>
    </div>

    <!-- Editor/Preview Container -->
    <div
      :class="[
        'editor-container',
        viewMode === 'split' ? 'grid grid-cols-2 gap-4' : ''
      ]"
    >
      <!-- Editor -->
      <div v-show="viewMode !== 'preview'" class="editor-pane">
        <textarea
          :value="modelValue"
          @input="$emit('update:modelValue', ($event.target as HTMLTextAreaElement).value)"
          required
          :rows="rows"
          class="input font-mono w-full h-full resize-none"
          :class="{ 'h-[600px]': viewMode === 'split' }"
          placeholder="请输入文章内容..."
          @scroll="syncScroll"
          ref="editorRef"
        />
      </div>

      <!-- Preview -->
      <div
        v-show="viewMode !== 'edit'"
        class="preview-pane"
        :class="[
          'border border-gray-300 dark:border-gray-600 rounded-lg p-4 overflow-auto bg-white dark:bg-gray-800',
          viewMode === 'split' ? 'h-[600px]' : 'min-h-[500px]'
        ]"
        ref="previewRef"
        @scroll="syncScrollFromPreview"
      >
        <ClientOnly>
          <MarkdownPreview :content="modelValue" />
          <template #fallback>
            <div class="animate-pulse space-y-4">
              <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-3/4"></div>
              <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-1/2"></div>
              <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-5/6"></div>
            </div>
          </template>
        </ClientOnly>
      </div>
    </div>

    <!-- Status Bar -->
    <div class="flex items-center justify-between mt-2 text-xs text-gray-500 dark:text-gray-400">
      <span>字数: {{ charCount }} | 行数: {{ lineCount }}</span>
      <span v-if="viewMode === 'split'">提示: 分屏模式下可实时查看渲染效果</span>
    </div>
  </div>
</template>

<script setup lang="ts">
const props = withDefaults(defineProps<{
  modelValue: string
  rows?: number
}>(), {
  rows: 20
})

defineEmits<{
  'update:modelValue': [value: string]
}>()

const viewMode = ref<'edit' | 'preview' | 'split'>('split')
const editorRef = ref<HTMLTextAreaElement | null>(null)
const previewRef = ref<HTMLElement | null>(null)

// 滚动同步：记录当前活跃的滚动源，避免循环触发
let scrollSource: 'editor' | 'preview' | null = null
let scrollRAF: number | null = null

const charCount = computed(() => props.modelValue?.length || 0)
const lineCount = computed(() => props.modelValue?.split('\n').length || 0)

const syncScroll = () => {
  if (viewMode.value !== 'split' || !editorRef.value || !previewRef.value) return
  if (scrollSource === 'preview') return

  scrollSource = 'editor'

  if (scrollRAF) cancelAnimationFrame(scrollRAF)
  scrollRAF = requestAnimationFrame(() => {
    const editor = editorRef.value!
    const preview = previewRef.value!
    const maxEditorScroll = editor.scrollHeight - editor.clientHeight
    if (maxEditorScroll <= 0) return

    const scrollRatio = editor.scrollTop / maxEditorScroll
    const maxPreviewScroll = preview.scrollHeight - preview.clientHeight
    preview.scrollTop = scrollRatio * maxPreviewScroll

    requestAnimationFrame(() => { scrollSource = null })
  })
}

const syncScrollFromPreview = () => {
  if (viewMode.value !== 'split' || !editorRef.value || !previewRef.value) return
  if (scrollSource === 'editor') return

  scrollSource = 'preview'

  if (scrollRAF) cancelAnimationFrame(scrollRAF)
  scrollRAF = requestAnimationFrame(() => {
    const editor = editorRef.value!
    const preview = previewRef.value!
    const maxPreviewScroll = preview.scrollHeight - preview.clientHeight
    if (maxPreviewScroll <= 0) return

    const scrollRatio = preview.scrollTop / maxPreviewScroll
    const maxEditorScroll = editor.scrollHeight - editor.clientHeight
    editor.scrollTop = scrollRatio * maxEditorScroll

    requestAnimationFrame(() => { scrollSource = null })
  })
}
</script>

<style scoped>
.markdown-editor {
  width: 100%;
}

.editor-pane textarea {
  min-height: 500px;
}

.editor-container.grid .editor-pane textarea {
  min-height: unset;
}
</style>
