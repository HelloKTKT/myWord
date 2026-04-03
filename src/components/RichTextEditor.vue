<template>
  <div class="rich-text-editor">
    <div class="editor-container">
      <el-card shadow="hover" class="editor-card">
        <template #header>
          <div class="editor-header">
            <h3>文本内容</h3>
          </div>
        </template>
        
        <div class="editor-content">
          <div ref="toolbarRef"></div>
          <div ref="editorRef"></div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, watch } from 'vue'
import { createEditor, createToolbar } from '@wangeditor/editor'
import '@wangeditor/editor/dist/css/style.css'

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
const editorRef = ref(null)
const toolbarRef = ref(null)
let editor = null
let toolbar = null

// 监听props变化
watch(() => props.modelValue, (newValue) => {
  if (editor && newValue !== editor.getHtml()) {
    editor.setHtml(newValue)
  }
})

// 初始化编辑器
onMounted(() => {
  if (!editorRef.value || !toolbarRef.value) return
  
  // 工具栏配置
  const toolbarConfig = {
    excludeKeys: ['fullScreen', 'insertVideo', 'uploadVideo']
  }
  
  // 编辑器配置
  const editorConfig = {
    placeholder: '请输入内容...',
    onChange(editor) {
      const html = editor.getHtml()
      emit('update:modelValue', html)
    },
    MENU_CONF: {
      uploadImage: {
        // 由于后端API需要articleId，而当前还没有创建文章，使用base64模式
        // 这样图片会被转换为base64编码直接嵌入到HTML中
        base64LimitSize: 10 * 1024 * 1024, // 10MB，设置较大值以支持base64模式
        // 隐藏上传服务器配置，强制使用base64模式
        server: '',
        fieldName: 'file',
        maxFileSize: 10 * 1024 * 1024, // 10MB
        withCredentials: true,
        timeout: 30 * 1000, // 30秒
        // 自定义上传成功的处理
        onSuccess(file, res) {
          console.log('上传成功', res)
          // 返回图片URL
          return res.data
        },
        // 自定义上传失败的处理
        onFailed(file, res) {
          console.log('上传失败', res)
          return '上传失败'
        },
        // 自定义上传错误的处理
        onError(file, err) {
          console.log('上传错误', err)
          return '上传错误'
        }
      }
    }
  }
  
  // 创建编辑器
  editor = createEditor({
    selector: editorRef.value,
    html: props.modelValue,
    config: editorConfig
  })
  
  // 创建工具栏
  toolbar = createToolbar({
    editor,
    selector: toolbarRef.value,
    config: toolbarConfig
  })
})

// 销毁编辑器
onBeforeUnmount(() => {
  if (editor) {
    editor.destroy()
  }
  if (toolbar) {
    toolbar.destroy()
  }
})
</script>

<style scoped>
.rich-text-editor {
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

.editor-content {
  margin-top: 16px;
  height: 600px;
}

/* 确保编辑器和工具栏都有足够的空间 */
:deep(.w-e-toolbar) {
  margin-bottom: 8px;
}

:deep(.w-e-text-container) {
  height: calc(100% - 50px);
  min-height: 500px;
}
</style>