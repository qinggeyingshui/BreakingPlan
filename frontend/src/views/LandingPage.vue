<template>
  <div class="landing-page">
    <!-- 第一页：Hero Section -->
    <section class="page-section hero-section">
      <div class="hero-container">
        <div class="hero-content">
          <div class="hero-text">
            <h1 class="hero-title animate-fade-in">
              <span class="typewriter-text">{{ displayedTitle }}</span>
              <span class="cursor" :class="{ 'blink': showCursor }">|</span>
            </h1>
            <p class="hero-subtitle animate-fade-in-delay" v-show="showSubtitle">
              基于霍兰德兴趣模型的智能职业发展助手
            </p>
            <p class="hero-description animate-fade-in-delay-2" v-show="showDescription">
              融合传统文化与现代科技，为乡村青年提供专业的职业规划服务
            </p>
            <div class="hero-buttons animate-fade-in-delay-3" v-show="showButtons">
              <el-button type="primary" size="large" class="cta-button" @click="startTest">
                <el-icon><Star /></el-icon>
                在线体验
              </el-button>
              <el-button size="large" class="secondary-button" @click="scrollToVideo">
                <el-icon><VideoPlay /></el-icon>
                下载windows
              </el-button>
            </div>
          </div>
          
          <!-- <div class="hero-visual">
            <div class="scrolling-container">
              <div class="scrolling-content" :style="{ transform: `translateX(-${scrollOffset}%)` }">
                <div class="scrolling-row" v-for="(row, rowIndex) in scrollingRows" :key="rowIndex">
                  <div class="scrolling-item" v-for="(item, itemIndex) in row" :key="`${rowIndex}-${itemIndex}`">
                    {{ item }}
                  </div>
                </div>
              </div>
            </div>
          </div> -->
        </div>
      </div>
      
      <div class="scroll-indicator" @click="scrollToNextSection">
        <span class="scroll-text">向下滑动探索更多</span>
        <div class="arrow-down"></div>
      </div>
    </section>


  <section class="page-section scrolling-text-section">
  

  <div class="scrolling-rows-container">
    <!-- 第一行：从左向右 -->
     
 <div style="text-align: center; margin-bottom: 100px;">
  <h1 style="color: white; text-align: center; margin: 0 auto; width: fit-content;">
  基于兴趣模型的智能职业发展
</h1>

</div>
    <div class="scrolling-row row-1">
      <div class="scrolling-content" :style="{ transform: `translateX(-${row1Offset}px)` }">
        <div v-for="(text, index) in repeatedTexts" :key="'row1-'+index" class="scrolling-text-item">
          {{ text }}
        </div>
      </div>
    </div>
    
    <!-- 第二行：从右向左 -->
    <div class="scrolling-row row-2">
      <div class="scrolling-content" :style="{ transform: `translateX(-${row2Offset}px)` }">
        <div v-for="(text, index) in repeatedTexts" :key="'row2-'+index" class="scrolling-text-item">
          {{ text }}
        </div>
      </div>
    </div>
    
    <!-- 第三行：从左向右 -->
    <div class="scrolling-row row-3">
      <div class="scrolling-content" :style="{ transform: `translateX(-${row3Offset}px)` }">
        <div v-for="(text, index) in repeatedTexts" :key="'row3-'+index" class="scrolling-text-item">
          {{ text }}
        </div>
      </div>
    </div>
  </div>
   <div class="scroll-indicator" @click="scrollToNextSection">
        <span class="scroll-text">向下滑动探索更多</span>
        <div class="arrow-down"></div>
      </div>
</section>




    <!-- 第一个Video Section：视频在左 -->
    <section class="page-section video-section video-left" ref="videoSection">
      <div class="video-container">
        <div class="video-content">
          <div class="video-player">
            <video 
              ref="demoVideo"
              class="demo-video" 
              :poster="'/api/placeholder/600/400'"
              controls
              preload="metadata"
            >
              <source src="../assets/demo.mp4" type="video/mp4">
              您的浏览器不支持视频播放。
            </video>
          </div>
          <div class="video-description">
            <h2>智能职业测评</h2>
            <p>基于霍兰德职业兴趣理论，通过科学的测评方法，帮助您深入了解自己的职业兴趣和能力特长。</p>
            <ul class="video-features">
              <li>完整的霍兰德职业兴趣测评流程</li>
              <li>详细的职业分析报告解读</li>
              <li>个性化职业推荐系统</li>
              <li>乡村特色职业数据库</li>
            </ul>
            <el-button type="primary" size="large" @click="startTest">
              立即体验
            </el-button>
          </div>
        </div>
      </div>
    </section>

    <!-- 第二个Video Section：视频在右 -->
    <section class="page-section video-section video-right">
      <div class="video-container">
        <div class="video-content">
        
          <div class="video-player">
            <video 
              ref="demoVideo"
              class="demo-video" 
              :poster="'/api/placeholder/600/400'"
              controls
              preload="metadata"
            >
              <source src="../assets/demo.mp4" type="video/mp4">
              您的浏览器不支持视频播放。
            </video>
          </div>
            <div class="video-description">
            <h2>AI智能问答</h2>
            <p>24小时在线的智能职业顾问，为您提供专业的职业规划建议和实时答疑服务。</p>
            <ul class="video-features">
              <li>智能对话式职业咨询</li>
              <li>实时职业问题解答</li>
              <li>个性化建议推荐</li>
              <li>专业知识库支持</li>
            </ul>
            <el-button type="primary" size="large" @click="startTest">
              立即体验
            </el-button>
          </div>
        </div>
      </div>
    </section>

    <!-- 第三个Video Section：视频在左 -->
    <section class="page-section video-section video-left">
      <div class="video-container">
        <div class="video-content">
          <div class="video-player">
            <video 
              ref="demoVideo"
              class="demo-video" 
              :poster="'/api/placeholder/600/400'"
              controls
              preload="metadata"
            >
              <source src="../assets/demo.mp4" type="video/mp4">
              您的浏览器不支持视频播放。
            </video>
          </div>
          <div class="video-description">
            <h2>数据可视化分析</h2>
            <p>通过直观的图表和数据分析，让您更清晰地了解自己的职业兴趣分布和发展潜力。</p>
            <ul class="video-features">
              <li>多维度兴趣分析图表</li>
              <li>职业匹配度可视化</li>
              <li>能力发展雷达图</li>
              <li>个人成长轨迹追踪</li>
            </ul>
            <el-button type="primary" size="large" @click="startTest">
              立即体验
            </el-button>
          </div>
        </div>
      </div>
    </section>

    <!-- 第四个Video Section：视频在右 -->
    <section class="page-section video-section video-right">
      <div class="video-container">
        <div class="video-content">
         
          <div class="video-player">
            <video 
              ref="demoVideo"
              class="demo-video" 
              :poster="'/api/placeholder/600/400'"
              controls
              preload="metadata"
            >
              <source src="../assets/demo.mp4" type="video/mp4">
              您的浏览器不支持视频播放。
            </video>
          </div>
           <div class="video-description">
            <h2>乡村职业发展</h2>
            <p>专注于乡村地区的职业发展机会，结合当地特色和政策支持，为乡村青年提供更多发展可能。</p>
            <ul class="video-features">
              <li>乡村特色职业推荐</li>
              <li>创业政策解读</li>
              <li>技能培训资源</li>
              <li>就业机会匹配</li>
            </ul>
            <el-button type="primary" size="large" @click="startTest">
              立即体验
            </el-button>
          </div>
        </div>
      </div>
    </section>


    <!-- 第三页：Features Section -->
    <section class="page-section features-section">
      <div class="container">
        <h2 class="section-title">核心功能</h2>
        <div class="features-grid">
          <div class="feature-card" v-for="(feature, index) in features" :key="index">
            <div class="feature-icon">
              <el-icon :size="40">{{ feature.icon }}</el-icon>
            </div>
            <h3>{{ feature.title }}</h3>
            <p>{{ feature.description }}</p>
            <el-button text class="feature-link" @click="feature.action">
              了解更多 <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </section>

    
    <!-- <section class="page-section contact-section">
      <div class="container">
        <h2 class="section-title">联系我们</h2>
        <div class="contact-content">
          <div class="contact-form">
            <el-form :model="contactForm" :rules="contactRules" ref="contactFormRef">
              <el-form-item label="姓名" prop="name">
                <el-input v-model="contactForm.name" placeholder="请输入您的姓名"></el-input>
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="contactForm.email" placeholder="请输入您的邮箱"></el-input>
              </el-form-item>
              <el-form-item label="电话" prop="phone">
                <el-input v-model="contactForm.phone" placeholder="请输入您的电话"></el-input>
              </el-form-item>
              <el-form-item label="留言" prop="message">
                <el-input 
                  v-model="contactForm.message" 
                  type="textarea" 
                  :rows="4" 
                  placeholder="请输入您的留言内容"
                ></el-input>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="submitContactForm">提交</el-button>
              </el-form-item>
            </el-form>
          </div>
          <div class="contact-info">
            <h3>联系方式</h3>
            <div class="info-item">
              <el-icon><Location /></el-icon>
              <span>北京市海淀区中关村南大街5号</span>
            </div>
            <div class="info-item">
              <el-icon><Phone /></el-icon>
              <span>010-12345678</span>
            </div>
            <div class="info-item">
              <el-icon><Message /></el-icon>
              <span>contact@trae.com</span>
            </div>
            <div class="social-links">
              <el-button circle @click="openLink('https://weibo.com')">
                <el-icon><SvgIcon name="weibo" /></el-icon>
              </el-button>
              <el-button circle @click="openLink('https://weixin.qq.com')">
                <el-icon><SvgIcon name="wechat" /></el-icon>
              </el-button>
              <el-button circle @click="openLink('https://github.com')">
                <el-icon><SvgIcon name="github" /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </section> -->

    <!-- 修改后的Contact Section -->
<section class="contact-footer">
  <div class="footer-container">
    <!-- <h2 class="section-title">联系我们</h2> -->
    <div class="contact-content">
      <div class="contact-form">
        <el-form :model="contactForm" :rules="contactRules" ref="contactFormRef">
          <div class="form-grid">
            <el-form-item label="姓名" prop="name" class="form-item">
              <el-input v-model="contactForm.name" placeholder="您的姓名"></el-input>
            </el-form-item>
            <el-form-item label="邮箱" prop="email" class="form-item">
              <el-input v-model="contactForm.email" placeholder="您的邮箱"></el-input>
            </el-form-item>
            <el-form-item label="电话" prop="phone" class="form-item">
              <el-input v-model="contactForm.phone" placeholder="您的电话"></el-input>
            </el-form-item>
          </div>
          <el-form-item label="留言" prop="message" class="message-item">
            <el-input 
              v-model="contactForm.message" 
              type="textarea" 
              :rows="5"
              placeholder="请留下您的宝贵意见或问题..."
            ></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="submitContactForm" class="submit-btn">
              发送留言 <el-icon><Message /></el-icon>
            </el-button>
          </el-form-item>
        </el-form>
      </div>
      <div class="contact-info">
        
        <div class="info-card">
          <h3 style="margin-bottom: 20px;">快速联系</h3>
          <div class="info-item">
            <div class="info-icon">
              <el-icon><Location /></el-icon>
            </div>
            <div class="info-text">
              <h4>办公地址</h4>
              <p>上海市同济大学</p>
            </div>
          </div>
          <div class="info-item">
            <div class="info-icon">
              <el-icon><Phone /></el-icon>
            </div>
            <div class="info-text">
              <h4>联系电话</h4>
              <p>010-12345678</p>
            </div>
          </div>
          <div class="info-item">
            <div class="info-icon">
              <el-icon><Message /></el-icon>
            </div>
            <div class="info-text">
              <h4>电子邮箱</h4>
              <p>contact@tongji.edu.cn</p>
            </div>
          </div>
        </div>
        <div class="social-links">
          <!-- <div class="social-title">关注我们</div> -->
           <h3 style="margin-bottom: 20px;">关注我们</h3>
          <div class="social-buttons">
            <el-button circle class="social-btn weibo" @click="openLink('https://weibo.com')">
              <img src="../assets/微博.svg" style="width: 50px; height: 50px;" />
            </el-button>
            <el-button circle class="social-btn wechat" @click="openLink('https://weixin.qq.com')">
               <img src="../assets/微信.svg" style="width: 50px; height: 50px;" />
            </el-button>
            <el-button circle class="social-btn github" @click="openLink('https://github.com')">
               <img src="../assets/github.svg" style="width: 50px; height: 50px;" />
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</section>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { 
  Star, 
  VideoPlay, 
  ArrowRight,
  Location,
  Phone,
  Message
} from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';

const router = useRouter();

// 响应式数据
const textscrollOffset = ref(0);

// 打字机效果相关变量
const displayedTitle = ref('');
const showCursor = ref(true);
const showSubtitle = ref(false);
const showDescription = ref(false);
const showButtons = ref(false);
const fullTitle = '让职业规划更智能';

const scrollingTexts = ref([
  '职业规划', '智能测评', '乡村发展', 
  '人才振兴', '兴趣分析', '能力评估',
  '岗位匹配', '创业指导', '政策解读'
]);

// 重复文本数组以确保有足够的滚动内容
const repeatedTexts = ref([]);



const contactForm = ref({
  name: '',
  email: '',
  phone: '',
  message: ''
});

const contactRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: ['blur', 'change'] }
  ],
  message: [{ required: true, message: '请输入留言内容', trigger: 'blur' }]
};

const features = [
  {
    icon: '🧭',
    title: '霍兰德职业测评',
    description: '科学的职业兴趣测评，帮您发现最适合的职业方向',
    action: () => router.push('/holland-test')
  },
  {
    icon: '🤖',
    title: '智能问答助手',
    description: '24小时在线的职业规划顾问，解答您的职业疑问',
    action: () => router.push('/qa-system')
  },
  {
    icon: '📊',
    title: '数据可视化分析',
    description: '直观的图表展示您的职业兴趣和能力分析结果',
    action: () => router.push('/test-result')
  },
  {
    icon: '🌾',
    title: '乡村职业库',
    description: '丰富的乡村职业信息库，了解各种职业发展前景',
    action: () => ElMessage.info('功能开发中，敬请期待')
  }
];

// 方法
const startTest = () => {
  router.push('/enter');
};

const scrollToVideo = () => {
  // const videoSection = document.querySelector('.video-section');
  // videoSection.scrollIntoView({ behavior: 'smooth' });
  const link = document.createElement('a');
  link.href = new URL('../assets/demo.zip', import.meta.url).href; // 获取打包后的路径
  link.download = 'demo.zip'; // 设置下载文件名
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
};

// 滚动到下一个section
const scrollToNextSection = () => {
  const nextSection = document.querySelector('.scrolling-text-section');
  if (nextSection) {
    nextSection.scrollIntoView({ behavior: 'smooth' });
  }
};

// 打字机效果
const startTypewriter = () => {
  let index = 0;
  const typeInterval = setInterval(() => {
    if (index < fullTitle.length) {
      displayedTitle.value += fullTitle[index];
      index++;
    } else {
      clearInterval(typeInterval);
      // 停止光标闪烁
      setTimeout(() => {
        showCursor.value = false;
        // 显示副标题
        setTimeout(() => {
          showSubtitle.value = true;
          // 显示描述
          setTimeout(() => {
            showDescription.value = true;
            // 显示按钮
            setTimeout(() => {
              showButtons.value = true;
            }, 500);
          }, 500);
        }, 300);
      }, 500);
    }
  }, 150); // 每150ms显示一个字符
};

const submitContactForm = () => {
  ElMessage.success('提交成功！我们会尽快与您联系');
  contactForm.value = {
    name: '',
    email: '',
    phone: '',
    message: ''
  };
};

const openLink = (url) => {
  window.open(url, '_blank');
};

// 自动滚动逻辑

const row1Offset = ref(0);
const row2Offset = ref(0);
const row3Offset = ref(0);

let timer1 = null;
let timer2 = null;
let timer3 = null;

const startTextScrolling = () => {
  // 创建重复的文本数组，确保有足够的内容进行无缝滚动
  const baseTexts = scrollingTexts.value;
  repeatedTexts.value = [
    ...baseTexts, ...baseTexts, ...baseTexts, 
    ...baseTexts, ...baseTexts, ...baseTexts
  ];
  
  console.log('开始初始化滚动', {
    originalTexts: baseTexts,
    repeatedCount: repeatedTexts.value.length
  });
  
  // 计算滚动范围
  const itemWidth = 220; // 每个文本项的宽度（包括边距）
  const totalWidth = repeatedTexts.value.length * itemWidth;
  const scrollRange = totalWidth;
  
  // 初始化偏移量
  row1Offset.value = 0;
  row2Offset.value = 0; // 第二行从左侧开始
  row3Offset.value = 0;
  
  // 第一行：从左向右滚动
  timer1 = setInterval(() => {
    row1Offset.value += 2;
    if (row1Offset.value >= scrollRange) {
      row1Offset.value = 0;
    }
  }, 30);

  // 第二行：从右向左滚动
  timer2 = setInterval(() => {
    row2Offset.value += 2;
    if (row2Offset.value >= scrollRange) {
      row2Offset.value = 0;
    }
  }, 35);

  // 第三行：从左向右滚动
  timer3 = setInterval(() => {
    row3Offset.value += 1.5;
    if (row3Offset.value >= scrollRange) {
      row3Offset.value = 0;
    }
  }, 40);
  
  console.log('滚动动画已启动', {
    textsCount: repeatedTexts.value.length,
    scrollRange,
    itemWidth,
    totalWidth
  });
};

// 生命周期
onMounted(() => {
  // 启动打字机效果
  setTimeout(() => {
    startTypewriter();
  }, 500);
  
  // 启动文本滚动
  startTextScrolling();
});

onUnmounted(() => {
  // if (scrollTimer) {
  //   clearInterval(scrollTimer);
  // }
  clearInterval(timer1);
  clearInterval(timer2);
  clearInterval(timer3);

});
</script>

<style scoped>
/* 全局样式 */
.landing-page {
  width: 100%;
  height: 100vh;
  overflow-y: auto;
  /* scroll-snap-type: y mandatory;
  scroll-behavior: smooth; */

  overflow-y: auto; /* 改为 auto 而不是 scroll */
}

.page-section {
  width: 100%;
  min-height:  100vh;
  scroll-snap-align: start;
  position: relative;
  overflow: hidden;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}


/* Hero Section */
.hero-section {
  background: linear-gradient(135deg, #0d9488 0%, #14b8a6 50%, #06b6d4 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.hero-container {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.hero-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  width: 100%;
  height: 100%;
}

.hero-text {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 20px;
  color: white;
}

.hero-title {
  font-size: 4.5rem;
  font-weight: 800;
  line-height: 1.2;
  margin-bottom: 2rem;
  background: linear-gradient(45deg, #fbbf24, #f59e0b);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.hero-subtitle {
  font-size: 2rem;
  margin-bottom: 1rem;
  opacity: 0.9;
}

.hero-description {
  font-size: 1.5rem;
  margin-bottom: 2rem;
  opacity: 0.8;
  line-height: 1.6;
}

.hero-buttons {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
  justify-content: center;
}

/* 打字机效果样式 */
.typewriter-cursor {
  display: inline-block;
  background-color: #fbbf24;
  width: 3px;
  animation: blink 1s infinite;
}

@keyframes blink {
  0%, 50% { opacity: 1; }
  51%, 100% { opacity: 0; }
}

.fade-in {
  animation: fadeIn 0.8s ease-in-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.cta-button {
  background: linear-gradient(45deg, #fbbf24, #f59e0b);
  border: none;
  padding: 12px 32px;
  font-size: 1.1rem;
  font-weight: 600;
  border-radius: 50px;
  transition: all 0.3s ease;
}

.cta-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 25px rgba(251, 191, 36, 0.3);
}

.secondary-button {
  background: rgba(255, 255, 255, 0.1);
  border: 2px solid rgba(255, 255, 255, 0.3);
  color: white;
  padding: 10px 30px;
  font-size: 1.1rem;
  border-radius: 50px;
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
}

.secondary-button:hover {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.5);
  transform: translateY(-2px);
}

/* 向下滑动指示器 */
.scroll-indicator {
  position: absolute;
  bottom: 30px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  transition: all 0.3s ease;
  z-index: 10;
}

.scroll-indicator:hover {
  transform: translateX(-50%) translateY(-5px);
}

.scroll-indicator span {
  color: white;
  font-size: 0.9rem;
  margin-bottom: 10px;
  opacity: 0.8;
  transition: opacity 0.3s ease;
}

.scroll-indicator:hover span {
  opacity: 1;
}

.arrow-down {
  width: 20px;
  height: 20px;
  border-right: 2px solid white;
  border-bottom: 2px solid white;
  transform: rotate(45deg);
  animation: bounce 2s infinite;
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% {
    transform: translateY(0) translateX(-50%) rotate(45deg);
  }
  40% {
    transform: translateY(-20px) translateX(-50%) rotate(45deg);
  }
  60% {
    transform: translateY(-10px) translateX(-50%) rotate(45deg);
  }
}

/* Scrolling Text Section */
.scrolling-text-section {
  background: #0d9488;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.scrolling-rows-container {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.scrolling-row {
  overflow: hidden;
  white-space: nowrap;
  margin: 30px 0;
  height: 80px;
  display: flex;
  align-items: center;
}

.scrolling-content {
  display: inline-flex;
  white-space: nowrap;
  will-change: transform;
}

.scrolling-text-item {
  display: inline-block;
  font-size: 2.5rem;
  font-weight: 800;
  color: white;
  margin: 0 20px;
  padding: 12px 24px;
  background: rgba(255,255,255,0.15);
  border-radius: 50px;
  flex-shrink: 0;
  min-width: 180px;
  text-align: center;
  box-shadow: 0 4px 15px rgba(0,0,0,0.1);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,0.2);
}

/* Video Section */
.video-section {
  height: 100vh;
  padding: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 交错背景色 */
.video-left {
  background: #f8fafc;
}

.video-right {
  background: #ffffff;
}

.video-container {
  width: 100%;
  height: 80%;
 padding: 0 100px;

  margin: 0 auto;
}

.video-content {
  display: flex;
  height: 100%;
   width: 100%; 
  align-items: center;
  gap: 20px;
}

/* 视频在左的布局 */
.video-left .video-content {
  flex-direction: row;
}

.video-left .video-player {
  flex: 0 0 65%;
  height: 100%;
  overflow: hidden;
  border-radius: 15px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.video-left .video-description {
  flex: 0 0 35%;
  height: 100%;
}

/* 视频在右的布局 */
.video-right .video-content {
  flex-direction: row-reverse;
}

.video-right .video-player {
  flex: 0 0 65%;
  height: 100%;
  overflow: hidden;
  border-radius: 15px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.video-right .video-description {
  flex: 0 0 35%;
  height: 100%;
}

.video-player {
  position: relative;
}

.demo-video {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.video-description {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 40px;
  height: 100%;
  box-sizing: border-box;
  background: #fff;
  border-radius: 15px;
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.08);
}

.video-description h2 {
  font-size: 2.5rem;
  color: #1f2937;
  margin-bottom: 20px;
  font-weight: 700;
}

.video-description p {
  font-size: 1.1rem;
  line-height: 1.8;
  color: #6b7280;
  margin-bottom: 30px;
}

.video-features {
  margin-bottom: 30px;
  list-style: none;
  padding: 0;
}

.video-features li {
  margin-bottom: 15px;
  position: relative;
  padding-left: 25px;
  color: #4b5563;
}

.video-features li::before {
  content: "✓";
  position: absolute;
  left: 0;
  color: #0d9488;
  font-weight: bold;
}

/* Features Section */
.features-section {
  padding: 80px 0;
  background: white;
}

.section-title {
  text-align: center;
  font-size: 2.5rem;
  color: #1f2937;
  margin-bottom: 60px;
  font-weight: 700;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 40px;
}

.feature-card {
  background: white;
  padding: 40px 30px;
  border-radius: 20px;
  text-align: center;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  border: 1px solid #e5e7eb;
}

.feature-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
}

.feature-icon {
  font-size: 3rem;
  margin-bottom: 20px;
}

.feature-card h3 {
  font-size: 1.3rem;
  color: #1f2937;
  margin-bottom: 15px;
  font-weight: 600;
}

.feature-card p {
  color: #6b7280;
  line-height: 1.6;
  margin-bottom: 20px;
}

.feature-link {
  color: #0d9488;
  font-weight: 500;
}

/* Contact Footer */
.footer-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 ;
}

.contact-footer {
  scroll-snap-align: none !important;
  background: #1f2937;
  color: white;
  padding: 30px 0;
  min-height: auto;
}

.contact-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 60px;
  max-width: 1200px;
  margin: 0 auto;
}

.contact-form {
  background: rgba(255, 255, 255, 0.05);
  padding: 60px;
  border-radius: 16px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.form-item :deep(.el-form-item__label) {
  color: rgba(255, 255, 255, 0.8);
  font-weight: 500;
}

.form-item :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: none;
}

.form-item :deep(.el-input__inner) {
  color: white;
}

.message-item :deep(.el-textarea__inner) {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: white;
  min-height: 120px;
}

.submit-btn {
  width: 100%;
  padding: 15px;
  font-size: 1.1rem;
  background: linear-gradient(45deg, #0d9488, #14b8a6);
  border: none;
  transition: all 0.3s ease;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(13, 148, 136, 0.4);
}

.contact-info {
  padding: 20px;
}

.info-card {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 30px;
}

.info-item {
  display: flex;
  gap: 15px;
  margin-bottom: 25px;
}

.info-item:last-child {
  margin-bottom: 0;
}

.info-icon {
  width: 50px;
  height: 50px;
  background: rgba(20, 184, 166, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.info-icon .el-icon {
  font-size: 1.5rem;
  color: #14b8a6;
}

.info-text {
  width: 300px; /* 或设定固定宽度 */
  margin: 0 auto;      /* 让整个 info-text 水平居中 */
}

.info-text h4 {
  font-size: 1.1rem;
  margin-bottom: 5px;
  color: #fbbf24;
 text-align: left;
}

.info-text p {
  opacity: 0.8;
  line-height: 1.6;
 text-align: left;
}

.social-links {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  padding: 30px;
}

.social-title {
  font-size: 1.2rem;
  margin-bottom: 20px;
  color: #fbbf24;
}

.social-buttons {
  display: flex;
  justify-content: center; /* 居中按钮 */
  gap: 15px;
  margin: 0 auto;           /* 可选：让整个容器居中 */
}


.social-btn {
  width: 50px;
  height: 50px;
  font-size: 1.5rem;
  background: rgba(255, 255, 255, 0.1);
  border: none;
  transition: all 0.3s ease;
}

.social-btn:hover {
  transform: translateY(-5px);
}

.social-btn.weibo:hover {
  background: #e6162d;
  color: white;
}

.social-btn.wechat:hover {
  background: #07C160;
  color: white;
}

.social-btn.github:hover {
  background: #181717;
  color: white;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .hero-title {
    font-size: 3.5rem;
  }
  
  .hero-subtitle {
    font-size: 1.8rem;
  }
  
  .scrolling-text-item {
    font-size: 2rem;
    padding: 10px 20px;
  }
  
  .video-content,
  .contact-content {
    grid-template-columns: 1fr;
  }
  
  .form-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .hero-title {
    font-size: 2.5rem;
  }
  
  .hero-subtitle {
    font-size: 1.5rem;
  }
  
  .hero-description {
    font-size: 1.2rem;
  }
  
  .section-title {
    font-size: 2rem;
  }
  
  .scrolling-text-item {
    font-size: 1.5rem;
    min-width: 150px;
  }
  
  .contact-footer {
    padding: 60px 20px;
  }
  
  .contact-form,
  .info-card,
  .social-links {
    padding: 25px;
  }
}

@media (max-width: 480px) {
  .hero-title {
    font-size: 2rem;
  }
  
  .hero-subtitle {
    font-size: 1.2rem;
  }
  
  .hero-buttons {
    flex-direction: column;
    align-items: center;
  }
  
  .cta-button,
  .secondary-button {
    width: 100%;
    max-width: 300px;
  }
  
  .scrolling-text-item {
    font-size: 1.2rem;
    min-width: 120px;
    margin: 0 10px;
    padding: 8px 16px;
  }
  
  .video-description h2 {
    font-size: 2rem;
  }
  
  .feature-card {
    padding: 30px 20px;
  }
}
</style>