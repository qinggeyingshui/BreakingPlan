<template>
  <div class="interest-scale-container">
    <h3 class="rural-title">{{ title }}</h3>
    <div class="interest-dimensions">
      <div v-for="(dimension, index) in dimensions" :key="index" class="dimension-item" :class="{'animate-item': animate}">
        <div class="dimension-label">
          <span class="dimension-code">{{ dimension.code }}</span>
          <span class="dimension-name">{{ dimension.name }}</span>
          <div class="animal-icon mini" :class="`animal-${dimension.code.toLowerCase()}`">
            {{ dimension.emoji }}
          </div>
        </div>
        <el-progress 
          :percentage="dimension.value" 
          :color="dimension.color"
          :stroke-width="16"
          :show-text="false"
          class="rural-progress"
        />
        <span class="dimension-value">{{ dimension.value }}%</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, defineProps, onMounted, watch } from 'vue';

const props = defineProps({
  title: {
    type: String,
    default: '霍兰德兴趣测评'
  },
  values: {
    type: Object,
    default: () => ({
      R: 0, // 实用型
      I: 0, // 研究型
      A: 0, // 艺术型
      S: 0, // 社会型
      E: 0, // 企业型
      C: 0  // 常规型
    })
  }
});

const animate = ref(false);

const dimensions = ref([
  { code: 'R', name: '实用型', value: 0, color: '#e74c3c', animal: '牛', emoji: '🐂' },
  { code: 'I', name: '研究型', value: 0, color: '#3498db', animal: '猫头鹰', emoji: '🦉' },
  { code: 'A', name: '艺术型', value: 0, color: '#9b59b6', animal: '孔雀', emoji: '🦚' },
  { code: 'S', name: '社会型', value: 0, color: '#2ecc71', animal: '海豚', emoji: '🐬' },
  { code: 'E', name: '企业型', value: 0, color: '#f39c12', animal: '狮子', emoji: '🦁' },
  { code: 'C', name: '常规型', value: 0, color: '#1abc9c', animal: '蜜蜂', emoji: '🐝' }
]);

// 监听values变化，更新维度值并触发动画
watch(() => props.values, (newValues) => {
  // 先将所有值设为0
  dimensions.value.forEach(dim => dim.value = 0);
  
  // 触发动画
  animate.value = true;
  
  // 延迟更新值，产生动画效果
  setTimeout(() => {
    dimensions.value.forEach(dim => {
      dim.value = newValues[dim.code] || 0;
    });
  }, 300);
}, { deep: true, immediate: true });

onMounted(() => {
  // 组件挂载后触发一次动画
  setTimeout(() => {
    animate.value = true;
    dimensions.value.forEach(dim => {
      dim.value = props.values[dim.code] || 0;
    });
  }, 500);
});
</script>

<style scoped>
.interest-scale-container {
  background-color: #f9f6e9;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
  border: 2px solid #d9b38c;
}

.rural-title {
  color: #8b4513;
  font-size: 1.5rem;
  text-align: center;
  margin-bottom: 20px;
  font-family: 'STKaiti', 'KaiTi', serif;
  position: relative;
}

.rural-title::after {
  content: '';
  display: block;
  width: 60px;
  height: 3px;
  background-color: #d9b38c;
  margin: 8px auto;
  border-radius: 2px;
}

.interest-dimensions {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.dimension-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.dimension-label {
  width: 100px;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  position: relative;
}

.animal-icon.mini {
  position: absolute;
  right: -5px;
  top: 0;
  font-size: 1.2rem;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f0e6d2;
  border-radius: 50%;
  opacity: 0.8;
  transform: scale(0.8);
  transition: transform 0.3s ease;
}

.dimension-item:hover .animal-icon.mini {
  transform: scale(1);
}

.dimension-code {
  font-weight: bold;
  font-size: 1.2rem;
  color: #8b4513;
}

.dimension-name {
  font-size: 0.9rem;
  color: #5d4037;
}

.rural-progress {
  flex-grow: 1;
}

.dimension-value {
  width: 50px;
  text-align: right;
  font-weight: bold;
  color: #5d4037;
}

/* 动画效果 */
.animate-item {
  animation: fadeIn 0.5s ease-out forwards;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 为每个维度项添加延迟，形成级联动画效果 */
.dimension-item:nth-child(1) { animation-delay: 0.1s; }
.dimension-item:nth-child(2) { animation-delay: 0.2s; }
.dimension-item:nth-child(3) { animation-delay: 0.3s; }
.dimension-item:nth-child(4) { animation-delay: 0.4s; }
.dimension-item:nth-child(5) { animation-delay: 0.5s; }
.dimension-item:nth-child(6) { animation-delay: 0.6s; }

/* 动物特定样式 */
.animal-r { background-color: rgba(231, 76, 60, 0.2); }
.animal-i { background-color: rgba(52, 152, 219, 0.2); }
.animal-a { background-color: rgba(155, 89, 182, 0.2); }
.animal-s { background-color: rgba(46, 204, 113, 0.2); }
.animal-e { background-color: rgba(243, 156, 18, 0.2); }
.animal-c { background-color: rgba(26, 188, 156, 0.2); }
</style>
