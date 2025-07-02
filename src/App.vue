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
.logo {
  height: 6em;
  padding: 1.5em;
  will-change: filter;
  transition: filter 300ms;
}
.logo:hover {
  filter: drop-shadow(0 0 2em #646cffaa);
}
.logo.vue:hover {
  filter: drop-shadow(0 0 2em #42b883aa);
}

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

<script>
import * as echarts from 'echarts'
import {provide} from 'vue'

export default {
  name: 'App',
  setup() {
    provide('echarts', echarts) //provide
  },
}
</script>
