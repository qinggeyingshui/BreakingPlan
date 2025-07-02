<template>
  <div class="holland-test-container rural-theme">
    <div class="bamboo-scroll">
      <h1 class="rural-heading">霍兰德职业兴趣测评</h1>
      
      <div v-if="currentStep === 'intro'" class="test-intro">
        <div class="animal-characters">
          <div v-for="(animal, index) in animalCharacters" :key="index" class="animal-card">
            <div class="animal-icon" :class="`animal-${animal.code.toLowerCase()}`">
              {{ animal.emoji }}
            </div>
            <div class="animal-info">
              <h3>{{ animal.name }}({{ animal.code }})</h3>
              <p>{{ animal.description }}</p>
            </div>
          </div>
        </div>
        
        <el-button type="primary" class="rural-button" @click="startTest">开始测评</el-button>
      </div>
      
      <div v-else-if="currentStep === 'test'" class="test-questions">
        <div class="progress-info">
          <span>测评进度: {{ currentQuestionIndex + 1 }}/{{ questions.length }}</span>
          <el-progress :percentage="(currentQuestionIndex + 1) / questions.length * 100" />
        </div>
        
        <div class="question-card">
          <h3 class="question-title">{{ currentQuestion.question }}</h3>
          
          <div class="options-container">
            <el-radio-group v-model="currentAnswer" class="rural-radio-group">
              <el-radio 
                v-for="(option, index) in currentQuestion.options" 
                :key="index" 
                :label="option.value"
                class="rural-radio"
              >
                {{ option.text }}
              </el-radio>
            </el-radio-group>
          </div>
          
          <div class="voice-input">
            <el-button 
              class="rural-button voice-button" 
              @click="startVoiceInput"
              :class="{listening: isListening}"
            >
              <i class="el-icon-microphone"></i> {{ isListening ? '正在聆听...' : '语音输入' }}
            </el-button>
            <div v-if="voiceResult" class="voice-result">
              识别结果: {{ voiceResult }}
            </div>
          </div>
        </div>
        
        <div class="navigation-buttons">
          <el-button 
            class="rural-button" 
            @click="prevQuestion" 
            :disabled="currentQuestionIndex === 0"
          >
            上一题
          </el-button>
          <el-button 
            type="primary" 
            class="rural-button" 
            @click="nextQuestion"
            :disabled="!currentAnswer"
          >
            {{ currentQuestionIndex === questions.length - 1 ? '完成测评' : '下一题' }}
          </el-button>
        </div>
      </div>
      
      <div v-else-if="currentStep === 'result'" class="test-result">
        <interest-scale :values="testResults" />
        
        <div class="result-code">
          <h3>您的霍兰德代码：</h3>
          <div class="code-display">
            <span v-for="(code, index) in topThreeCodes" :key="index" class="code-badge" :style="{backgroundColor: getColorByCode(code)}">
              {{ code }}
            </span>
          </div>
        </div>
        
        <div class="animal-result">
          <h3>您的职业动物人格：{{ getAnimalByCode(topThreeCodes[0]).name }}</h3>
          <div class="animal-display">
            <div class="animal-icon large" :class="`animal-${topThreeCodes[0].toLowerCase()}`">
              {{ getAnimalByCode(topThreeCodes[0]).emoji }}
            </div>
            <p>{{ getAnimalByCode(topThreeCodes[0]).description }}</p>
          </div>
        </div>
        
        <div class="career-suggestions">
          <h3>推荐职业方向：</h3>
          <ul class="rural-list">
            <li v-for="(career, index) in recommendedCareers" :key="index">
              {{ career }}
            </li>
          </ul>
        </div>
        
        <el-button type="primary" class="rural-button" @click="goToQASystem">进入智能问答系统</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import InterestScale from '../components/HollandTest/InterestScale.vue';

const router = useRouter();

// 使用Vuex状态管理
import { useStore } from 'vuex';
const store = useStore();

// 测评步骤控制 - 从Vuex获取
const currentStep = computed(() => store.getters.currentStep);
const currentQuestionIndex = computed(() => store.getters.currentQuestionIndex);

// 使用计算属性的getter和setter实现双向绑定
const currentAnswer = computed({
  get: () => store.getters.currentAnswer,
  set: (value) => {
    store.commit('recordAnswer', {
      index: currentQuestionIndex.value,
      answer: value
    });
  }
});

const answers = computed(() => store.getters.allAnswers);

// 语音识别相关
const isListening = ref(false);
const voiceResult = ref('');
const recognition = ref(null);

// 初始化语音识别
function initSpeechRecognition() {
  try {
    // 检查浏览器是否支持语音识别
    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SpeechRecognition) {
      console.warn('当前浏览器不支持语音识别功能');
      return false;
    }
    
    recognition.value = new SpeechRecognition();
    recognition.value.lang = 'zh-CN';
    recognition.value.continuous = false;
    recognition.value.interimResults = false;
    
    // 监听识别结果
    recognition.value.onresult = (event) => {
      const result = event.results[0][0].transcript;
      voiceResult.value = result;
      processVoiceInput(result);
    };
    
    // 监听结束事件
    recognition.value.onend = () => {
      isListening.value = false;
    };
    
    // 监听错误事件
    recognition.value.onerror = (event) => {
      console.error('语音识别错误:', event.error);
      isListening.value = false;
    };
    
    return true;
  } catch (error) {
    console.error('初始化语音识别失败:', error);
    return false;
  }
}

// 开始语音输入
function startVoiceInput() {
  if (!recognition.value && !initSpeechRecognition()) {
    alert('您的浏览器不支持语音识别功能，请使用Chrome浏览器');
    return;
  }
  
  if (isListening.value) {
    recognition.value.stop();
    isListening.value = false;
    return;
  }
  
  try {
    recognition.value.start();
    isListening.value = true;
    voiceResult.value = '';
  } catch (error) {
    console.error('启动语音识别失败:', error);
    isListening.value = false;
  }
}

// 处理语音输入结果
function processVoiceInput(result) {
  // 简单的关键词匹配
  if (!currentQuestion.value) return;
  
  const options = currentQuestion.value.options;
  
  // 尝试匹配选项
  for (const option of options) {
    if (result.includes(option.text)) {
      currentAnswer.value = option.value;
      return;
    }
  }
  
  // 尝试匹配「第一个」「第二个」等表达
  if (result.includes('第一') || result.includes('第1') || result.includes('1')) {
    currentAnswer.value = options[0].value;
  } else if (result.includes('第二') || result.includes('第2') || result.includes('2')) {
    currentAnswer.value = options[1].value;
  }
}

// 动物角色定义
const animalCharacters = [
  { 
    code: 'R', 
    name: '实干牛', 
    emoji: '🐂', 
    description: '踏实肯干，专注实际工作，喜欢动手操作和解决具体问题。' 
  },
  { 
    code: 'I', 
    name: '智慧猫头鹰', 
    emoji: '🦉', 
    description: '善于思考和分析，喜欢探索未知，追求知识和理解。' 
  },
  { 
    code: 'A', 
    name: '创意孔雀', 
    emoji: '🦚', 
    description: '富有想象力和创造力，喜欢表达自我，追求独特和美感。' 
  },
  { 
    code: 'S', 
    name: '友善海豚', 
    emoji: '🐬', 
    description: '乐于助人，善解人意，喜欢与人交流合作，关注他人福祉。' 
  },
  { 
    code: 'E', 
    name: '领导狮子', 
    emoji: '🦁', 
    description: '有领导才能，善于说服他人，喜欢冒险和挑战，追求成就。' 
  },
  { 
    code: 'C', 
    name: '细致蜜蜂', 
    emoji: '🐝', 
    description: '做事有条理，注重细节，喜欢按规则办事，追求稳定和秩序。' 
  }
];

// 测评问题
const questions = [
  {
    question: '当面对一个新项目时，您更喜欢：',
    options: [
      { text: '亲自动手实践', value: 'R' },
      { text: '先研究理论和原理', value: 'I' }
    ],
    dimension: 'R-I'
  },
  {
    question: '您更喜欢的工作环境是：',
    options: [
      { text: '有明确规则和流程的环境', value: 'C' },
      { text: '允许自由发挥创意的环境', value: 'A' }
    ],
    dimension: 'C-A'
  },
  {
    question: '在团队中，您更倾向于：',
    options: [
      { text: '带领团队达成目标', value: 'E' },
      { text: '关心团队成员的需求和感受', value: 'S' }
    ],
    dimension: 'E-S'
  },
  {
    question: '您更喜欢解决的问题类型是：',
    options: [
      { text: '需要逻辑分析的抽象问题', value: 'I' },
      { text: '需要创意和想象力的设计问题', value: 'A' }
    ],
    dimension: 'I-A'
  },
  {
    question: '在工作中，您更看重：',
    options: [
      { text: '能够帮助他人的机会', value: 'S' },
      { text: '能够获得成就和认可的机会', value: 'E' }
    ],
    dimension: 'S-E'
  },
  {
    question: '您更喜欢的工作方式是：',
    options: [
      { text: '按照既定计划和流程工作', value: 'C' },
      { text: '使用工具和设备动手操作', value: 'R' }
    ],
    dimension: 'C-R'
  },
  {
    question: '您更享受的活动是：',
    options: [
      { text: '修理物品或制作手工艺品', value: 'R' },
      { text: '参与社交活动和志愿服务', value: 'S' }
    ],
    dimension: 'R-S'
  },
  {
    question: '您更喜欢的学习方式是：',
    options: [
      { text: '通过实验和探索自己发现', value: 'I' },
      { text: '在有组织的环境中按步骤学习', value: 'C' }
    ],
    dimension: 'I-C'
  },
  {
    question: '您更愿意从事的工作是：',
    options: [
      { text: '需要创意和艺术表达的工作', value: 'A' },
      { text: '需要领导和管理能力的工作', value: 'E' }
    ],
    dimension: 'A-E'
  },
  {
    question: '您更擅长的是：',
    options: [
      { text: '理解和关心他人的感受', value: 'S' },
      { text: '分析数据和解决复杂问题', value: 'I' }
    ],
    dimension: 'S-I'
  }
];

// 当前问题
const currentQuestion = computed(() => {
  return questions[currentQuestionIndex.value];
});

// 测试结果 - 从Vuex获取
const testResults = computed(() => store.getters.testResults);

// 排序后的前三个代码 - 从Vuex获取
const topThreeCodes = computed(() => store.getters.topThreeCodes);

// 根据代码获取颜色
function getColorByCode(code) {
  const colorMap = {
    R: '#e74c3c',
    I: '#3498db',
    A: '#9b59b6',
    S: '#2ecc71',
    E: '#f39c12',
    C: '#1abc9c'
  };
  return colorMap[code] || '#888';
}

// 根据代码获取动物
function getAnimalByCode(code) {
  return animalCharacters.find(animal => animal.code === code) || animalCharacters[0];
}

// 推荐职业
const recommendedCareers = computed(() => {
  const code = topThreeCodes.value.join('');
  const careerMap = {
    'RIA': ['农业技术员', '乡村工匠', '非遗技艺传承人'],
    'RIE': ['乡村电商经营者', '农产品加工厂管理员', '农机技术推广员'],
    'RAS': ['乡村旅游规划师', '民俗文化传承人', '农村手工艺人'],
    'RSE': ['乡村教师', '农村社区工作者', '农村合作社负责人'],
    'ISA': ['乡土文化研究员', '农业科技推广员', '乡村规划师'],
    'ISE': ['乡村医生', '农业科研人员', '乡村振兴指导员'],
    'ASE': ['乡村文化工作者', '民间艺术表演者', '乡村导游'],
    'AEC': ['乡村电商主播', '农产品营销策划', '文创产品设计师'],
    'SEC': ['乡村社区服务人员', '农村金融服务人员', '乡村学校行政人员']
  };
  
  // 尝试匹配完整三码组合
  if (careerMap[code]) {
    return careerMap[code];
  }
  
  // 如果没有精确匹配，返回包含首位代码的通用推荐
  const firstCode = code[0];
  const generalRecommendations = {
    'R': ['农业技术员', '乡村工匠', '设备维修技师'],
    'I': ['农业研究员', '乡村教师', '技术顾问'],
    'A': ['民间艺术家', '手工艺人', '文创设计师'],
    'S': ['乡村医生', '社区工作者', '养老服务人员'],
    'E': ['合作社负责人', '乡村电商经营者', '农产品销售员'],
    'C': ['村务管理员', '农村金融服务人员', '档案管理员']
  };
  
  return generalRecommendations[firstCode] || ['乡村教师', '农业技术员', '乡村工匠'];
});

// 开始测试
function startTest() {
  store.dispatch('startTest');
}

// 下一题
function nextQuestion() {
  if (!currentAnswer.value) return;
  
  // 不需要再次记录答案，因为currentAnswer的setter已经处理了
  
  if (currentQuestionIndex.value < questions.length - 1) {
    store.commit('setCurrentQuestionIndex', currentQuestionIndex.value + 1);
  } else {
    finishTest();
  }
}

// 上一题
function prevQuestion() {
  if (currentQuestionIndex.value > 0) {
    store.commit('setCurrentQuestionIndex', currentQuestionIndex.value - 1);
    // 不需要手动设置currentAnswer，计算属性会自动获取正确的值
  }
}

// 完成测试
function finishTest() {
  // 计算结果
  const results = { R: 0, I: 0, A: 0, S: 0, E: 0, C: 0 };
  answers.value.forEach(answer => {
    if (answer) results[answer] += 10;
  });
  
  // 标准化结果
  const total = Object.values(results).reduce((sum, val) => sum + val, 0);
  if (total > 0) {
    for (const key in results) {
      results[key] = Math.round((results[key] / total) * 100);
    }
  }
  
  // 获取前三个代码
  const sortedCodes = Object.entries(results)
    .sort((a, b) => b[1] - a[1])
    .map(entry => entry[0])
    .slice(0, 3);
  
  // 更新状态
  store.commit('updateResults', results);
  store.commit('setTopCodes', sortedCodes);
  store.commit('setCurrentStep', 'result');
  
  // 保存结果
  localStorage.setItem('hollandCode', JSON.stringify(sortedCodes));
}

// 前往问答系统
function goToQASystem() {
  router.push('/qa-system');
}

// 初始化
onMounted(() => {
  store.commit('resetTest');
});
</script>




<style scoped>
.holland-test-container {
  width: 500px;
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
  font-size: 2rem;
  margin-bottom: 30px;
  position: relative;
}

.rural-heading::after {
  content: '';
  display: block;
  width: 80px;
  height: 3px;
  background-color: #d9b38c;
  margin: 10px auto;
  border-radius: 2px;
}

/* 动物角色卡片 */
.animal-characters {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.animal-card {
  display: flex;
  align-items: center;
  background-color: #fff;
  border-radius: 10px;
  padding: 15px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  border: 1px solid #d9b38c;
}

.animal-icon {
  font-size: 2.5rem;
  margin-right: 15px;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f0e6d2;
  border-radius: 50%;
}

.animal-info h3 {
  margin: 0 0 5px;
  color: #8b4513;
}

.animal-info p {
  margin: 0;
  font-size: 0.9rem;
  color: #5d4037;
}

/* 测试问题样式 */
.test-questions {
  background-color: #fff;
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.progress-info {
  margin-bottom: 20px;
}

.question-card {
  background-color: #f9f6e9;
  border: 1px solid #d9b38c;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  
}

.question-title {
  color: #8b4513;
  margin-top: 0;
  margin-bottom: 20px;
  font-size: 1.2rem;
}

.options-container {
  margin-bottom: 20px;
}

.rural-radio-group {
  display: flex;
  flex-direction: column;
  gap: 15px;
  align-items: flex-start; 
}

.rural-radio {
  background-color: #fff;
  border: 1px solid #d9b38c;
  border-radius: 8px;
  padding: 12px 15px;
  margin-left: 50px;
  transition: all 0.3s;
  width: 100%; /* 使每个选项宽度填满容器 */
  box-sizing: border-box; /* 确保padding不影响总宽度 */
  text-align: left; /* 文本左对齐 */
  margin-left: 0; /* 清除可能的左边距 */
}

.rural-radio:hover {
  background-color: #f0e6d2;
}

.voice-input {
  display: flex;
  justify-content: center;
  margin: 20px 0;
}

.voice-button {
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s ease;
}

.voice-button.listening {
  background-color: #e74c3c;
  animation: pulse 1.5s infinite;
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(231, 76, 60, 0.4);
  }
  70% {
    box-shadow: 0 0 0 10px rgba(231, 76, 60, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(231, 76, 60, 0);
  }
}

.voice-result {
  margin-top: 10px;
  padding: 8px;
  background-color: #f0e6d2;
  border-radius: 6px;
  font-size: 0.9rem;
  color: #5d4037;
}

.navigation-buttons {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
}

/* 测试结果样式 */
.test-result {
  background-color: #fff;
  border-radius: 10px;
  padding: 20px;
}

.result-code {
  margin: 20px 0;
  text-align: center;
}

.code-display {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-top: 10px;
}

.code-badge {
  display: inline-block;
  width: 40px;
  height: 40px;
  line-height: 40px;
  text-align: center;
  border-radius: 50%;
  color: white;
  font-weight: bold;
  font-size: 1.2rem;
}

.animal-result {
  margin: 30px 0;
  text-align: center;
}

.animal-display {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: 15px;
}

.animal-icon.large {
  font-size: 4rem;
  width: 100px;
  height: 100px;
  margin-bottom: 15px;
}

.career-suggestions {
  margin: 30px 0;
}

.rural-list {
  background-color: #f9f6e9;
  border: 1px solid #d9b38c;
  border-radius: 8px;
  padding: 15px 15px 15px 35px;
}

.rural-list li {
  margin-bottom: 10px;
  color: #5d4037;
}

.rural-list li::marker {
  color: #8b4513;
}

/* 按钮样式 */
.rural-button {
  background-color: #8b4513;
  border-color: #6d3611;
  color: white;
  font-family: 'STKaiti', 'KaiTi', serif;
  font-size: 1rem;
  padding: 10px 20px;
  border-radius: 6px;
}

.rural-button:hover {
  background-color: #6d3611;
  border-color: #5a2e0e;
}

/* 动物特定样式 */
.animal-r { background-color: #e74c3c33; }
.animal-i { background-color: #3498db33; }
.animal-a { background-color: #9b59b633; }
.animal-s { background-color: #2ecc7133; }
.animal-e { background-color: #f39c1233; }
.animal-c { background-color: #1abc9c33; }
</style>