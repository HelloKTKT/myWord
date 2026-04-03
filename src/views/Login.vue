<template>
  <div class="container">
    <el-card class="login-form" shadow="hover">
      <template #header>
        <div class="login-header">
          <el-icon class="header-icon"><User /></el-icon>
          <h2>用户登录</h2>
        </div>
      </template>
      <el-form
        :model="form"
        :rules="rules"
        ref="loginFormRef"
        label-position="top"
        @submit.prevent="handleLogin"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            prefix-icon="User"
            :disabled="loading"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            show-password
            :disabled="loading"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            native-type="submit"
            :loading="loading"
            :disabled="loading"
            class="login-button"
          >
            登录
          </el-button>
        </el-form-item>
        <el-alert
          v-if="error"
          :title="error"
          type="error"
          show-icon
          center
          class="error-message"
        />
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import axios from 'axios'
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const form = ref({
  username: '',
  password: ''
})
const error = ref('')
const loading = ref(false)
const loginFormRef = ref(null)

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度应在2-20个字符之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少为6个字符', trigger: 'blur' }
  ]
}

// 方法
const handleLogin = async () => {
  try {
    // 表单验证
    await loginFormRef.value.validate()
    
    loading.value = true
    error.value = ''
    
    // 调用后端API登录，确保不添加Authorization头
    const response = await axios.post('/api/users/login', form.value, {
      headers: {
        'Content-Type': 'application/json'
      }
    })
    const userData = response.data
    
    // 保存用户状态
    console.log('登录成功，用户数据:', userData)
    console.log('isAdmin字段值:', userData.isAdmin)
    
    userStore.login({
      username: userData.username,
      isAdmin: userData.isAdmin,
      isLoggedIn: true
    })
    
    console.log('用户状态保存后，isAdmin值:', userStore.isAdmin)
    router.push('/')
  } catch (err) {
    if (err.name === 'Error') {
      error.value = '登录失败，请检查用户名和密码'
    }
    console.error('登录错误:', err)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  padding: 20px;
}

.login-form {
  max-width: 400px;
  width: 100%;
  margin: 0 auto;
  border-radius: 8px;
  overflow: hidden;
}

.login-header {
  display: flex;
  align-items: center;
  gap: 12px;
  justify-content: center;
}

.header-icon {
  font-size: 24px;
  color: #409EFF;
}

.login-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.login-button {
  width: 100%;
  height: 40px;
  font-size: 16px;
}

.error-message {
  margin-top: 16px;
}
</style>
