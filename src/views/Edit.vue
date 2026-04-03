<template>
  <div class="container">
    <el-card shadow="hover">
      <template #header>
        <div class="header">
          <h1>{{ isEdit ? '编辑文档' : '新建文档' }}</h1>
          <router-link to="/">
            <el-button type="primary" :icon="ArrowLeft">返回首页</el-button>
          </router-link>
        </div>
      </template>
      
      <div class="main-content">
        <el-form
          @submit.prevent="saveArticle"
          :model="form"
          :rules="formRules"
          ref="formRef"
          label-position="top"
        >
          <!-- 文章标题 -->
          <el-form-item label="文章标题" prop="title" required>
            <el-input
              v-model="form.title"
              placeholder="请输入文章标题"
              maxlength="100"
              show-word-limit
            />
          </el-form-item>
          
          <!-- 分类 -->
          <el-form-item label="分类" prop="categoryId" required>
            <el-select
              v-model="form.categoryId"
              placeholder="请选择分类"
              style="width: 100%"
            >
              <el-option value="" label="请选择分类" />
              <el-option
                v-for="category in flatCategories"
                :key="category.id"
                :value="category.id"
                :label="category.name"
              />
            </el-select>
          </el-form-item>
          
          <!-- 文章内容（富文本编辑器） -->
          <el-form-item label="文章内容" prop="content" required>
            <RichTextEditor v-model="form.content" />
          </el-form-item>
          
          <!-- 附件上传 (暂时隐藏) -->
          <!-- <el-form-item label="附件上传">
            <el-upload
              class="upload-demo"
              action="#"
              :auto-upload="false"
              :on-change="handleFileUpload"
              :multiple="true"
              :limit="5"
              :file-list="fileList"
              list-type="text"
            >
              <el-button type="primary" :icon="UploadFilled">选择文件</el-button>
              <template #tip>
                <div class="el-upload__tip">
                  最多上传5个文件
                </div>
              </template>
            </el-upload>
          </el-form-item> -->
          
          <!-- 提交按钮 -->
          <el-form-item>
            <el-button
              type="primary"
              native-type="submit"
              :loading="loading"
              :icon="Check"
            >
              保存文章
            </el-button>
            <el-button
              type="info"
              :icon="ArrowLeft"
              @click="router.push('/')"
            >
              返回列表
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import axios from 'axios'
import {
  ArrowLeft,
  UploadFilled,
  Check
} from '@element-plus/icons-vue'
import RichTextEditor from '../components/RichTextEditor.vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 响应式数据
const form = ref({
  title: '',
  content: '',
  categoryId: '',
  createTime: null
})
const categories = ref([])
const attachments = ref([])
const loading = ref(false)
const formRef = ref(null)
const fileList = ref([])

// 表单验证规则
const formRules = {
  title: [
    { required: true, message: '请输入文章标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在2-100个字符之间', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入文章内容', trigger: 'blur' },
    { min: 10, message: '内容长度至少10个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ]
}

// 计算属性
const isEdit = computed(() => !!route.params.id)

// 方法
const saveArticle = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    loading.value = true
    
    // 准备文章数据
    const now = new Date() // 获取当前时间
    const articleData = {
      title: form.value.title,
      content: form.value.content,
      category: form.value.categoryId ? { id: form.value.categoryId } : null,
      author: { id: 1 }, // 这里应该从用户状态中获取，暂时简化处理
      createTime: form.value.createTime || now, // 如果是创建，设置createTime为当前时间
      updateTime: form.value.createTime ? new Date() : now // 如果是编辑，设置updateTime为当前时间；如果是创建，与createTime一致
    }
    
    if (isEdit.value) {
      // 更新文章
      await axios.put(`/api/articles/${route.params.id}`, articleData)
    } else {
      // 创建文章
      await axios.post('/api/articles', articleData)
    }
    
    ElMessage.success(isEdit.value ? '更新文章成功' : '创建文章成功')
    router.push('/')
  } catch (err) {
    console.error('保存文章失败:', err)
    if (err.name !== 'Error') {
      return
    }
    ElMessage.error('保存文章失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const handleFileUpload = (file, fileList) => {
  // 处理文件添加
  if (file.status === 'ready') {
    attachments.value.push({
      name: file.name,
      file: file.raw
    })
  }
  // 处理文件移除
  if (file.status === 'removed') {
    const index = attachments.value.findIndex(item => item.name === file.name)
    if (index !== -1) {
      attachments.value.splice(index, 1)
    }
  }
}

const removeAttachment = (index) => {
  attachments.value.splice(index, 1)
}

// 生成扁平化的分类列表，用于下拉选择
const flatCategories = ref([])

const loadCategories = async () => {
  try {
    // 调用API获取分类树结构
    const response = await axios.get('/api/categories/root')
    const categoryTree = response.data
    console.log('分类树结构:', categoryTree)
    // 生成扁平化的分类列表，添加缩进
    flatCategories.value = []
    generateFlatCategories(categoryTree, 0)
    console.log('扁平化分类列表:', flatCategories.value)
  } catch (error) {
    console.error('获取分类列表失败:', error)
    // 使用模拟数据作为 fallback
    const categoryTree = [
      {
        id: 1,
        name: '技术文档',
        children: [
          { id: 2, name: '前端开发' },
          { id: 3, name: '后端开发' },
          { id: 4, name: '移动开发' }
        ]
      },
      {
        id: 5,
        name: '产品管理',
        children: [
          { id: 6, name: '需求分析' },
          { id: 7, name: '用户体验' }
        ]
      },
      {
        id: 8,
        name: '公司制度'
      }
    ]
    // 生成扁平化的分类列表，添加缩进
    flatCategories.value = []
    generateFlatCategories(categoryTree, 0)
    console.log('模拟数据扁平化分类列表:', flatCategories.value)
  }
}

// 递归生成扁平化的分类列表，添加缩进
const generateFlatCategories = (categories, level) => {
  for (const category of categories) {
    // 添加当前分类，根据层级添加缩进
    let indent = ''
    for (let i = 0; i < level; i++) {
      indent += '│  '
    }
    if (level > 0) {
      indent += '└─ '
    }
    flatCategories.value.push({
      id: category.id,
      name: indent + category.name
    })
    // 处理子分类
    if (category.children && Array.isArray(category.children) && category.children.length > 0) {
      console.log('处理子分类:', category.name, '层级:', level + 1, '子分类数量:', category.children.length)
      generateFlatCategories(category.children, level + 1)
    }
  }
}

const loadArticle = async () => {
  if (isEdit.value) {
    try {
      // 调用API获取文章详情
      const response = await axios.get(`/api/articles/${route.params.id}`)
      const article = response.data
      form.value = {
        title: article.title,
        content: article.content,
        categoryId: article.category?.id || '',
        createTime: article.createTime // 保留createTime字段
      }
    } catch (error) {
      console.error('获取文章详情失败:', error)
      // 使用模拟数据作为 fallback
      form.value = {
        title: 'Vue 3 入门教程',
        content: '# Vue 3 入门教程\n\n## 什么是 Vue 3\n\nVue 3 是一款流行的前端框架，用于构建用户界面。\n\n## 核心特性\n\n- Composition API\n- Teleport\n- Fragments\n- 更好的 TypeScript 支持\n',
        categoryId: '2',
        createTime: new Date() // 模拟数据时也设置createTime
      }
    }
  } else {
    // 检查是否有分类参数传递过来
    const categoryId = route.query.categoryId
    if (categoryId) {
      form.value.categoryId = parseInt(categoryId)
    }
  }
}

// 生命周期
onMounted(async () => {
  await loadCategories()
  await loadArticle()
})
</script>

<style scoped>
.container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h1 {
  margin: 0;
  font-size: 24px;
  color: #333;
}

.main-content {
  margin-top: 20px;
}

.el-upload {
  margin-bottom: 20px;
}

.upload-demo {
  width: 100%;
}

/* 自定义Markdown编辑器样式 */
.el-textarea {
  font-family: 'Courier New', Courier, monospace;
}

@media (max-width: 768px) {
  .container {
    padding: 10px;
  }
  
  .header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .el-form-item {
    margin-bottom: 15px;
  }
}
</style>
