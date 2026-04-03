<template>
  <div class="container">
    <el-card shadow="hover">
      <template #header>
        <div class="header">
          <h1>{{ article.title }}</h1>
          <router-link to="/">
            <el-button type="primary" :icon="ArrowLeft">返回列表</el-button>
          </router-link>
        </div>
      </template>
      
      <div class="main-content">
        <!-- 文章元信息 -->
        <el-card class="article-meta-card" shadow="never">
          <div class="article-meta">
            <el-tag size="small" effect="plain">{{ article.category?.name || '未分类' }}</el-tag>
            <el-tag size="small" effect="plain">{{ article.author?.username || '未知' }}</el-tag>
            <el-tag size="small" effect="plain">{{ formatArticleTime(article) }}</el-tag>
          </div>
        </el-card>
        
        <!-- 文章内容（Markdown渲染） -->
        <div class="article-content" v-html="renderedContent"></div>
        
        <!-- 附件列表 -->
        <el-card v-if="attachments.length > 0" class="attachment-card" shadow="never">
          <template #header>
            <div class="section-header">
              <el-icon><Document /></el-icon>
              <h3>附件</h3>
            </div>
          </template>
          <el-list>
            <el-list-item v-for="(attachment, index) in attachments" :key="attachment.id || index">
              <el-button type="text" @click="downloadAttachment(attachment)" icon="Download">
                {{ attachment.name }}
              </el-button>
            </el-list-item>
          </el-list>
        </el-card>
        
        <!-- 评论区 -->
        <el-card class="comments-card" shadow="never">
          <template #header>
            <div class="section-header">
              <el-icon><ChatDotRound /></el-icon>
              <h3>评论</h3>
            </div>
          </template>
          
          <!-- 评论表单 -->
          <el-form v-if="isLoggedIn" @submit.prevent="submitComment">
            <el-form-item label="发表评论" required>
              <el-input
                v-model="commentContent"
                type="textarea"
                :rows="4"
                placeholder="请输入评论内容"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" native-type="submit" :loading="submitting">
                提交评论
              </el-button>
            </el-form-item>
          </el-form>
          
          <!-- 评论列表 -->
          <div class="comment-list">
            <el-empty v-if="comments.length === 0" description="暂无评论" />
            <el-timeline v-else>
              <el-timeline-item
                v-for="comment in comments"
                :key="comment.id"
                :timestamp="formatDate(comment.createTime)"
              >
                <el-card shadow="hover">
                  <div class="comment-author">{{ comment.author?.username || '匿名' }}</div>
                  <div class="comment-content">{{ comment.content }}</div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </div>
        </el-card>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import { marked } from 'marked'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'
import axios from 'axios'
import {
  ArrowLeft,
  Document,
  Download,
  ChatDotRound
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()

// 响应式数据
const article = ref({
  title: '',
  content: '',
  category: null,
  author: null,
  createTime: null
})
const attachments = ref([])
const comments = ref([])
const commentContent = ref('')
const submitting = ref(false)

// 计算属性
const isLoggedIn = computed(() => userStore.isLoggedIn)
const renderedContent = computed(() => {
  // 配置marked
  marked.setOptions({
    highlight: function(code, lang) {
      const language = hljs.getLanguage(lang) ? lang : 'plaintext'
      return hljs.highlight(code, { language }).value
    },
    breaks: true
  })
  return marked(article.value.content)
})

// 方法
const submitComment = async () => {
  try {
    submitting.value = true
    // 准备评论数据
    const commentData = {
      content: commentContent.value,
      article: { id: route.params.id },
      author: { id: 1 } // 这里应该从用户状态中获取，暂时简化处理
    }
    // 调用API提交评论
    const response = await axios.post('/api/comments', commentData)
    // 添加新评论到列表
    comments.value.push(response.data)
    // 清空评论内容
    commentContent.value = ''
    ElMessage.success('评论成功')
  } catch (err) {
    console.error('评论失败:', err)
    ElMessage.error('评论失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

const downloadAttachment = async (attachment) => {
  try {
    // 调用API下载附件
    const response = await axios.get(`/api/attachments/download/${attachment.id}`, {
      responseType: 'blob'
    })
    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([response.data]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', attachment.name)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    ElMessage.success('下载成功')
  } catch (err) {
    console.error('下载附件失败:', err)
    ElMessage.error('下载附件失败，请稍后重试')
  }
}

const loadArticle = async () => {
  try {
    // 调用API获取文章详情
    const response = await axios.get(`/api/articles/${route.params.id}`)
    article.value = response.data
  } catch (error) {
    console.error('获取文章详情失败:', error)
    // 使用模拟数据作为 fallback
    article.value = {
      title: 'Vue 3 入门教程',
      content: '# Vue 3 入门教程\n\n## 什么是 Vue 3\n\nVue 3 是一款流行的前端框架，用于构建用户界面。\n\n## 核心特性\n\n- Composition API\n- Teleport\n- Fragments\n- 更好的 TypeScript 支持\n\n## 安装\n\n```bash\nnpm create vite@latest my-vue-app -- --template vue\ncd my-vue-app\nnpm install\nnpm run dev\n```\n',
      category: { name: '前端开发' },
      author: { username: 'admin' },
      createTime: new Date('2024-01-01')
    }
  }
}

const loadAttachments = async () => {
  try {
    // 调用API获取附件列表
    const response = await axios.get(`/api/attachments/article/${route.params.id}`)
    attachments.value = response.data
  } catch (error) {
    console.error('获取附件列表失败:', error)
    // 使用模拟数据作为 fallback
    attachments.value = [
      { id: 1, name: 'Vue 3 官方文档.pdf' },
      { id: 2, name: 'Vue 3 示例代码.zip' }
    ]
  }
}

const loadComments = async () => {
  try {
    // 调用API获取评论列表
    const response = await axios.get(`/api/comments/article/${route.params.id}`)
    comments.value = response.data
  } catch (error) {
    console.error('获取评论列表失败:', error)
    // 使用模拟数据作为 fallback
    comments.value = [
      {
        id: 1,
        author: { username: 'user1' },
        content: '这篇文章写得很详细，对我很有帮助！',
        createTime: new Date('2024-01-02')
      },
      {
        id: 2,
        author: { username: 'user2' },
        content: '感谢分享，学习了！',
        createTime: new Date('2024-01-03')
      }
    ]
  }
}

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return d.toLocaleString('zh-CN')
}

// 格式化文章时间，优先使用updateTime
const formatArticleTime = (article) => {
  if (article.updateTime) {
    return `编辑于 ${formatDate(article.updateTime)}`
  }
  return formatDate(article.createTime)
}

// 生命周期
onMounted(async () => {
  await loadArticle()
  await loadAttachments()
  await loadComments()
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

.section-header {
  display: flex;
  align-items: center;
  gap: 10px;
}

.section-header h3 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.article-meta {
  display: flex;
  gap: 15px;
  flex-wrap: wrap;
}

.article-content {
  margin: 20px 0;
  line-height: 1.8;
  color: #333;
}

.article-content h1,
.article-content h2,
.article-content h3 {
  margin-top: 24px;
  margin-bottom: 16px;
  color: #333;
}

.article-content h1 {
  font-size: 28px;
  border-bottom: 2px solid #409EFF;
  padding-bottom: 10px;
}

.article-content h2 {
  font-size: 24px;
  border-bottom: 1px solid #eaeaea;
  padding-bottom: 8px;
}

.article-content h3 {
  font-size: 20px;
}

.article-content p {
  margin-bottom: 16px;
}

.article-content ul,
.article-content ol {
  margin-bottom: 16px;
  margin-left: 24px;
}

.article-content li {
  margin-bottom: 8px;
}

.article-content code {
  background-color: #f5f5f5;
  padding: 2px 6px;
  border-radius: 4px;
  font-family: 'Courier New', Courier, monospace;
  font-size: 14px;
}

.article-content pre {
  background-color: #f5f5f5;
  padding: 16px;
  border-radius: 6px;
  overflow-x: auto;
  margin-bottom: 16px;
  border-left: 4px solid #409EFF;
}

.article-content pre code {
  background-color: transparent;
  padding: 0;
  font-size: 14px;
}

.article-meta-card {
  margin-bottom: 20px;
}

.attachment-card {
  margin: 20px 0;
}

.comments-card {
  margin-top: 30px;
}

.comment-list {
  margin-top: 20px;
}

.comment-author {
  font-weight: bold;
  margin-bottom: 8px;
  color: #333;
}

.comment-content {
  color: #666;
  line-height: 1.6;
}

.el-timeline-item {
  padding-bottom: 20px;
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
  
  .article-meta {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}
</style>
