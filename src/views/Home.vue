<template>
  <div class="home-container rural-theme">
    <div class="bamboo-scroll">
      <h1 class="rural-heading">乡村职业发展助手</h1>
      
      <div class="intro-section">
        <div class="intro-image">
          <div class="paper-cut-art">
            <!-- 剪纸风格的SVG图案 -->
            <svg width="200" height="200" viewBox="0 0 200 200">
              <path d="M100,20 C120,20 140,40 140,70 C140,90 130,100 120,110 C140,120 160,140 160,170 C160,190 140,200 100,200 C60,200 40,190 40,170 C40,140 60,120 80,110 C70,100 60,90 60,70 C60,40 80,20 100,20 Z" fill="#d9534f" />
              <path d="M100,40 C110,40 120,50 120,70 C120,85 110,90 100,95 C90,90 80,85 80,70 C80,50 90,40 100,40 Z" fill="#f9f6e9" />
              <path d="M100,110 C120,120 140,130 140,160 C140,180 120,180 100,180 C80,180 60,180 60,160 C60,130 80,120 100,110 Z" fill="#f9f6e9" />
            </svg>
          </div>
        </div>
        <div class="intro-text">
          <p>欢迎使用乡村职业发展助手，我们致力于帮助乡村青年探索适合自己的职业道路，发掘个人潜能，实现职业理想。</p>
          <p>本系统融合了传统文化元素与现代职业规划理念，为您提供专业的职业测评与智能问答服务。</p>
        </div>
      </div>
      
      <div class="feature-cards">
        <div class="feature-card" @click="goToHollandTest">
          <div class="card-icon">
            <i class="feature-icon test-icon">测</i>
          </div>
          <h3>霍兰德职业兴趣测评</h3>
          <p>通过科学的霍兰德六角模型，发现您的职业兴趣类型，找到最适合您的职业方向。</p>
          <el-button class="rural-button" type="primary">开始测评</el-button>
        </div>
        
        <div class="feature-card" @click="goToQASystem">
          <div class="card-icon">
            <i class="feature-icon qa-icon">问</i>
          </div>
          <h3>职业智能问答系统</h3>
          <p>基于职业知识图谱的智能问答系统，解答您关于职业发展的各类疑问。</p>
          <el-button class="rural-button">立即咨询</el-button>
        </div>
        
        <div class="feature-card" @click="goToDataManagement">
          <div class="card-icon">
            <i class="feature-icon data-icon">析</i>
          </div>
          <h3>测评数据可视化</h3>
          <p>查看您的测评结果分析，包括兴趣雷达图、能力成长曲线等多维度数据展示。</p>
          <el-button class="rural-button">查看数据</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router';

const router = useRouter();

function goToHollandTest() {
  router.push('/holland-test');
}

function goToQASystem() {
  router.push('/qa-system');
}

function goToDataManagement() {
  router.push('/test-result');
}
</script>

<style scoped>
.home-container {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.rural-theme {
  background-color: #f9f6e9;
  color: #5d4037;
  font-family: 'STKaiti', 'KaiTi', serif;
}

.bamboo-scroll {
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="100" height="100" viewBox="0 0 100 100"><rect width="100" height="100" fill="%23f9f6e9" opacity="0.8"/><path d="M20,0 Q25,25 20,50 Q15,75 20,100" stroke="%23a5d6a7" fill="none" stroke-width="2"/><path d="M40,0 Q45,25 40,50 Q35,75 40,100" stroke="%23a5d6a7" fill="none" stroke-width="2"/><path d="M60,0 Q65,25 60,50 Q55,75 60,100" stroke="%23a5d6a7" fill="none" stroke-width="2"/><path d="M80,0 Q85,25 80,50 Q75,75 80,100" stroke="%23a5d6a7" fill="none" stroke-width="2"/></svg>');
  border: 2px solid #d9b38c;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  position: relative;
  overflow: hidden;
}

.rural-heading {
  color: #8b4513;
  text-align: center;
  font-size: 2.5rem;
  margin-bottom: 2rem;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.1);
  position: relative;
}

.rural-heading::after {
  content: '';
  display: block;
  width: 100px;
  height: 3px;
  background-color: #d9b38c;
  margin: 10px auto;
  border-radius: 3px;
}

.intro-section {
  display: flex;
  align-items: center;
  margin-bottom: 3rem;
  flex-wrap: wrap;
}

.intro-image {
  flex: 1;
  min-width: 200px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.paper-cut-art {
  width: 200px;
  height: 200px;
  margin: 0 auto;
}

.intro-text {
  flex: 2;
  min-width: 300px;
  padding: 0 20px;
  font-size: 1.1rem;
  line-height: 1.8;
}

.feature-cards {
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 20px;
}

.feature-card {
  flex: 1;
  min-width: 250px;
  background-color: rgba(255, 255, 255, 0.7);
  border: 1px solid #d9b38c;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  transition: transform 0.3s, box-shadow 0.3s;
  cursor: pointer;
}

.feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

.card-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto 15px;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f0e6d2;
  border-radius: 50%;
  border: 2px solid #d9b38c;
}

.feature-icon {
  font-size: 2.5rem;
  font-weight: bold;
  color: #8b4513;
  font-style: normal;
}

.test-icon {
  color: #d9534f;
}

.qa-icon {
  color: #5bc0de;
}

.data-icon {
  color: #5cb85c;
}

.feature-card h3 {
  color: #8b4513;
  margin-bottom: 10px;
}

.feature-card p {
  margin-bottom: 20px;
  color: #5d4037;
}

.rural-button {
  background-color: #d9b38c;
  color: #fff;
  border: none;
  border-radius: 4px;
  padding: 8px 16px;
  font-family: 'STKaiti', 'KaiTi', serif;
  transition: background-color 0.3s;
}

.rural-button:hover {
  background-color: #c19a78;
}

@media (max-width: 768px) {
  .intro-section {
    flex-direction: column;
  }
  
  .intro-image, .intro-text {
    width: 100%;
    margin-bottom: 20px;
  }
  
  .feature-cards {
    flex-direction: column;
  }
  
  .feature-card {
    width: 100%;
    margin-bottom: 20px;
  }
}
</style>