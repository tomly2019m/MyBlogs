<template>
  <nav
    v-if="headings.length > 0"
    ref="tocNav"
    class="toc"
    @mouseenter="isHovering = true"
    @mouseleave="isHovering = false"
  >
    <ul class="space-y-2">
      <li
        v-for="heading in headings"
        :key="heading.id"
        :ref="el => setHeadingRef(heading.id, el)"
        :class="[
          'transition-colors duration-200',
          heading.level === 2 ? 'pl-0' : '',
          heading.level === 3 ? 'pl-4' : '',
          heading.level === 4 ? 'pl-8' : '',
        ]"
      >
        <a
          :href="`#${heading.id}`"
          @click.prevent="scrollToHeading(heading.id)"
          :class="[
            'block py-1 text-sm border-l-2 pl-3 hover:text-primary-600 dark:hover:text-primary-400 transition-colors',
            activeId === heading.id
              ? 'border-primary-600 text-primary-600 dark:text-primary-400 font-medium'
              : 'border-transparent text-gray-600 dark:text-gray-400'
          ]"
        >
          {{ heading.text }}
        </a>
      </li>
    </ul>
  </nav>
</template>

<script setup lang="ts">
interface Heading {
  id: string
  text: string
  level: number
}

const props = defineProps<{
  content: string
}>()

const headings = ref<Heading[]>([])
const activeId = ref('')
const tocNav = ref<HTMLElement | null>(null)
const headingRefs = ref<Record<string, HTMLElement | null>>({})
const isScrolling = ref(false) // 标记是否正在程序化滚动
const isHovering = ref(false) // 标记鼠标是否悬停在目录上
let scrollTimeout: any = null // 用于检测滚动结束的定时器

// 设置目录项的 ref
const setHeadingRef = (id: string, el: any) => {
  if (el) {
    headingRefs.value[id] = el as HTMLElement
  }
}

// 从 Markdown 内容中提取标题
const extractHeadings = (content: string): Heading[] => {
  const regex = /^(#{2,4})\s+(.+)$/gm
  const result: Heading[] = []
  const slugCounts: Record<string, number> = {} // 用于跟踪重复的 slug
  let match

  while ((match = regex.exec(content)) !== null) {
    const level = match[1].length
    const text = match[2].trim()
    // 生成基础 ID，与 markdown-it-anchor 的 slugify 保持一致
    const baseId = text
      .toLowerCase()
      .replace(/\s+/g, '-')
      .replace(/[^\w\u4e00-\u9fa5-]/g, '')

    // 处理重复的标题：markdown-it-anchor 会为重复标题添加 -1, -2 等后缀
    let id = baseId
    if (slugCounts[baseId] !== undefined) {
      slugCounts[baseId]++
      id = `${baseId}-${slugCounts[baseId]}`
    } else {
      slugCounts[baseId] = 0
    }

    result.push({ id, text, level })
  }

  return result
}

// 滚动到指定标题
const scrollToHeading = (id: string) => {
  const element = document.getElementById(id)
  if (element) {
    // 立即更新活动标题
    activeId.value = id

    // 标记正在程序化滚动
    isScrolling.value = true
    
    // 清除之前的定时器
    if (scrollTimeout) clearTimeout(scrollTimeout)
    
    // 立即滚动目录到对应位置，提供更好的视觉反馈
    nextTick(() => {
      scrollTocToActiveItem(id)
    })

    const offset = 100 // 顶部偏移量
    const elementPosition = element.getBoundingClientRect().top
    const offsetPosition = elementPosition + window.pageYOffset - offset

    window.scrollTo({
      top: offsetPosition,
      behavior: 'smooth'
    })

    // 设置一个较长的超时作为后备，以防滚动事件未触发（例如距离很近）
    // 正常的滚动事件逻辑会在 updateActiveHeading 中处理 isScrolling 的重置
    scrollTimeout = setTimeout(() => {
      isScrolling.value = false
    }, 1000)
  }
}

// 将目录中的当前高亮项滚动到可见区域
const scrollTocToActiveItem = (id: string) => {
  const activeItem = headingRefs.value[id]
  const nav = tocNav.value?.parentElement // 获取有 overflow-y-auto 的父容器

  if (activeItem && nav) {
    const navRect = nav.getBoundingClientRect()
    const itemRect = activeItem.getBoundingClientRect()

    // 检查目录项是否在可视区域外
    const isAbove = itemRect.top < navRect.top + 60 // 预留标题空间
    const isBelow = itemRect.bottom > navRect.bottom - 20

    if (isAbove || isBelow) {
      // 滚动目录容器，让当前项居中显示
      const scrollTop = activeItem.offsetTop - nav.offsetTop - nav.clientHeight / 2 + itemRect.height / 2
      nav.scrollTo({
        top: Math.max(0, scrollTop),
        behavior: 'smooth'
      })
    }
  }
}

// 监听滚动，更新当前活动标题
const updateActiveHeading = () => {
  // 如果正在程序化滚动，我们需要检测滚动何时结束
  if (isScrolling.value) {
    if (scrollTimeout) clearTimeout(scrollTimeout)
    // 如果 150ms 内没有新的滚动事件，认为滚动结束
    scrollTimeout = setTimeout(() => {
      isScrolling.value = false
      // 滚动结束后再执行一次检查，确保高亮正确
      updateActiveHeading()
    }, 150)
    return
  }

  const headingElements = headings.value
    .map(h => document.getElementById(h.id))
    .filter(Boolean) as HTMLElement[]

  const scrollPosition = window.scrollY + 120

  for (let i = headingElements.length - 1; i >= 0; i--) {
    const element = headingElements[i]
    if (element.offsetTop <= scrollPosition) {
      const newActiveId = headings.value[i].id
      if (activeId.value !== newActiveId) {
        activeId.value = newActiveId
        // 当活动标题改变时，如果不处于悬停状态，滚动目录到对应位置
        if (!isHovering.value) {
          nextTick(() => {
            scrollTocToActiveItem(newActiveId)
          })
        }
      }
      return
    }
  }

  if (headings.value.length > 0 && activeId.value !== headings.value[0].id) {
    activeId.value = headings.value[0].id
    if (!isHovering.value) {
      nextTick(() => {
        scrollTocToActiveItem(headings.value[0].id)
      })
    }
  }
}

watch(() => props.content, (newContent) => {
  if (newContent) {
    headings.value = extractHeadings(newContent)
    // 重置 refs
    headingRefs.value = {}
  }
}, { immediate: true })

onMounted(() => {
  window.addEventListener('scroll', updateActiveHeading)
  // 初始化时更新一次
  nextTick(() => {
    updateActiveHeading()
  })
})

onUnmounted(() => {
  window.removeEventListener('scroll', updateActiveHeading)
})
</script>

<style scoped>
.toc::-webkit-scrollbar {
  width: 4px;
}

.toc::-webkit-scrollbar-track {
  background: transparent;
}

.toc::-webkit-scrollbar-thumb {
  background: #d1d5db;
  border-radius: 2px;
}

.dark .toc::-webkit-scrollbar-thumb {
  background: #4b5563;
}
</style>
