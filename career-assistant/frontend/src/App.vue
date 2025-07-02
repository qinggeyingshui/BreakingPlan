<script setup>
import * as echarts from 'echarts'
import { provide } from 'vue'

// 提供 echarts 给子组件使用
provide('echarts', echarts)
</script>

<template>
  <router-view />
</template>

<style scoped>
/* 响应式字体大小设置 */
@media (min-width: 1200px) {
  html { font-size: 18px; }
}
@media (min-width: 1000px) {
  html { font-size: 16px; }
}
@media (min-width: 960px) {
  html { font-size: 15px; }
}
@media (min-width: 920px) {
  html { font-size: 14px; }
}
@media (min-width: 880px) {
  html { font-size: 13px; }
}
@media (min-width: 768px) {
  html { font-size: 12px; }
}
@media (max-width: 768px) {
  html { font-size: 11px; }
}
</style>