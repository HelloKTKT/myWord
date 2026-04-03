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
          <router-link to="/">
            <el-button type="primary" :icon="ArrowLeft">返回首页</el-button>
          </router-link>
          <router-link to="/new">
            <el-button type="primary" :icon="Plus">新建文档</el-button>
          </router-link>
          <el-button type="danger" :icon="Switch" @click="logout">退出登录</el-button>
        </div>
      </div>
    </el-header>
    
    <!-- 主内容区域 -->
    <el-container class="main-container">
      <!-- 左侧菜单 -->
      <el-aside width="200px" class="sidebar">
        <el-card shadow="hover">
          <template #header>
            <div class="sidebar-header">
              <h3>管理中心</h3>
            </div>
          </template>
          <div class="category-tree">
            <div v-for="menu in adminMenus" :key="menu.path" class="category-node">
              <div 
                class="category-header"
                :class="{ 'active': menu.path == activeMenu }"
                @click="navigateTo(menu.path)"
              >
                <component :is="menu.icon" class="menu-icon" />
                <span class="category-name">{{ menu.name }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-aside>
      
      <!-- 右侧内容区 -->
      <el-main class="content">
        <!-- 页面标题 -->
        <div class="content-header">
          <h2 class="page-title">{{ currentTitle }}</h2>
        </div>
        
        <!-- 用户管理模块 -->
        <el-card v-if="activeMenu === '/admin/users'" shadow="hover" class="admin-section">
          <template #header>
            <div class="section-header">
              <el-icon><User /></el-icon>
              <h3>用户管理</h3>
            </div>
          </template>
          
          <!-- 添加用户 -->
          <el-collapse class="add-user-form">
            <el-collapse-item title="添加用户" name="1">
              <el-form
                :model="newUser"
                :rules="userRules"
                ref="userFormRef"
                label-position="top"
                @submit.prevent="addUser"
              >
                <el-form-item label="用户名" prop="username">
                  <el-input v-model="newUser.username" placeholder="请输入用户名" :prefix-icon="User" />
                </el-form-item>
                <el-form-item label="角色" prop="isAdmin">
                  <el-select v-model="newUser.isAdmin" placeholder="请选择角色">
                    <el-option label="普通用户" :value="false" />
                    <el-option label="管理员" :value="true" />
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" native-type="submit" :icon="Plus">添加用户</el-button>
                </el-form-item>
              </el-form>
            </el-collapse-item>
          </el-collapse>
          
          <!-- 编辑用户 -->
          <el-collapse v-if="editingUser" class="edit-user-form">
            <el-collapse-item title="编辑用户" name="2">
              <el-form
                :model="editingUser"
                :rules="editUserRules"
                ref="editUserFormRef"
                label-position="top"
                @submit.prevent="updateUser"
              >
                <el-form-item label="用户名" prop="username">
                  <el-input v-model="editingUser.username" placeholder="请输入用户名" :prefix-icon="User" />
                </el-form-item>
                <el-form-item label="角色" prop="isAdmin">
                  <el-select v-model="editingUser.isAdmin" placeholder="请选择角色">
                    <el-option label="普通用户" :value="false" />
                    <el-option label="管理员" :value="true" />
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" native-type="submit" :icon="Edit">更新用户</el-button>
                  <el-button type="info" @click="cancelEditUser" :icon="Close">取消</el-button>
                </el-form-item>
              </el-form>
            </el-collapse-item>
          </el-collapse>
          
          <!-- 用户列表 -->
          <div class="user-list">
            <h3>用户列表</h3>
            <el-table :data="users" style="width: 100%">
              <el-table-column prop="username" label="用户名" width="200" />
              <el-table-column label="角色" width="120">
                <template #default="scope">
                  <el-tag :type="scope.row.isAdmin ? 'danger' : 'success'">
                    {{ scope.row.isAdmin ? '管理员' : '普通用户' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="320">
                <template #default="scope">
                  <el-button type="primary" size="small" :icon="Edit" @click="editUser(scope.row)">编辑</el-button>
                  <el-button type="warning" size="small" :icon="Key" @click="resetPassword(scope.row.id, scope.row.username)">重置密码</el-button>
                  <el-button type="danger" size="small" :icon="Delete" @click="deleteUser(scope.row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>

        <!-- 分类管理模块 -->
        <el-card v-if="activeMenu === '/admin/categories'" shadow="hover" class="admin-section">
          <template #header>
            <div class="section-header">
              <el-icon><Folder /></el-icon>
              <h3>分类管理</h3>
            </div>
          </template>
          
          <!-- 添加分类 -->
          <el-collapse class="add-category-form">
            <el-collapse-item title="添加分类" name="1">
              <el-form
                :model="newCategory"
                :rules="categoryRules"
                ref="categoryFormRef"
                label-position="top"
                @submit.prevent="addCategory"
              >
                <el-form-item label="分类名称" prop="name">
                  <el-input v-model="newCategory.name" placeholder="请输入分类名称" :prefix-icon="Folder" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" native-type="submit" :icon="Plus">添加分类</el-button>
                </el-form-item>
              </el-form>
            </el-collapse-item>
          </el-collapse>
          
          <!-- 编辑分类 -->
          <el-collapse v-if="editingCategory" class="edit-category-form">
            <el-collapse-item title="编辑分类" name="2">
              <el-form
                :model="editingCategory"
                :rules="categoryRules"
                ref="editCategoryFormRef"
                label-position="top"
                @submit.prevent="updateCategory"
              >
                <el-form-item label="分类名称" prop="name">
                  <el-input v-model="editingCategory.name" placeholder="请输入分类名称" :prefix-icon="Folder" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" native-type="submit" :icon="Edit">更新分类</el-button>
                  <el-button type="info" @click="cancelEdit" :icon="Close">取消</el-button>
                </el-form-item>
              </el-form>
            </el-collapse-item>
          </el-collapse>
          
          <!-- 分类列表 -->
          <div class="category-list">
            <h3>分类列表</h3>
            <el-table :data="categories" style="width: 100%" class="category-table">
              <el-table-column prop="name" label="分类名称" min-width="200" />
              <el-table-column label="操作" width="180" fixed="right">
                <template #default="scope">
                  <el-button type="primary" size="small" :icon="Edit" @click="editCategory(scope.row)">编辑</el-button>
                  <el-button type="danger" size="small" :icon="Delete" @click="deleteCategory(scope.row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>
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
  User,
  Folder,
  ArrowLeft,
  Plus,
  Switch,
  Edit,
  Delete,
  Close,
  Key
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const users = ref([])
const newUser = ref({
  username: '',
  password: '',
  isAdmin: false
})

// 表单引用
const userFormRef = ref(null)
const editUserFormRef = ref(null)
const categoryFormRef = ref(null)
const editCategoryFormRef = ref(null)

// 表单验证规则
const userRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }]
}

const editUserRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }]
}

const categoryRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

// 菜单相关
const activeMenu = ref('/admin/users') // 默认激活用户管理

// 分类相关
const categories = ref([])
const newCategory = ref({
  name: ''
})
const editingCategory = ref(null)

// 响应式数据：管理员菜单列表
const adminMenus = ref([
  { id: 1, name: '用户管理', path: '/admin/users', icon: User, requireAdmin: false },
  { id: 2, name: '分类管理', path: '/admin/categories', icon: Folder, requireAdmin: true }
])

// 计算属性：当前页面标题
const currentTitle = computed(() => {
  const menu = adminMenus.value.find(m => m.path === activeMenu.value)
  return menu ? menu.name : '管理中心'
})

// 方法：导航到指定菜单
const navigateTo = (path) => {
  activeMenu.value = path
}

// 方法：退出登录
const logout = () => {
  userStore.logout()
  router.push('/login')
}

// 用户管理方法
const addUser = async () => {
  if (!userFormRef.value) return
  
  try {
    await userFormRef.value.validate()
    // 设置默认密码为abc123
    const userData = {
      ...newUser.value,
      password: 'abc123'
    }
    // 调用API添加用户
    const response = await axios.post('/api/users/register', userData)
    // 重新加载用户列表
    loadUsers()
    // 重置表单
    newUser.value = {
      username: '',
      isAdmin: false
    }
    ElMessage.success('添加用户成功，默认密码为：abc123')
  } catch (err) {
    console.error('添加用户失败:', err)
    if (err.name !== 'Error') {
      return
    }
    ElMessage.error('添加用户失败，请稍后重试')
  }
}

const editingUser = ref(null)

const editUser = (user) => {
  editingUser.value = { ...user }
}

const deleteUser = async (userId) => {
  try {
    // 调用API删除用户
    await axios.delete(`/api/users/${userId}`)
    // 重新加载用户列表
    loadUsers()
    ElMessage.success('删除用户成功')
  } catch (err) {
    console.error('删除用户失败:', err)
    ElMessage.error('删除用户失败，请稍后重试')
  }
}

const updateUser = async () => {
  if (!editUserFormRef.value) return
  
  try {
    await editUserFormRef.value.validate()
    // 准备用户数据
    const userData = {
      username: editingUser.value.username,
      isAdmin: editingUser.value.isAdmin
    }
    // 调用API更新用户
    const response = await axios.put(`/api/users/${editingUser.value.id}`, userData)
    // 重新加载用户列表
    loadUsers()
    // 取消编辑
    cancelEditUser()
    ElMessage.success('更新用户成功')
  } catch (err) {
    console.error('更新用户失败:', err)
    if (err.name !== 'Error') {
      return
    }
    ElMessage.error('更新用户失败，请稍后重试')
  }
}

const cancelEditUser = () => {
  editingUser.value = null
}

const resetPassword = async (userId, username) => {
  try {
    // 准备重置密码数据，默认密码为abc123
    const resetData = {
      password: 'abc123'
    }
    // 调用API重置密码
    const response = await axios.put(`/api/users/${userId}/reset-password`, resetData)
    // 显示重置成功消息，包含默认密码
    ElMessage.success(`用户 ${username} 的密码已重置为：abc123`)
  } catch (err) {
    console.error('重置密码失败:', err)
    ElMessage.error('重置密码失败，请稍后重试')
  }
}

// 分类管理方法
const addCategory = async () => {
  if (!categoryFormRef.value) return
  
  try {
    await categoryFormRef.value.validate()
    // 准备分类数据
    const categoryData = {
      name: newCategory.value.name
    }
    // 调用API添加分类
    const response = await axios.post('/api/categories', categoryData)
    // 重新加载分类列表
    loadCategories()
    // 重置表单
    newCategory.value = {
      name: ''
    }
    ElMessage.success('添加分类成功')
  } catch (err) {
    console.error('添加分类失败:', err)
    if (err.name !== 'Error') {
      return
    }
    ElMessage.error('添加分类失败，请稍后重试')
  }
}

const editCategory = (category) => {
  editingCategory.value = { ...category }
}

const updateCategory = async () => {
  if (!editCategoryFormRef.value) return
  
  try {
    await editCategoryFormRef.value.validate()
    // 准备分类数据
    const categoryData = {
      name: editingCategory.value.name
    }
    // 调用API更新分类
    const response = await axios.put(`/api/categories/${editingCategory.value.id}`, categoryData)
    // 重新加载分类列表
    loadCategories()
    // 取消编辑
    cancelEdit()
    ElMessage.success('更新分类成功')
  } catch (err) {
    console.error('更新分类失败:', err)
    if (err.name !== 'Error') {
      return
    }
    ElMessage.error('更新分类失败，请稍后重试')
  }
}

const cancelEdit = () => {
  editingCategory.value = null
}

const deleteCategory = async (categoryId) => {
  try {
    // 调用API删除分类
    await axios.delete(`/api/categories/${categoryId}`)
    // 重新加载分类列表
    loadCategories()
    ElMessage.success('删除分类成功')
  } catch (err) {
    console.error('删除分类失败:', err)
    ElMessage.error('删除分类失败，请稍后重试')
  }
}

// 加载数据方法
const loadUsers = async () => {
  try {
    // 调用API获取用户列表
    const response = await axios.get('/api/users')
    users.value = response.data
  } catch (err) {
    console.error('获取用户列表失败:', err)
    // 使用模拟数据作为 fallback
    users.value = [
      { id: 1, username: 'admin', isAdmin: true },
      { id: 2, username: 'user', isAdmin: false }
    ]
  }
}

const loadCategories = async () => {
  try {
    // 调用API获取分类列表
    const response = await axios.get('/api/categories')
    categories.value = response.data
  } catch (err) {
    console.error('获取分类列表失败:', err)
    // 使用模拟数据作为 fallback
    categories.value = [
      { id: 1, name: '技术文档' },
      { id: 2, name: '产品管理' },
      { id: 3, name: '公司制度' }
    ]
  }
}

// 生命周期
onMounted(async () => {
  // 检查是否为管理员
  if (!userStore.isAdmin) {
    router.push('/')
    return
  }
  // 加载数据
  await loadUsers()
  await loadCategories()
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

/* 左侧菜单 */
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
  gap: 8px;
}

.menu-icon {
  font-size: 16px;
  color: #409EFF;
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

.category-name {
  flex: 1;
  font-size: 14px;
  color: #303133;
  transition: all 0.3s ease;
}

.category-name:hover {
  color: #409EFF;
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

/* 管理区域 */
.admin-section {
  margin-bottom: 32px;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

/* 表单样式 */
.add-user-form,
.add-category-form {
  margin-bottom: 24px;
}

/* 用户列表 */
.user-list {
  margin-top: 24px;
}

.user-list h3 {
  margin-bottom: 16px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

/* 分类列表 */
.category-list {
  margin-top: 24px;
}

.category-list h3 {
  margin-bottom: 16px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.category-actions {
  display: flex;
  gap: 8px;
}

.category-table {
  border: 1px solid #ebeef5;
  border-radius: 4px;
  overflow: hidden;
}

.category-table :deep(.el-table__row:hover) {
  background-color: #f5f7fa;
}

.category-table :deep(.el-table__header-wrapper) {
  background-color: #fafafa;
}

.category-table :deep(.el-table__header th) {
  font-weight: 600;
  color: #303133;
}

.category-table :deep(.el-table__body tr) {
  transition: all 0.3s ease;
}

.category-table :deep(.el-table__body tr:hover) {
  background-color: #f5f7fa;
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

  .admin-section {
    margin-bottom: 24px;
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
}
</style>
