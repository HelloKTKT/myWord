import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import { createPinia } from 'pinia'
import App from './App.vue'
import './style.css'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import { useUserStore } from './stores/user'
import axios from 'axios'

// 路由配置
const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('./views/Home.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('./views/Login.vue')
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('./views/Admin.vue')
  },
  {
    path: '/article/:id',
    name: 'Article',
    component: () => import('./views/Article.vue')
  },
  {
    path: '/edit/:id',
    name: 'Edit',
    component: () => import('./views/Edit.vue')
  },
  {
    path: '/new',
    name: 'New',
    component: () => import('./views/Edit.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const pinia = createPinia()
const app = createApp(App)

// 初始化用户状态
app.use(pinia)
const userStore = useUserStore()
userStore.init()

// 添加Axios请求拦截器，在每次请求时添加Authorization头
axios.interceptors.request.use(config => {
  if (userStore.isLoggedIn && userStore.token) {
    config.headers.Authorization = `Bearer ${userStore.token}`
  }
  return config
})

app.use(router)
app.use(ElementPlus)
app.mount('#app')
