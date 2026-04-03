<template>
  <div class="app-container">
    <!-- 顶部导航栏 -->
    <el-header height="60px" class="navbar">
      <div class="navbar-container">
        <div class="navbar-brand">
          <router-link to="/" class="brand-link">
            <el-icon class="brand-icon"><Document /></el-icon>
            <span class="brand-name">Q&A信息平台</span>
          </router-link>
        </div>
        <div class="navbar-actions">
          <router-link v-if="isLoggedIn" :to="{ path: '/new', query: currentCategory ? { categoryId: currentCategory } : {} }">
            <el-button type="primary" :icon="Plus">新建文档</el-button>
          </router-link>
          <router-link v-if="isLoggedIn && isAdmin" to="/admin">
            <el-button type="success" :icon="Setting">管理中心</el-button>
          </router-link>
          <el-button v-if="isLoggedIn" type="danger" :icon="Switch" @click="logout">退出登录</el-button>
          <router-link v-else to="/login">
            <el-button type="primary" :icon="User">登录</el-button>
          </router-link>
        </div>
      </div>
    </el-header>
    
    <!-- 主内容区域 -->
    <el-container class="main-container">
      <!-- 左侧分类栏 -->
      <el-aside width="250px" class="sidebar">
        <el-card shadow="hover">
          <template #header>
            <div class="sidebar-header">
              <h3>分类导航</h3>
            </div>
          </template>
          <div class="sidebar-stats">
            <div class="stat-item">
              <el-icon><Folder /></el-icon>
              <span>{{ categories.length }} 个分类</span>
            </div>
            <div class="stat-item">
              <el-icon><Document /></el-icon>
              <span>{{ articles.length }} 篇文档</span>
            </div>
          </div>
          <div class="category-tree">
            <div v-for="category in categories" :key="category.id" class="category-node">
              <div 
                class="category-header"
                :class="{ 'active': category.id == currentCategory }"
                @click="selectCategory(category.id)"
              >
                <span 
                  v-if="category.children && category.children.length > 0" 
                  class="category-toggle"
                  :class="{ 'rotated': expandedCategories.has(category.id) }"
                  @click.stop="toggleCategory(category.id)"
                >
                  <el-icon><ArrowDown /></el-icon>
                </span>
                <span v-else class="category-toggle-placeholder"></span>
                <span class="category-name">
                  {{ category.name }}
                </span>
              </div>
              <div 
                v-if="category.children && category.children.length > 0 && expandedCategories.has(category.id)" 
                class="subcategory-tree"
              >
                <div v-for="subcategory in category.children" :key="subcategory.id" class="category-node">
                  <div 
                    class="category-header"
                    :class="{ 'active': subcategory.id == currentCategory }"
                    @click="selectCategory(subcategory.id)"
                  >
                    <span class="category-toggle-placeholder"></span>
                    <span class="category-name">
                      {{ subcategory.name }}
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-aside>
      
      <!-- 右侧内容区 -->
      <el-main class="content">
        <!-- 页面标题和搜索框 -->
        <div class="content-header">
          <h2 class="page-title">
            {{ currentCategory ? getCategoryName(currentCategory) : '全部文档' }}
          </h2>
          <div class="search-container">
            <el-input
              v-model="searchQuery"
              placeholder="搜索文章标题和内容..."
              :prefix-icon="Search"
              @keyup.enter="searchArticles"
              class="search-input"
            >
              <template #append>
                <el-button @click="resetSearch" icon="Refresh"></el-button>
                <el-button type="primary" @click="searchArticles">搜索</el-button>
              </template>
            </el-input>
          </div>
        </div>
        
        <!-- 文章列表 -->
        <div class="articles-container">
          <el-empty v-if="articles.length === 0" description="暂无文章">
            <template #description>
              <p>
                {{ currentCategory ? '该分类下暂无文章' : '系统中暂无文章' }}{{ isLoggedIn ? '，快来创建第一篇文章吧！' : '，请登录后查看更多内容。' }}
              </p>
            </template>
            <router-link v-if="isLoggedIn" to="/new">
              <el-button type="primary" :icon="Plus">创建文章</el-button>
            </router-link>
          </el-empty>
          <div v-else class="article-list">
            <el-card v-for="article in articles" :key="article.id" shadow="hover" class="article-card">
              <div class="article-card-content">
                
                <div class="article-card-body">
                  <h3 class="article-title">
                    <router-link :to="'/article/' + article.id">{{ article.title }}</router-link>
                  </h3>
                  <p class="article-summary">{{ article.summary }}</p>
                </div>
                <div class="article-card-footer">
                    <div class="article-meta">
                      <span class="meta-item">
                        <el-icon><User /></el-icon>
                        <span>{{ article.author?.username || '未知' }}</span>
                      </span>
                      <span class="meta-item">
                        <el-icon><Calendar /></el-icon>
                        <span>{{ formatArticleTime(article) }}</span>
                      </span>
                    </div>
                    <div v-if="isLoggedIn" class="article-actions">
                      <router-link :to="'/edit/' + article.id" class="action-btn edit-btn">
                        <el-icon><Edit /></el-icon>
                      </router-link>
                      <button @click="deleteArticle(article.id)" class="action-btn delete-btn">
                        <el-icon><Delete /></el-icon>
                      </button>
                    </div>
                  </div>
              </div>
            </el-card>
          </div>
        </div>
        
        <!-- 分页 -->
        <div class="pagination-container" v-if="totalPages > 1">
          <el-pagination
            background
            layout="prev, pager, next"
            :current-page="currentPage"
            :page-sizes="[10, 20, 50]"
            :page-size="pageSize"
            :total="totalArticles"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            class="pagination"
          />
        </div>
      </el-main>
    </el-container>
    
    <!-- 页脚 -->
    <el-footer height="60px" class="footer">
      <div class="footer-container">
        <p class="footer-text">© {{ new Date().getFullYear() }} Q&A信息平台 - 简洁高效的知识管理系统</p>
      </div>
    </el-footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import axios from 'axios'
import {
  Document,
  Plus,
  Setting,
  Switch,
  User,
  Search,
  Refresh,
  Edit,
  Delete,
  Calendar,
  Folder,
  ArrowDown
} from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const categories = ref([])
const articles = ref([])
const searchQuery = ref('')
const currentCategory = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const totalPages = ref(1)
const totalArticles = ref(0)
const expandedCategories = ref(new Set())

// 计算属性
const isLoggedIn = computed(() => userStore.isLoggedIn)
const isAdmin = computed(() => userStore.isAdmin)

// 方法
const toggleCategory = (categoryId) => {
  if (expandedCategories.value.has(categoryId)) {
    expandedCategories.value.delete(categoryId)
  } else {
    expandedCategories.value.add(categoryId)
  }
}

const selectCategory = (categoryId) => {
  currentCategory.value = categoryId
  // 清除搜索关键词，确保分类筛选生效
  searchQuery.value = ''
  loadArticles()
}

const getCategoryName = (categoryId) => {
  // 递归查找分类名称
  console.log('查找分类名称，categoryId:', categoryId, '类型:', typeof categoryId)
  console.log('当前分类数据:', categories.value)
  
  // 直接访问分类数据，确保能获取所有分类
  const findCategory = () => {
    // 直接遍历分类数组的每个元素
    for (let i = 0; i < categories.value.length; i++) {
      const cat = categories.value[i]
      console.log('检查分类:', cat.name, 'id:', cat.id, '类型:', typeof cat.id)
      // 尝试不同类型比较
      if (cat.id == categoryId || String(cat.id) === String(categoryId)) {
        console.log('找到分类:', cat.name)
        return cat.name
      }
      // 检查子分类
      if (cat.children && cat.children.length > 0) {
        for (let j = 0; j < cat.children.length; j++) {
          const subcat = cat.children[j]
          console.log('检查子分类:', subcat.name, 'id:', subcat.id, '类型:', typeof subcat.id)
          if (subcat.id == categoryId || String(subcat.id) === String(categoryId)) {
            console.log('找到子分类:', subcat.name)
            return subcat.name
          }
        }
      }
    }
    return '未知分类'
  }
  
  const result = findCategory()
  console.log('分类查找结果:', result)
  return result
}

const searchArticles = () => {
  currentPage.value = 1
  loadArticles()
}

const resetSearch = () => {
  searchQuery.value = ''
  loadArticles()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadArticles()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  loadArticles()
}

const deleteArticle = async (articleId) => {
  await ElMessageBox.confirm('确定要删除这篇文章吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      // 调用API删除文章
      await axios.delete(`/api/articles/${articleId}`)
      // 重新加载文章列表
      loadArticles()
      ElMessage.success('删除文章成功')
    } catch (error) {
      console.error('删除文章失败:', error)
      ElMessage.error('删除文章失败，请稍后重试')
    }
  }).catch(() => {
    // 取消删除
  })
}

const logout = () => {
  userStore.logout()
  router.push('/login')
}

const loadCategories = async () => {
  try {
    // 调用API获取分类列表
    const response = await axios.get('/api/categories/root')
    categories.value = response.data
    // 默认展开第一个分类
    if (categories.value.length > 0) {
      expandedCategories.value.add(categories.value[0].id)
    }
  } catch (error) {
    console.error('获取分类列表失败:', error)
    // 使用模拟数据作为 fallback
    categories.value = [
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
    expandedCategories.value.add(1)
  }
}

const loadArticles = async () => {
  try {
    let url = '/api/articles'
    
    // 根据分类筛选
    if (currentCategory.value) {
      url = `/api/articles/category/${currentCategory.value}`
    }
    
    // 根据搜索关键词筛选
    if (searchQuery.value) {
      url = `/api/articles/search?keyword=${encodeURIComponent(searchQuery.value)}`
    }
    
    console.log('加载文章，URL:', url)
    console.log('当前分类:', currentCategory.value)
    console.log('搜索关键词:', searchQuery.value)
    // 调用API获取文章列表
    const response = await axios.get(url)
    console.log('后端返回的文章数据:', response.data)
    // 为后端返回的文章对象添加summary字段并排序
    articles.value = response.data.map(article => {
      // 从content中提取前100个字符作为summary，移除HTML标签
      const summary = article.content ? removeHtmlTags(article.content).substring(0, 100) + '...' : ''
      return {
        ...article,
        summary
      }
    }).sort((a, b) => {
      // 直接按updateTime降序排序
      const timeA = a.updateTime ? new Date(a.updateTime).getTime() : 0
      const timeB = b.updateTime ? new Date(b.updateTime).getTime() : 0
      return timeB - timeA
    })
    console.log('处理后的文章数据:', articles.value)
    totalArticles.value = articles.value.length
    totalPages.value = Math.ceil(totalArticles.value / pageSize.value)
  } catch (error) {
    console.error('获取文章列表失败:', error)
    // 使用模拟数据作为 fallback
    // 根据当前分类筛选模拟数据
    let filteredArticles = [
      {
        id: 1,
        title: 'Vue 3 入门教程',
        content: '# Vue 3 入门教程\n\n## 什么是 Vue 3\n\nVue 3 是一款流行的前端框架，用于构建用户界面。\n\n## 核心特性\n\n- Composition API\n- Teleport\n- Fragments\n- 更好的 TypeScript 支持\n\n## 安装\n\n```bash\nnpm create vite@latest my-vue-app -- --template vue\ncd my-vue-app\nnpm install\nnpm run dev\n```\n',
        category: { id: 2, name: '前端开发' },
        createTime: new Date('2024-01-01'),
        author: { username: 'admin' }
      },
      {
        id: 2,
        title: 'Spring Boot 实战',
        content: '# Spring Boot 实战\n\n## 什么是 Spring Boot\n\nSpring Boot 是 Java 后端开发的主流框架，用于快速构建生产级别的应用。\n\n## 核心特性\n\n- 自动配置\n- 嵌入式服务器\n- 生产就绪特性\n- 开箱即用的依赖管理\n\n## 安装\n\n使用 Spring Initializr 创建项目：\n\n1. 访问 https://start.spring.io/\n2. 选择项目类型、语言、版本\n3. 添加依赖\n4. 生成项目并下载\n\n```bash\n# 运行项目\n./mvnw spring-boot:run\n```\n',
        category: { id: 3, name: '后端开发' },
        createTime: new Date('2024-01-02'),
        author: { username: 'admin' }
      },
      {
        id: 3,
        title: 'React Native 开发指南',
        content: '# React Native 开发指南\n\n## 什么是 React Native\n\nReact Native 是 Facebook 开发的跨平台移动应用开发框架，使用 JavaScript 和 React 构建原生移动应用。\n\n## 核心特性\n\n- 跨平台开发\n- 原生性能\n- 热重载\n- 丰富的组件库\n\n## 安装\n\n```bash\n# 安装 Expo CLI\nnpm install -g expo-cli\n\n# 创建项目\nexpo init my-app\ncd my-app\n\n# 运行项目\nexpo start\n```\n',
        category: { id: 4, name: '移动开发' },
        createTime: new Date('2024-01-03'),
        author: { username: 'admin' }
      }
    ]
    
    // 根据当前分类筛选模拟数据
    if (currentCategory.value) {
      filteredArticles = filteredArticles.filter(article => article.category.id == currentCategory.value)
    }
    
    // 为模拟数据添加summary字段和updateTime字段并排序
    articles.value = filteredArticles.map(article => {
      const summary = removeHtmlTags(article.content).substring(0, 100) + '...'
      return {
        ...article,
        summary,
        updateTime: article.updateTime || article.createTime // 如果没有updateTime，使用createTime
      }
    }).sort((a, b) => {
      // 直接按updateTime降序排序
      const timeA = a.updateTime ? new Date(a.updateTime).getTime() : 0
      const timeB = b.updateTime ? new Date(b.updateTime).getTime() : 0
      return timeB - timeA
    })
    console.log('使用模拟数据，筛选后的文章:', articles.value)
    totalArticles.value = articles.value.length
    totalPages.value = Math.ceil(totalArticles.value / pageSize.value)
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
    return formatDate(article.updateTime)
  }
  return formatDate(article.createTime)
}

// 移除HTML标签的函数
const removeHtmlTags = (html) => {
  if (!html) return ''
  // 移除HTML标签
  let text = html.replace(/<[^>]*>/g, '')
  // 移除多余的空白字符
  text = text.replace(/\s+/g, ' ').trim()
  return text
}

// 生命周期
onMounted(() => {
  console.log('Home页面加载，用户登录状态:', userStore.isLoggedIn)
  console.log('Home页面加载，用户管理员状态:', userStore.isAdmin)
  loadCategories()
  loadArticles()
})
</script>

<style scoped>
/* 整体布局 */
.app-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
}

/* 顶部导航栏 */
.navbar {
  background-color: #ffffff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  z-index: 100;
  padding: 8px 0;
}

.navbar-container {
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.navbar-brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-link {
  display: flex;
  align-items: center;
  gap: 12px;
  text-decoration: none;
  color: #303133;
  transition: all 0.3s ease;
}

.brand-link:hover {
  color: #409EFF;
}

.brand-icon {
  color: #409EFF;
  font-size: 24px;
}

.brand-name {
  font-size: 20px;
  font-weight: 700;
}

.navbar-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

/* 主内容区域 */
.main-container {
  flex: 1;
  max-width: 1200px;
  margin: 20px auto;
  width: 100%;
}

/* 左侧分类栏 */
.sidebar {
  height: fit-content;
  position: sticky;
  top: 80px;
}

.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.sidebar-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.sidebar-stats {
  margin-bottom: 16px;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  background-color: #f0f9ff;
  border-radius: 16px;
  font-size: 12px;
  color: #303133;
  white-space: nowrap;
}

.category-tree {
  margin-top: 16px;
}

.category-node {
  margin-bottom: 4px;
}

.category-header {
  display: flex;
  align-items: center;
  padding: 10px 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  border-left: 3px solid transparent;
}

.category-header:hover {
  background-color: #ecf5ff;
  border-left-color: #409EFF;
}

.category-header.active {
  background-color: #ecf5ff;
  border-left-color: #409EFF;
  font-weight: 600;
}

.category-toggle {
  cursor: pointer;
  margin-right: 12px;
  color: #409EFF;
  transition: all 0.3s ease;
  flex-shrink: 0;
}

.category-toggle.rotated {
  transform: rotate(180deg);
}

.category-toggle-placeholder {
  width: 16px;
  margin-right: 12px;
  flex-shrink: 0;
}

.category-name {
  flex: 1;
  font-size: 14px;
  color: #303133;
  transition: all 0.3s ease;
}

.category-name:hover {
  color: #409EFF;
}

.subcategory-tree {
  margin-left: 20px;
  animation: slideDown 0.3s ease;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 右侧内容区 */
.content {
  padding: 0 20px;
}

.content-header {
  margin-bottom: 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
  margin: 0;
}

.search-container {
  flex-shrink: 0;
  min-width: 300px;
}

.search-input {
  width: 400px;
}

/* 文章容器 */
.articles-container {
  margin-bottom: 32px;
}

.article-list {
  margin-top: 8px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.article-card {
  transition: all 0.3s ease;
  border-left: 4px solid #409EFF;
  padding: 8px;
}

.article-card:hover {
  transform: translateX(8px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.article-card-content {
  width: 100%;
}

.article-card-body {
  margin-bottom: 4px;
}

.article-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 4px 0;
}

.article-title a {
  color: #303133;
  text-decoration: none;
  transition: all 0.3s ease;
}

.article-title a:hover {
  color: #409EFF;
}

.article-summary {
  font-size: 14px;
  color: #606266;
  line-height: 1.4;
  margin: 0 0 4px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.article-card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
  padding-top: 6px;
  border-top: 1px solid #f0f0f0;
}

.article-meta {
  display: flex;
  gap: 16px;
  align-items: center;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
}

.article-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.edit-btn {
  background-color: #f0f9ff;
  color: #409EFF;
}

.edit-btn:hover {
  background-color: #ecf5ff;
}

.delete-btn {
  background-color: #fef2f2;
  color: #f56c6c;
}

.delete-btn:hover {
  background-color: #fee2e2;
}

/* 分页容器 */
.pagination-container {
  margin-top: 40px;
  padding-top: 24px;
  border-top: 1px solid #e4e7ed;
  display: flex;
  justify-content: center;
}

/* 页脚 */
.footer {
  background-color: #ffffff;
  border-top: 1px solid #e4e7ed;
  margin-top: 64px;
}

.footer-container {
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
  text-align: center;
}

.footer-text {
  font-size: 14px;
  color: #606266;
  margin: 0;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .main-container {
    flex-direction: column;
  }

  .sidebar {
    width: 100%;
    position: static;
    margin-bottom: 20px;
  }

  .content {
    padding: 0;
  }

  .content-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }

  .search-container {
    width: 100%;
    min-width: unset;
  }

  .search-input {
    width: 100%;
  }

  .article-grid {
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  }
}

@media (max-width: 768px) {
  .navbar-container {
    padding: 0 16px;
  }

  .navbar-brand {
    gap: 8px;
  }

  .brand-name {
    font-size: 18px;
  }

  .navbar-actions {
    gap: 8px;
  }

  .content-header {
    margin-bottom: 20px;
  }

  .page-title {
    font-size: 20px;
  }

  .article-card {
    margin-bottom: 16px;
  }

  .pagination-container {
    margin-top: 32px;
    padding-top: 20px;
  }
}

@media (max-width: 480px) {
  .navbar-container {
    padding: 0 12px;
  }

  .brand-name {
    font-size: 16px;
  }

  .brand-icon {
    font-size: 20px;
  }

  .navbar-actions {
    gap: 6px;
  }

  .article-grid {
    grid-template-columns: 1fr;
  }
}
</style>