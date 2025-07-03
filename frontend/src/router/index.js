import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'LandingPage',
    component: () => import('../views/LandingPage.vue')
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/enter',
    name: 'Enter',
    component: () => import('../views/Enter.vue')
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/Login.vue')
  },
 
  {
    path: '/register',
    name: 'register',
    component: () => import('../views/Register.vue')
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
  history: createWebHistory(),
  routes
})

export default router