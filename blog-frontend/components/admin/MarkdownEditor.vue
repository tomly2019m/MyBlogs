<template>
  <div class="markdown-editor">
    <!-- Toolbar -->
    <div class="flex items-center justify-between mb-2">
      <div class="flex items-center gap-2">
        <span class="text-sm font-medium">内容 (Markdown)</span>
        <!-- 图片上传按钮 -->
        <button
          type="button"
          @click="triggerFileInput"
          :disabled="uploading"
          class="p-1.5 text-gray-600 dark:text-gray-400 hover:text-gray-900 dark:hover:text-white hover:bg-gray-100 dark:hover:bg-gray-700 rounded disabled:opacity-50"
          title="插入图片 (支持粘贴)"
        >
          <Icon name="heroicons:photo" class="w-5 h-5" />
        </button>
        <input
          ref="fileInputRef"
          type="file"
          accept="image/*"
          class="hidden"
          @change="handleFileSelect"
        />
        <!-- 上传状态提示 -->
        <span v-if="uploading" class="text-xs text-blue-600 dark:text-blue-400 flex items-center gap-1">
          <Icon name="heroicons:arrow-path" class="w-4 h-4 animate-spin" />
          上传中...
        </span>
      </div>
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
          @input="handleInput"
          @paste="handlePaste"
          required
          :rows="rows"
          class="input font-mono w-full h-full resize-none"
          :class="{ 'h-[600px]': viewMode === 'split' }"
          placeholder="请输入文章内容...&#10;&#10;提示：可以直接粘贴图片"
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
          <MarkdownPreview
            :content="modelValue"
            @image-context-menu="handleImageContextMenu"
          />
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

    <!-- Context Menu -->
    <ImageContextMenu
      :visible="contextMenu.visible"
      :position="contextMenu.position"
      :image-element="contextMenu.imageElement"
      @close="contextMenu.visible = false"
      @resize="handleImageResize"
    />

    <!-- Status Bar -->
    <div class="flex items-center justify-between mt-2 text-xs text-gray-500 dark:text-gray-400">
      <span>字数: {{ charCount }} | 行数: {{ lineCount }}</span>
      <span v-if="viewMode === 'split'">提示: 分屏模式下可实时查看渲染效果 | 右键图片可调整大小</span>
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

const emit = defineEmits<{
  'update:modelValue': [value: string]
}>()

const api = useApi()
const config = useRuntimeConfig()

const viewMode = ref<'edit' | 'preview' | 'split'>('split')
const editorRef = ref<HTMLTextAreaElement | null>(null)
const previewRef = ref<HTMLElement | null>(null)
const fileInputRef = ref<HTMLInputElement | null>(null)
const uploading = ref(false)

// 右键菜单状态
const contextMenu = reactive({
  visible: false,
  position: { x: 0, y: 0 },
  imageElement: null as HTMLImageElement | null,
})

// 滚动同步：记录当前活跃的滚动源，避免循环触发
let scrollSource: 'editor' | 'preview' | null = null
let scrollRAF: number | null = null

const charCount = computed(() => props.modelValue?.length || 0)
const lineCount = computed(() => props.modelValue?.split('\n').length || 0)

// 处理输入
const handleInput = (event: Event) => {
  emit('update:modelValue', (event.target as HTMLTextAreaElement).value)
}

// 触发文件选择
const triggerFileInput = () => {
  fileInputRef.value?.click()
}

// 处理文件选择
const handleFileSelect = async (event: Event) => {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (file) {
    await uploadAndInsertImage(file)
  }
  input.value = '' // 重置以允许选择同一文件
}

// 处理粘贴事件
const handlePaste = async (event: ClipboardEvent) => {
  const items = event.clipboardData?.items
  if (!items) return

  for (const item of items) {
    if (item.type.startsWith('image/')) {
      event.preventDefault()
      const file = item.getAsFile()
      if (file) {
        await uploadAndInsertImage(file)
      }
      return
    }
  }
}

// 上传图片并插入
const uploadAndInsertImage = async (file: File) => {
  uploading.value = true
  try {
    const result = await api.uploadImage(file)
    // 使用原文件名（去掉扩展名）作为 alt 文本
    const altText = file.name.replace(/\.[^/.]+$/, '')
    // 构建完整的图片 URL（后端返回的是相对路径 /api/images/xxx）
    // 需要替换为完整的后端 URL
    const apiBase = config.public.apiBase as string
    const baseUrl = apiBase.replace(/\/api$/, '') // 移除末尾的 /api
    const fullUrl = baseUrl + result.url
    const imageHtml = `<img src="${fullUrl}" alt="${altText}" width="500">`
    insertAtCursor(imageHtml)
  } catch (error: any) {
    alert('上传失败: ' + error.message)
  } finally {
    uploading.value = false
  }
}

// 在光标位置插入文本
const insertAtCursor = (text: string) => {
  const textarea = editorRef.value
  if (!textarea) return

  const start = textarea.selectionStart
  const end = textarea.selectionEnd
  const before = props.modelValue.substring(0, start)
  const after = props.modelValue.substring(end)

  const newValue = before + text + after
  emit('update:modelValue', newValue)

  // 恢复光标位置到插入文本之后
  nextTick(() => {
    textarea.focus()
    const newPos = start + text.length
    textarea.setSelectionRange(newPos, newPos)
  })
}

// 处理图片右键菜单
const handleImageContextMenu = (event: { x: number; y: number; imageElement: HTMLImageElement }) => {
  contextMenu.visible = true
  contextMenu.position = { x: event.x, y: event.y }
  contextMenu.imageElement = event.imageElement
}

// 处理图片大小调整
const handleImageResize = (width: number | null, imageElement: HTMLImageElement) => {
  const src = imageElement.getAttribute('src')
  if (!src) return

  const content = props.modelValue

  // 转义 src 中的特殊正则字符
  const escapedSrc = src.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')

  // 匹配 img 标签
  const imgRegex = new RegExp(
    `<img\\s+([^>]*?)src=["']${escapedSrc}["']([^>]*)>`,
    'g'
  )

  let newContent = content.replace(imgRegex, (match) => {
    // 提取 alt 属性
    const altMatch = match.match(/alt=["']([^"']*)["']/)
    const alt = altMatch ? altMatch[1] : ''

    if (width === null) {
      // 原始大小 - 不设置 width 属性
      return `<img src="${src}" alt="${alt}">`
    } else {
      return `<img src="${src}" alt="${alt}" width="${width}">`
    }
  })

  // 也检查 markdown 图片语法并转换为 img 标签
  const mdImgRegex = new RegExp(
    `!\\[([^\\]]*)\\]\\(${escapedSrc}\\)`,
    'g'
  )
  newContent = newContent.replace(mdImgRegex, (match, alt) => {
    if (width === null) {
      return `<img src="${src}" alt="${alt}">`
    } else {
      return `<img src="${src}" alt="${alt}" width="${width}">`
    }
  })

  emit('update:modelValue', newContent)
}

// 滚动同步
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
