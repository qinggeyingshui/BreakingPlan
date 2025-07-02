import { createRouter, createWebHashHistory, createWebHistory } from 'vue-router'
import { getPlatformConfig } from '../utils/platform.ts'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/holland-test',
    name: 'HollandTest',
    component: () => import('../views/HollandTest.vue')
  },
  {
    path: '/test-result',
    name: 'TestResult',
    component: () => import('../views/TestResult.vue')
  },
  {
    path: '/qa-system',
    name: 'QASystem',
    component: () => import('../views/QASystem.vue')
  }
]

// 根据运行环境选择路由模式
// 使用平台检测工具来决定路由模式
const platformConfig = getPlatformConfig()
const routerHistory = platformConfig.routerMode === 'hash'
  ? createWebHashHistory() 
  : createWebHistory()

const router = createRouter({
  history: routerHistory,
  routes
})

export default router
