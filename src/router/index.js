import { createRouter, createWebHashHistory } from 'vue-router'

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

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

export default router