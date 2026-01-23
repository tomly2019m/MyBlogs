<template>
  <div ref="contentRef" class="prose dark:prose-dark max-w-none preview-content" v-html="renderedContent" />
</template>

<script setup lang="ts">
import MarkdownIt from 'markdown-it'
import anchor from 'markdown-it-anchor'
import hljs from 'highlight.js'
import katex from 'katex'

const props = defineProps<{
  content: string
}>()

const contentRef = ref<HTMLElement | null>(null)

const slugify = (s: string) => {
  return s.trim()
    .toLowerCase()
    .replace(/\s+/g, '-')
    .replace(/[^\w\u4e00-\u9fa5-]/g, '')
}

const md = new MarkdownIt({
  html: true,
  linkify: true,
  typographer: true,
  highlight: (str: string, lang: string) => {
    const langLabel = lang ? `<div class="code-lang">${lang}</div>` : ''
    if (lang && hljs.getLanguage(lang)) {
      try {
        const highlighted = hljs.highlight(str, { language: lang, ignoreIllegals: true }).value
        return `<pre class="hljs"><code>${langLabel}${highlighted}</code></pre>`
      } catch (_) {}
    }
    try {
      const highlighted = hljs.highlightAuto(str).value
      return `<pre class="hljs"><code>${langLabel}${highlighted}</code></pre>`
    } catch (_) {}
    return `<pre class="hljs"><code>${langLabel}${md.utils.escapeHtml(str)}</code></pre>`
  }
})

md.use(anchor, {
  permalink: false,
  slugify,
})

const renderKatex = (text: string): string => {
  text = text.replace(/\$\$([\s\S]*?)\$\$/g, (match, tex) => {
    try {
      return katex.renderToString(tex.trim(), {
        displayMode: true,
        throwOnError: false,
        errorColor: '#cc0000'
      })
    } catch (e) {
      return `<span class="katex-error">${tex}</span>`
    }
  })

  text = text.replace(/\$([^\$\n]+?)\$/g, (match, tex) => {
    try {
      return katex.renderToString(tex.trim(), {
        displayMode: false,
        throwOnError: false,
        errorColor: '#cc0000'
      })
    } catch (e) {
      return `<span class="katex-error">${tex}</span>`
    }
  })

  return text
}

const renderedContent = computed(() => {
  if (!props.content) {
    return '<p class="text-gray-400">预览区域 - 开始输入内容后这里会显示渲染效果</p>'
  }
  const contentWithKatex = renderKatex(props.content)
  return md.render(contentWithKatex)
})
</script>

<style>
@import 'highlight.js/styles/github-dark.css';
@import 'katex/dist/katex.min.css';

.preview-content {
  min-height: 200px;
}

.preview-content pre {
  @apply rounded-lg overflow-x-auto relative;
  padding: 0;
  margin: 1.5em 0;
}

.preview-content pre.hljs {
  @apply bg-gray-900;
  padding: 1rem;
}

.preview-content pre code {
  @apply bg-transparent p-0 text-sm;
  font-family: 'Fira Code', 'JetBrains Mono', Consolas, Monaco, 'Andale Mono', monospace;
}

.preview-content pre .code-lang {
  @apply absolute top-0 right-2 px-2 py-1 text-xs text-gray-400 bg-gray-800 rounded-bl;
}

.preview-content code {
  @apply px-1.5 py-0.5 bg-gray-100 dark:bg-gray-800 rounded text-sm text-red-500 dark:text-red-400;
}

.preview-content pre code {
  @apply text-gray-100;
  color: inherit;
}

.preview-content img {
  @apply rounded-lg max-w-full;
}

.preview-content a {
  @apply text-primary-600 dark:text-primary-400 no-underline hover:underline;
}

.preview-content blockquote {
  @apply border-l-4 border-primary-500 bg-gray-50 dark:bg-gray-800 py-2 italic;
}

.preview-content .katex-display {
  @apply my-4 py-2;
  overflow-x: auto;
}

.preview-content .katex {
  font-size: 1.1em;
}

.preview-content table {
  @apply w-full border-collapse my-4;
}

.preview-content th,
.preview-content td {
  @apply border border-gray-300 dark:border-gray-600 px-3 py-2;
}

.preview-content th {
  @apply bg-gray-100 dark:bg-gray-700 font-semibold;
}
</style>
