<template>
  <div class="relative">
    <!-- 已选标签列表 -->
    <div class="flex flex-wrap gap-2 mb-2" v-if="modelValue.length > 0">
      <span
        v-for="tag in modelValue"
        :key="tag"
        class="inline-flex items-center gap-1 px-2 py-1 bg-primary-100 dark:bg-primary-900 text-primary-700 dark:text-primary-300 rounded-full text-sm"
      >
        {{ tag }}
        <button
          type="button"
          @click="removeTag(tag)"
          class="hover:text-primary-900 dark:hover:text-primary-100 transition-colors"
        >
          <Icon name="heroicons:x-mark" class="w-4 h-4" />
        </button>
      </span>
    </div>

    <!-- 输入框 -->
    <div class="relative">
      <input
        ref="inputRef"
        v-model="inputValue"
        type="text"
        class="input"
        :placeholder="placeholder"
        @keydown.enter.prevent="handleEnter"
        @keydown.backspace="handleBackspace"
        @keydown.down.prevent="navigateSuggestion(1)"
        @keydown.up.prevent="navigateSuggestion(-1)"
        @keydown.escape="closeSuggestions"
        @input="handleInput"
        @focus="showSuggestions = true"
        @blur="handleBlur"
      />

      <!-- 建议列表 -->
      <div
        v-if="showSuggestions && filteredSuggestions.length > 0"
        class="absolute z-50 w-full mt-1 bg-white dark:bg-gray-800 border dark:border-gray-700 rounded-lg shadow-lg max-h-48 overflow-y-auto"
      >
        <button
          v-for="(suggestion, index) in filteredSuggestions"
          :key="suggestion"
          type="button"
          @mousedown.prevent="selectSuggestion(suggestion)"
          :class="[
            'w-full px-3 py-2 text-left text-sm hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors',
            index === activeIndex ? 'bg-gray-100 dark:bg-gray-700' : ''
          ]"
        >
          <span class="flex items-center gap-2">
            <Icon name="heroicons:tag" class="w-4 h-4 text-gray-400" />
            <span>{{ suggestion }}</span>
            <span v-if="isNewTag(suggestion)" class="text-xs text-gray-400">(新建)</span>
          </span>
        </button>
      </div>
    </div>

    <p class="text-xs text-gray-500 dark:text-gray-400 mt-1">
      按 Enter 添加标签
    </p>
  </div>
</template>

<script setup lang="ts">
const props = withDefaults(defineProps<{
  modelValue: string[]
  suggestions?: string[]
  placeholder?: string
}>(), {
  suggestions: () => [],
  placeholder: '输入标签后按回车添加'
})

const emit = defineEmits<{
  'update:modelValue': [value: string[]]
}>()

const inputRef = ref<HTMLInputElement | null>(null)
const inputValue = ref('')
const showSuggestions = ref(false)
const activeIndex = ref(-1)

// 过滤建议列表：匹配输入且未被选中的标签
const filteredSuggestions = computed(() => {
  const input = inputValue.value.trim().toLowerCase()
  if (!input) {
    // 没有输入时，显示所有未选中的标签
    return props.suggestions.filter(tag => !props.modelValue.includes(tag)).slice(0, 8)
  }

  // 匹配输入的标签
  const matched = props.suggestions.filter(tag =>
    tag.toLowerCase().includes(input) && !props.modelValue.includes(tag)
  )

  // 如果输入的内容不在建议列表中，添加为新建选项
  const inputExists = props.suggestions.some(tag => tag.toLowerCase() === input)
  const alreadySelected = props.modelValue.some(tag => tag.toLowerCase() === input)

  if (!inputExists && !alreadySelected && input) {
    return [inputValue.value.trim(), ...matched].slice(0, 8)
  }

  return matched.slice(0, 8)
})

// 检查是否是新标签
const isNewTag = (tag: string) => {
  return !props.suggestions.some(s => s.toLowerCase() === tag.toLowerCase())
}

// 添加标签
const addTag = (tag: string) => {
  const trimmed = tag.trim()
  if (!trimmed) return

  // 检查是否已存在（忽略大小写）
  if (props.modelValue.some(t => t.toLowerCase() === trimmed.toLowerCase())) {
    inputValue.value = ''
    return
  }

  emit('update:modelValue', [...props.modelValue, trimmed])
  inputValue.value = ''
  activeIndex.value = -1
}

// 移除标签
const removeTag = (tag: string) => {
  emit('update:modelValue', props.modelValue.filter(t => t !== tag))
}

// 处理回车
const handleEnter = () => {
  if (activeIndex.value >= 0 && activeIndex.value < filteredSuggestions.value.length) {
    selectSuggestion(filteredSuggestions.value[activeIndex.value])
  } else if (inputValue.value.trim()) {
    addTag(inputValue.value)
  }
}

// 处理退格键：如果输入框为空，删除最后一个标签
const handleBackspace = () => {
  if (!inputValue.value && props.modelValue.length > 0) {
    emit('update:modelValue', props.modelValue.slice(0, -1))
  }
}

// 处理输入
const handleInput = () => {
  showSuggestions.value = true
  activeIndex.value = -1
}

// 选择建议
const selectSuggestion = (suggestion: string) => {
  addTag(suggestion)
  showSuggestions.value = false
  inputRef.value?.focus()
}

// 导航建议列表
const navigateSuggestion = (direction: number) => {
  if (!showSuggestions.value || filteredSuggestions.value.length === 0) {
    showSuggestions.value = true
    return
  }

  activeIndex.value += direction

  if (activeIndex.value < 0) {
    activeIndex.value = filteredSuggestions.value.length - 1
  } else if (activeIndex.value >= filteredSuggestions.value.length) {
    activeIndex.value = 0
  }
}

// 关闭建议列表
const closeSuggestions = () => {
  showSuggestions.value = false
  activeIndex.value = -1
}

// 处理失焦
const handleBlur = () => {
  // 延迟关闭，让点击建议项有时间触发
  setTimeout(() => {
    showSuggestions.value = false
    activeIndex.value = -1
  }, 150)
}
</script>
