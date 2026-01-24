<template>
  <div
    ref="contentRef"
    class="prose dark:prose-dark max-w-none preview-content"
    v-html="renderedContent"
    @contextmenu="handleContextMenu"
  />
</template>

<script setup lang="ts">
import { ref, computed, watch, nextTick, onMounted } from 'vue'
import MarkdownIt from 'markdown-it'
import anchor from 'markdown-it-anchor'
import hljs from 'highlight.js'
import katex from 'katex'
import mermaid from 'mermaid'

const props = defineProps<{
  content: string
}>()

const emit = defineEmits<{
  'image-context-menu': [event: { x: number; y: number; imageElement: HTMLImageElement }]
}>()

const contentRef = ref<HTMLElement | null>(null)

// 处理图片右键菜单
const handleContextMenu = (event: MouseEvent) => {
  const target = event.target as HTMLElement
  if (target.tagName === 'IMG') {
    event.preventDefault()
    emit('image-context-menu', {
      x: event.clientX,
      y: event.clientY,
      imageElement: target as HTMLImageElement,
    })
  }
}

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
    // 如果是 mermaid，直接返回，后续处理
    if (lang === 'mermaid') {
      return `<pre class="mermaid"><code>${md.utils.escapeHtml(str)}</code></pre>`
    }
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

// 渲染 Mermaid 图
const renderMermaidDiagrams = async () => {
  if (!contentRef.value) return;
  const mermaidElements = contentRef.value.querySelectorAll('pre.mermaid code');

  // Clear previous diagrams' rendered state if any to force re-render
  mermaidElements.forEach(el => {
    const preParent = el.parentElement;
    if (preParent) {
      preParent.removeAttribute('data-processed');
      // show the pre block for rendering
      preParent.style.display = 'block';
    }
  });


  for (const element of mermaidElements) {
    const content = element.textContent || '';
    const id = `mermaid-preview-${Date.now()}-${Math.floor(Math.random() * 1000)}`;
    const preParent = element.parentElement;
    if (!preParent || preParent.getAttribute('data-processed')) {
        continue;
    }

    try {
      if (process.client) {
        // Hide the pre block to avoid flash of raw text
        preParent.style.display = 'none';
        const { svg } = await mermaid.render(id, content);
        const diagramContainer = document.createElement('div');
        diagramContainer.className = 'mermaid-diagram';
        diagramContainer.innerHTML = svg;
        preParent.parentNode?.insertBefore(diagramContainer, preParent.nextSibling); // Insert after pre
        preParent.setAttribute('data-processed', 'true');
      }
    } catch (error) {
        console.error('Mermaid 渲染失败:', error);
        const errorContainer = document.createElement('div');
        errorContainer.className = 'mermaid-error';
        errorContainer.textContent = '图表渲染失败';
        if(preParent.parentNode) {
            preParent.parentNode.insertBefore(errorContainer, preParent.nextSibling);
            preParent.setAttribute('data-processed', 'true');
            preParent.style.display = 'none';
        }
    }
  }
};

const cleanupPreviousRenders = () => {
    if(!contentRef.value) return;
    contentRef.value.querySelectorAll('.mermaid-diagram, .mermaid-error').forEach(el => el.remove());
}


watch(() => props.content, () => {
  nextTick(() => {
    cleanupPreviousRenders();
    renderMermaidDiagrams();
  });
}, { immediate: true });


onMounted(() => {
    cleanupPreviousRenders();
    renderMermaidDiagrams();
});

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

.preview-content .mermaid-diagram {
  @apply flex justify-center items-center my-6;
  background-color: white;
  border-radius: 8px;
  padding: 1rem;
}
.dark .preview-content .mermaid-diagram {
   background-color: #f9fafb;
}

.preview-content .mermaid-error {
  @apply text-red-500 bg-red-100 dark:bg-red-900 dark:text-red-300 p-4 rounded-lg;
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
