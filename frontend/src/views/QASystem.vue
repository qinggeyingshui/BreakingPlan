<template>
  <div class="qa-system-container rural-theme">
    <div class="bamboo-scroll">
      <h1 class="rural-heading">乡村职业智能问答系统</h1>
      
      <div class="user-profile" v-if="hollandCode">
        <div class="profile-card">
          <div class="animal-icon large" :class="`animal-${hollandCode[0].toLowerCase()}`">
            {{ getAnimalEmoji(hollandCode[0]) }}
          </div>
          <div class="profile-info">
            <h3>您的霍兰德代码：</h3>
            <div class="code-display">
              <span v-for="(code, index) in hollandCode" :key="index" class="code-badge" :style="{backgroundColor: getColorByCode(code)}">
                {{ code }}
              </span>
            </div>
          </div>
        </div>
      </div>
      
      <div class="qa-interface">
        <div class="chat-container" ref="chatContainer">
          <div v-for="(message, index) in chatMessages" :key="index" :class="['message', message.type]">
            <div class="message-avatar">
              <div v-if="message.type === 'assistant'" class="assistant-avatar">
                <img src="../assets/assistant-avatar.svg" alt="助手" />
              </div>
              <div v-else class="user-avatar">
                <div class="animal-icon small" :class="`animal-${hollandCode ? hollandCode[0].toLowerCase() : 'r'}`">
                  {{ getAnimalEmoji(hollandCode ? hollandCode[0] : 'R') }}
                </div>
              </div>
            </div>
            <div class="message-content">
              <div class="message-text" v-html="formatMessage(message.content)"></div>
              <div class="message-time">{{ formatTime(message.timestamp) }}</div>
            </div>
          </div>
          
          <div v-if="isLoading" class="message assistant loading">
            <div class="message-avatar">
              <div class="assistant-avatar">
                <img src="../assets/assistant-avatar.svg" alt="助手" />
              </div>
            </div>
            <div class="message-content">
              <div class="loading-dots">
                <span></span>
                <span></span>
                <span></span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="input-container">
          <el-input
            v-model="userInput"
            type="textarea"
            :rows="2"
            placeholder="请输入您的问题，例如：适合我的乡村职业有哪些？"
            resize="none"
            class="rural-input"
            @keyup.enter.native="sendMessage"
          />
          
          <div class="input-actions">
            <el-button 
              class="rural-button voice-button" 
              @click="startVoiceInput"
              :class="{listening: isListening}"
            >
            <el-icon><Microphone /></el-icon>
            </el-button>
            
            <el-button 
              type="primary" 
              class="rural-button send-button" 
              @click="sendMessage"
              :disabled="!userInput.trim()"
             
            >
            发 送
            </el-button>
          </div>
        </div>
      </div>
      
      <div class="suggestion-chips">
        <div class="chip-title">您可能想问：</div>
        <div class="chips">
          <div 
            v-for="(suggestion, index) in suggestions" 
            :key="index" 
            class="suggestion-chip"
            @click="usesuggestion(suggestion)"
          >
            {{ suggestion }}
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, computed } from 'vue';
import { useRouter } from 'vue-router';
import { Microphone, VideoPlay } from '@element-plus/icons-vue'
import axios from 'axios';
const router = useRouter();

// 聊天相关
const userInput = ref('');
const chatMessages = ref([]);
const chatContainer = ref(null);
const isLoading = ref(false);

// 语音识别相关
const isListening = ref(false);
const recognition = ref(null);

// 用户霍兰德代码（从测试结果获取）
const hollandCode = ref(null);

// 问题建议
const suggestions = [
  '适合我的乡村职业有哪些？',
  '我需要哪些技能？',
  '如何在农村创业？',
  '乡村振兴有哪些机会？',
  '如何提升我的职业能力？'
];

// 初始化欢迎消息
const welcomeMessages = [
  '欢迎使用乡村职业智能问答系统！我可以帮您解答关于乡村职业发展的问题。',
  '您可以询问适合您的职业方向、所需技能、培训资源等问题。',
  '基于您的霍兰德测评结果，我会为您提供个性化的建议。'
];

// 获取动物表情
function getAnimalEmoji(code) {
  const emojiMap = {
    'R': '🐂', // 实干牛
    'I': '🦉', // 智慧猫头鹰
    'A': '🦚', // 创意孔雀
    'S': '🐬', // 友善海豚
    'E': '🦁', // 领导狮子
    'C': '🐝'  // 细致蜜蜂
  };
  return emojiMap[code] || '🐂';
}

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

// 格式化消息内容（支持简单的markdown格式）
function formatMessage(content) {
  if (!content) return '';
  
  // 替换换行符为<br>
  let formatted = content.replace(/\n/g, '<br>');
  
  // 替换**文本**为加粗
  formatted = formatted.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>');
  
  // 替换*文本*为斜体
  formatted = formatted.replace(/\*(.*?)\*/g, '<em>$1</em>');
  
  return formatted;
}

// 格式化时间
function formatTime(timestamp) {
  if (!timestamp) return '';
  
  const date = new Date(timestamp);
  const hours = date.getHours().toString().padStart(2, '0');
  const minutes = date.getMinutes().toString().padStart(2, '0');
  
  return `${hours}:${minutes}`;
}

// 发送消息
async function sendMessage() {
  const message = userInput.value.trim();
  if (!message) return;
  
  // 添加用户消息
  chatMessages.value.push({
    type: 'user',
    content: message,
    timestamp: new Date()
  });
  
  // 清空输入框
  userInput.value = '';
  
  // 滚动到底部
  scrollToBottom();
  
  // 显示加载状态
  isLoading.value = true;
  
  // 创建助手消息占位符
  const assistantMessageIndex = chatMessages.value.length;
  chatMessages.value.push({
    type: 'assistant',
    content: '',
    timestamp: new Date()
  });
  
  try {
    // 使用fetch + ReadableStream进行流式接收
    const response = await fetch('http://localhost:8888/api/chat/stream', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Accept': 'text/event-stream',
      },
      body: JSON.stringify({
        message: message,
        hollandCode: hollandCode.value ? hollandCode.value.join('') : null
      })
    });
    
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`);
    }
    
    const reader = response.body.getReader();
    const decoder = new TextDecoder();
    let buffer = '';
    
    // 立即隐藏加载状态，开始流式接收
    isLoading.value = false;
    
    while (true) {
      const { done, value } = await reader.read();
      if (done) break;
      
      buffer += decoder.decode(value, { stream: true });
      const lines = buffer.split('\n');
      
      // 保留最后一行（可能不完整）
      buffer = lines.pop() || '';
      
      for (const line of lines) {
        const trimmedLine = line.trim();
        if (trimmedLine === '' || trimmedLine.startsWith(':')) {
          continue; // 跳过空行和注释行
        }
        
        let data = '';
        if (trimmedLine.startsWith('data: ')) {
          data = trimmedLine.slice(6).trim();
        } else if (trimmedLine.startsWith('data:')) {
          data = trimmedLine.slice(5).trim();
        } else {
          // 如果不是标准SSE格式，尝试直接解析
          data = trimmedLine;
        }
        
        if (data === '[DONE]' || data === '') {
          continue;
        }
        
        try {
           const eventData = JSON.parse(data);
           if (eventData.type === 'message') {
            // 直接修改chatMessages数组中的对象以触发响应式更新
            chatMessages.value[assistantMessageIndex].content += eventData.data;
            await nextTick();
            scrollToBottom();
          } else if (eventData.type === 'complete') {
            return; // 完成接收
          } else if (eventData.type === 'error') {
            chatMessages.value[assistantMessageIndex].content = '抱歉，我现在无法回答您的问题，请稍后再试。';
            return;
          }
        } catch (e) {
          console.warn('解析SSE数据失败:', e, 'line:', trimmedLine, 'data:', data);
        }
      }
    }
    
  } catch (error) {
    console.error('流式API调用失败:', error);
    // 隐藏加载状态（流式失败时）
    isLoading.value = false;
    
    // 如果流式API调用失败，回退到普通API
    try {
      const response = await axios.post('http://localhost:8888/api/chat/send', {
        message: message,
        hollandCode: hollandCode.value ? hollandCode.value.join('') : null
      });
      
      if (response.data.code === 200 && response.data.data.success) {
        chatMessages.value[assistantMessageIndex].content = response.data.data.message;
      } else {
        chatMessages.value[assistantMessageIndex].content = '抱歉，我现在无法回答您的问题，请稍后再试。';
      }
    } catch (fallbackError) {
      console.error('备用API调用失败:', fallbackError);
      chatMessages.value[assistantMessageIndex].content = generateResponse(message);
    }
    
    // 滚动到底部
    scrollToBottom();
  }
}

// 使用建议问题
function usesuggestion(suggestion) {
  userInput.value = suggestion;
  sendMessage();
}

// 滚动到底部
function scrollToBottom() {
  nextTick(() => {
    if (chatContainer.value) {
      chatContainer.value.scrollTop = chatContainer.value.scrollHeight;
    }
  });
}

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
      userInput.value = result;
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
  } catch (error) {
    console.error('启动语音识别失败:', error);
    isListening.value = false;
  }
}

// 生成回复（模拟后端API）
function generateResponse(message) {
  // 这里是模拟的回复逻辑，实际项目中应该调用后端API
  const lowerMessage = message.toLowerCase();
  
  if (lowerMessage.includes('职业') || lowerMessage.includes('工作')) {
    if (hollandCode.value) {
      const code = hollandCode.value[0];
      if (code === 'R') {
        return '根据您的霍兰德代码，您属于**实用型(R)**人格。适合您的乡村职业包括：\n\n1. 农业技术员\n2. 乡村工匠\n3. 设备维修技师\n4. 农产品加工技术员\n5. 农机操作员';
      } else if (code === 'I') {
        return '根据您的霍兰德代码，您属于**研究型(I)**人格。适合您的乡村职业包括：\n\n1. 农业研究员\n2. 乡村教师\n3. 技术顾问\n4. 农业科技推广员\n5. 农业数据分析师';
      } else if (code === 'A') {
        return '根据您的霍兰德代码，您属于**艺术型(A)**人格。适合您的乡村职业包括：\n\n1. 民间艺术家\n2. 手工艺人\n3. 文创设计师\n4. 乡村旅游策划师\n5. 农产品包装设计师';
      } else if (code === 'S') {
        return '根据您的霍兰德代码，您属于**社会型(S)**人格。适合您的乡村职业包括：\n\n1. 乡村医生\n2. 社区工作者\n3. 养老服务人员\n4. 乡村教师\n5. 农村社会工作者';
      } else if (code === 'E') {
        return '根据您的霍兰德代码，您属于**企业型(E)**人格。适合您的乡村职业包括：\n\n1. 合作社负责人\n2. 乡村电商经营者\n3. 农产品销售员\n4. 乡村旅游经营者\n5. 农村创业者';
      } else if (code === 'C') {
        return '根据您的霍兰德代码，您属于**常规型(C)**人格。适合您的乡村职业包括：\n\n1. 村务管理员\n2. 农村金融服务人员\n3. 档案管理员\n4. 农产品质检员\n5. 农村电商客服';
      }
    }
    return '适合乡村发展的职业有很多，例如：农业技术员、乡村教师、合作社管理员、乡村医生、农产品电商等。建议您先完成霍兰德职业兴趣测评，我可以为您提供更加个性化的建议。';
  }
  
  if (lowerMessage.includes('技能') || lowerMessage.includes('能力')) {
    return '在乡村发展需要的核心技能包括：\n\n1. **专业技能**：农业技术、手工艺、教育教学等专业知识\n2. **数字技能**：电商运营、网络营销、直播带货等数字化能力\n3. **管理能力**：项目管理、团队协作、资源整合能力\n4. **创新思维**：发现机会、解决问题、创新产品的能力\n5. **沟通能力**：与村民、客户、合作伙伴的有效沟通';
  }
  
  if (lowerMessage.includes('创业') || lowerMessage.includes('开店')) {
    return '在农村创业可以考虑以下方向：\n\n1. **特色农产品开发**：挖掘当地特色农产品，进行深加工和品牌打造\n2. **乡村旅游**：农家乐、民宿、文化体验等乡村旅游项目\n3. **农村电商**：帮助农产品上行，开展网络销售和品牌营销\n4. **乡村服务业**：提供养老、教育、医疗等服务\n5. **生态农业**：有机种植、生态养殖等绿色农业项目';
  }
  
  if (lowerMessage.includes('乡村振兴') || lowerMessage.includes('政策')) {
    return '乡村振兴战略为农村发展提供了多方面支持：\n\n1. **产业振兴**：发展现代农业，培育新产业新业态\n2. **人才振兴**：培养本土人才，吸引外部人才返乡创业\n3. **文化振兴**：保护传承乡村优秀文化\n4. **生态振兴**：推进农村人居环境整治，建设美丽乡村\n5. **组织振兴**：加强农村基层组织建设\n\n您可以关注当地政府网站了解具体扶持政策和申请流程。';
  }
  
  if (lowerMessage.includes('培训') || lowerMessage.includes('学习')) {
    return '提升乡村职业能力的学习渠道包括：\n\n1. **政府培训项目**：农业农村部门、人社部门等开展的免费培训\n2. **职业院校**：农业职业技术学院、乡村振兴学院等\n3. **在线学习平台**：中国农业大学MOOC、智慧农业云平台等\n4. **技能大师工作室**：跟随当地技能大师学习传统技艺\n5. **创业孵化基地**：提供创业指导和实践机会';
  }
  
  // 默认回复
  return '感谢您的提问。我是乡村职业智能助手，可以为您提供乡村职业规划、技能提升、创业指导等方面的建议。您可以更具体地描述您的需求，我会尽力帮助您。';
}

// 组件挂载时初始化
onMounted(() => {
  // 尝试从本地存储获取霍兰德代码
  const savedCode = localStorage.getItem('hollandCode');
  if (savedCode) {
    try {
      hollandCode.value = JSON.parse(savedCode);
    } catch (e) {
      console.error('解析保存的霍兰德代码失败', e);
    }
  }
  
  // 添加欢迎消息
  chatMessages.value.push({
    type: 'assistant',
    content: welcomeMessages.join('\n\n'),
    timestamp: new Date()
  });
  
  // 滚动到底部
  scrollToBottom();
});
</script>

<style scoped>
.qa-system-container {
  max-width: 900px;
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

/* 用户资料卡片 */
.user-profile {
  margin-bottom: 20px;
}

.profile-card {
  display: flex;
  align-items: center;
  background-color: #fff;
  border-radius: 10px;
  padding: 15px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  border: 1px solid #d9b38c;
}

.animal-icon.large {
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

.profile-info h3 {
  margin: 0 0 5px;
  color: #8b4513;
  font-size: 1rem;
}

.code-display {
  display: flex;
  gap: 8px;
}

.code-badge {
  display: inline-block;
  width: 30px;
  height: 30px;
  line-height: 30px;
  text-align: center;
  border-radius: 50%;
  color: white;
  font-weight: bold;
  font-size: 1rem;
}

/* 问答界面 */
.qa-interface {
  background-color: #fff;
  border-radius: 10px;
  border: 1px solid #d9b38c;
  overflow: hidden;
  margin-bottom: 20px;
  display: flex;
  flex-direction: column;
  height: 500px;
}

.chat-container {
  flex-grow: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.message {
  display: flex;
  max-width: 85%;
  animation: fadeIn 0.3s ease-out;
}

.message.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message.assistant {
  align-self: flex-start;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
  margin: 0 10px;
}

.assistant-avatar {
  background-color: #a5d6a7;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.assistant-avatar img {
  width: 70%;
  height: 70%;
}

.user-avatar {
  width: 100%;
  height: 100%;
}

.animal-icon.small {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
}

.message-content {
  background-color: #f0e6d2;
  padding: 12px 15px;
  border-radius: 12px;
  position: relative;
}

.message.user .message-content {
  background-color: #d9b38c;
  color: #fff;
}

.message-text {
  line-height: 1.5;
  white-space: pre-wrap;
}

.message-time {
  font-size: 0.7rem;
  color: #8b451380;
  text-align: right;
  margin-top: 5px;
}

.message.user .message-time {
  color: #ffffff80;
}

/* 加载动画 */
.loading-dots {
  display: flex;
  gap: 5px;
  padding: 10px;
  justify-content: center;
}

.loading-dots span {
  width: 8px;
  height: 8px;
  background-color: #8b4513;
  border-radius: 50%;
  display: inline-block;
  animation: bounce 1.4s infinite ease-in-out both;
}

.loading-dots span:nth-child(1) {
  animation-delay: -0.32s;
}

.loading-dots span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}

/* 输入区域 */
.input-container {
  padding: 15px;
  border-top: 1px solid #d9b38c;
  background-color: #f9f6e9;
}

.rural-input {
  margin-bottom: 10px;
}

:deep(.el-textarea__inner) {
  background-color: #fff;
  border: 1px solid #d9b38c;
  border-radius: 8px;
  font-family: 'STKaiti', 'KaiTi', serif;
  padding: 10px 15px;
}

.input-actions {
  display: flex;
  justify-content: space-between;
}

.voice-button {
  background-color: #8b4513;
  border-color: #6d3611;
  color: white;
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

.send-button {
  background-color: #8b4513;
  border-color: #6d3611;
  color: white;
 
}

.send-button:hover {
  background-color: #6d3611;
  border-color: #5a2e0e;
}

/* 建议问题区域 */
.suggestion-chips {
  margin-top: 20px;
}

.chip-title {
  font-size: 1rem;
  color: #8b4513;
  margin-bottom: 10px;
}

.chips {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.suggestion-chip {
  background-color: #f0e6d2;
  border: 1px solid #d9b38c;
  border-radius: 20px;
  padding: 8px 15px;
  font-size: 0.9rem;
  color: #5d4037;
  cursor: pointer;
  transition: all 0.2s ease;
}

.suggestion-chip:hover {
  background-color: #d9b38c;
  color: #fff;
  transform: translateY(-2px);
}

/* 动画效果 */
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

/* 动物特定样式 */
.animal-r { background-color: #e74c3c33; }
.animal-i { background-color: #3498db33; }
.animal-a { background-color: #9b59b633; }
.animal-s { background-color: #2ecc7133; }
.animal-e { background-color: #f39c1233; }
.animal-c { background-color: #1abc9c33; }
</style>