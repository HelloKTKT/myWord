<template>
  <div class="markdown-editor">
    <div class="editor-container">
      <el-card shadow="hover" class="editor-card">
        <template #header>
          <div class="editor-header">
            <h3>Markdown编辑器</h3>
            <div class="editor-tabs">
              <el-button 
                :type="activeTab === 'edit' ? 'primary' : 'default'"
                @click="activeTab = 'edit'"
                size="small"
              >
                编辑
              </el-button>
              <el-button 
                :type="activeTab === 'preview' ? 'primary' : 'default'"
                @click="activeTab = 'preview'"
                size="small"
              >
                预览
              </el-button>
            </div>
          </div>
        </template>
        
        <div class="editor-content">
          <!-- 编辑模式 -->
          <el-input
            v-if="activeTab === 'edit'"
            v-model="localContent"
            type="textarea"
            :rows="15"
            placeholder="请输入Markdown内容..."
            @input="updateContent"
          />
          
          <!-- 预览模式 -->
          <div 
            v-else 
            class="markdown-preview"
            v-html="renderedContent"
          ></div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { marked } from 'marked'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'

// 定义props
const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  }
})

// 定义事件
const emit = defineEmits(['update:modelValue'])

// 响应式数据
const localContent = ref(props.modelValue)
const activeTab = ref('edit')

// 配置marked
marked.setOptions({
  highlight: function(code, lang) {
    if (lang && hljs.getLanguage(lang)) {
      return hljs.highlight(code, { language: lang }).value
    }
    return hljs.highlightAuto(code).value
  },
  breaks: true,
  gfm: true
})

// 计算属性：渲染后的Markdown内容
const renderedContent = computed(() => {
  return marked(localContent.value)
})

// 监听props变化
watch(() => props.modelValue, (newValue) => {
  localContent.value = newValue
})

// 方法：更新内容
const updateContent = () => {
  emit('update:modelValue', localContent.value)
}
</script>

<style scoped>
.markdown-editor {
  width: 100%;
}

.editor-container {
  width: 100%;
}

.editor-card {
  width: 100%;
}

.editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.editor-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.editor-tabs {
  display: flex;
  gap: 8px;
}

.editor-content {
  margin-top: 16px;
}

.markdown-preview {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 16px;
  min-height: 400px;
  background-color: #fafafa;
  white-space: pre-wrap;
}

/* Markdown样式 */
.markdown-preview :deep(h1),
.markdown-preview :deep(h2),
.markdown-preview :deep(h3),
.markdown-preview :deep(h4),
.markdown-preview :deep(h5),
.markdown-preview :deep(h6) {
  margin-top: 24px;
  margin-bottom: 16px;
  font-weight: 600;
  line-height: 1.25;
}

.markdown-preview :deep(h1) {
  font-size: 2em;
  border-bottom: 1px solid #eaecef;
  padding-bottom: 0.3em;
}

.markdown-preview :deep(h2) {
  font-size: 1.5em;
  border-bottom: 1px solid #eaecef;
  padding-bottom: 0.3em;
}

.markdown-preview :deep(h3) {
  font-size: 1.25em;
}

.markdown-preview :deep(p) {
  margin-top: 0;
  margin-bottom: 16px;
}

.markdown-preview :deep(ul),
.markdown-preview :deep(ol) {
  margin-top: 0;
  margin-bottom: 16px;
  padding-left: 2em;
}

.markdown-preview :deep(li) {
  margin-top: 0.25em;
}

.markdown-preview :deep(code) {
  padding: 0.2em 0.4em;
  margin: 0;
  font-size: 85%;
  background-color: rgba(27, 31, 35, 0.05);
  border-radius: 3px;
  font-family: SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New", monospace;
}

.markdown-preview :deep(pre) {
  margin-top: 0;
  margin-bottom: 16px;
  padding: 16px;
  overflow: auto;
  font-size: 85%;
  line-height: 1.45;
  background-color: #f6f8fa;
  border-radius: 3px;
}

.markdown-preview :deep(pre code) {
  display: inline;
  max-width: auto;
  padding: 0;
  margin: 0;
  overflow: visible;
  line-height: inherit;
  word-wrap: normal;
  background-color: transparent;
  border: 0;
}

.markdown-preview :deep(blockquote) {
  margin: 0;
  padding: 0 1em;
  color: #6a737d;
  border-left: 0.25em solid #dfe2e5;
}

.markdown-preview :deep(a) {
  color: #0366d6;
  text-decoration: none;
}

.markdown-preview :deep(a:hover) {
  text-decoration: underline;
}

.markdown-preview :deep(img) {
  max-width: 100%;
  box-sizing: content-box;
  background-color: #fff;
}
</style>