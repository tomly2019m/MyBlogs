<template>
  <div ref="contentRef" class="prose dark:prose-dark max-w-none" v-html="renderedContent" />
  <MermaidModal v-model="showMermaidModal" :content="modalContent" />
</template>

<script setup lang="ts">
import MarkdownIt from 'markdown-it'
import anchor from 'markdown-it-anchor'
import hljs from 'highlight.js'
import katex from 'katex'
import mermaid from 'mermaid'
import MermaidModal from '~/components/common/MermaidModal.vue'

const props = defineProps<{
  content: string
}>()

const contentRef = ref<HTMLElement | null>(null)
const showMermaidModal = ref(false)
const modalContent = ref('')

// 自定义 slugify，保留中文字符
const slugify = (s: string) => {
  return s.trim()
    .toLowerCase()
    .replace(/\s+/g, '-')
    .replace(/[^\w\u4e00-\u9fa5-]/g, '') // 保留中文、英文、数字和连字符
}

const md = new MarkdownIt({
  html: true,
  linkify: true,
  typographer: true,
  highlight: (str: string, lang: string) => {
    // 显示语言标签
    const langLabel = lang ? `<div class="code-lang">${lang}</div>` : ''

    // 如果是 mermaid，直接返回，后续处理
    if (lang === 'mermaid') {
      return `<pre class="mermaid"><code>${md.utils.escapeHtml(str)}</code></pre>`
    }

    if (lang && hljs.getLanguage(lang)) {
      try {
        const highlighted = hljs.highlight(str, { language: lang, ignoreIllegals: true }).value
        return `<pre class="hljs"><code>${langLabel}${highlighted}</code></pre>`
      } catch (_) {}
    }
    // 如果没有指定语言或语言不支持，使用自动检测
    try {
      const highlighted = hljs.highlightAuto(str).value
      return `<pre class="hljs"><code>${langLabel}${highlighted}</code></pre>`
    } catch (_) {}

    return `<pre class="hljs"><code>${langLabel}${md.utils.escapeHtml(str)}</code></pre>`
  }
})

// 添加锚点支持
md.use(anchor, {
  permalink: false,
  slugify,
})

// 手动渲染 KaTeX 公式（在 markdown 处理之前）
const renderKatex = (text: string): string => {
  // 先处理块级公式 $$...$$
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

  // 再处理行内公式 $...$（避免匹配 $$）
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
  // 先渲染 KaTeX，再渲染 Markdown
  const contentWithKatex = renderKatex(props.content || '')
  return md.render(contentWithKatex)
})

// 渲染 Mermaid 图
const renderMermaidDiagrams = async () => {
  if (!contentRef.value) return;
  const mermaidElements = contentRef.value.querySelectorAll('pre.mermaid code');
  for (const element of mermaidElements) {
    const content = element.textContent || '';
    const id = `mermaid-${Date.now()}-${Math.floor(Math.random() * 1000)}`;
    const preParent = element.parentElement;

    try {
       // 确保 mermaid 在客户端被调用
      if (process.client) {
        const { svg } = await mermaid.render(id, content);
        const diagramContainer = document.createElement('div');
        diagramContainer.className = 'mermaid-diagram cursor-pointer hover:shadow-md transition-shadow duration-200';
        diagramContainer.title = '点击放大查看';
        diagramContainer.innerHTML = svg;
        
        // 点击放大事件
        diagramContainer.addEventListener('click', (e) => {
          e.stopPropagation();
          modalContent.value = svg;
          showMermaidModal.value = true;
        });

        preParent?.parentNode?.replaceChild(diagramContainer, preParent);
      }
    } catch (error) {
      console.error('Mermaid 渲染失败:', error);
      const errorContainer = document.createElement('div');
      errorContainer.className = 'mermaid-error';
      errorContainer.textContent = '图表渲染失败';
      preParent?.parentNode?.replaceChild(errorContainer, preParent);
    }
  }
};


// 添加复制按钮
const addCopyButtons = () => {
  if (!contentRef.value) return

  const preElements = contentRef.value.querySelectorAll('pre.hljs')

  preElements.forEach((pre) => {
    // 避免重复添加
    if (pre.querySelector('.copy-btn')) return

    const copyBtn = document.createElement('button')
    copyBtn.className = 'copy-btn'
    copyBtn.innerHTML = `
      <svg class="copy-icon" xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <rect x="9" y="9" width="13" height="13" rx="2" ry="2"></rect>
        <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"></path>
      </svg>
      <svg class="check-icon hidden" xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <polyline points="20 6 9 17 4 12"></polyline>
      </svg>
    `
    copyBtn.title = '复制代码'

    copyBtn.addEventListener('click', async () => {
      const code = pre.querySelector('code')
      if (!code) return

      // 获取纯文本内容（排除语言标签）
      const langLabel = code.querySelector('.code-lang')
      const textContent = langLabel
        ? code.textContent?.replace(langLabel.textContent || '', '').trim()
        : code.textContent?.trim()

      try {
        await navigator.clipboard.writeText(textContent || '')

        // 显示成功状态
        const copyIcon = copyBtn.querySelector('.copy-icon')
        const checkIcon = copyBtn.querySelector('.check-icon')
        copyIcon?.classList.add('hidden')
        checkIcon?.classList.remove('hidden')
        copyBtn.title = '已复制!'

        // 2秒后恢复
        setTimeout(() => {
          copyIcon?.classList.remove('hidden')
          checkIcon?.classList.add('hidden')
          copyBtn.title = '复制代码'
        }, 2000)
      } catch (err) {
        console.error('复制失败:', err)
      }
    })

    pre.appendChild(copyBtn)
  })
}

// 监听内容变化，重新运行后处理函数
watch(renderedContent, () => {
  nextTick(() => {
    addCopyButtons()
    renderMermaidDiagrams()
  })
})

onMounted(() => {
  addCopyButtons()
  renderMermaidDiagrams()
})
</script>

<style>
/* 引入 highlight.js 主题 - GitHub Dark 风格 */
@import 'highlight.js/styles/github-dark.css';
/* 引入 KaTeX 样式 */
@import 'katex/dist/katex.min.css';

.prose pre {
  @apply rounded-lg overflow-x-auto relative;
  padding: 0;
  margin: 1.5em 0;
}

.prose pre.hljs {
  @apply bg-gray-900;
  padding: 1rem;
}

.prose pre.mermaid {
  /* For server-rendered content, hide the pre block until mermaid renders */
  display: none;
}

.prose .mermaid-diagram {
  @apply flex justify-center items-center my-6;
  background-color: white;
  border-radius: 8px;
  padding: 1rem;
}
.dark .prose .mermaid-diagram {
   /* In dark mode, you might want a different background or styling */
   /* For now, let's keep it consistent. Adjust if needed. */
   background-color: #f9fafb; /* A light gray for dark mode */
}

.prose .mermaid-error {
  @apply text-red-500 bg-red-100 dark:bg-red-900 dark:text-red-300 p-4 rounded-lg;
}


.prose pre code {
  @apply bg-transparent p-0 text-sm;
  font-family: 'Fira Code', 'JetBrains Mono', Consolas, Monaco, 'Andale Mono', monospace;
}

/* 语言标签 */
.prose pre .code-lang {
  @apply absolute top-0 right-10 px-2 py-1 text-xs text-gray-400 bg-gray-800 rounded-bl;
}

/* 复制按钮 */
.prose pre .copy-btn {
  @apply absolute top-1 right-1 text-gray-400 hover:text-white bg-gray-700/50 hover:bg-gray-600 rounded transition-colors;
  cursor: pointer;
  border: none;
  outline: none;
  padding: 3px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
}

.prose pre .copy-btn svg {
  width: 12px;
  height: 12px;
  flex-shrink: 0;
}

.prose pre .copy-btn .hidden {
  display: none;
}

.prose pre .copy-btn .check-icon {
  color: #22c55e;
}

.prose code {
  @apply px-1.5 py-0.5 bg-gray-100 dark:bg-gray-800 rounded text-sm text-red-500 dark:text-red-400;
}

.prose pre code {
  @apply text-gray-100;
  color: inherit;
}

.prose img {
  @apply rounded-lg;
}

.prose a {
  @apply text-primary-600 dark:text-primary-400 no-underline hover:underline;
}

.prose blockquote {
  @apply border-l-4 border-primary-500 bg-gray-50 dark:bg-gray-800 py-2 italic;
}

/* 亮色主题下的代码块 */
:root:not(.dark) .prose pre.hljs {
  @apply bg-gray-900;
}

/* 数学公式样式 */
.prose .katex-display {
  @apply my-4 py-2;
  overflow-x: hidden;
}

.prose .katex-display > .katex {
  max-width: 100%;
  overflow-x: auto;
  overflow-y: hidden;
  padding: 4px 0;
}

.prose .katex-display > .katex > .katex-html {
  max-width: 100%;
  overflow-x: auto;
  overflow-y: hidden;
}

/* 隐藏滚动条但保持可滚动（如果实在太长） */
.prose .katex-display > .katex::-webkit-scrollbar {
  display: none;
}

.prose .katex-display > .katex {
  -ms-overflow-style: none;
  scrollbar-width: none;
}

.prose .katex {
  font-size: 1.15em;
}

/* 长公式自动换行 */
.prose .katex-display .base {
  flex-wrap: wrap;
  justify-content: center;
}
</style>
