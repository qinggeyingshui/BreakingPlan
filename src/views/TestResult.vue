<template>
  <div class="test-result-container rural-theme">
    <div class="bamboo-scroll">
      <h1 class="rural-heading">测评结果分析</h1>
      
      <div class="result-summary">
        <div class="holland-code-section">
          <h3>您的霍兰德代码：</h3>
          <div class="code-display">
            <span v-for="(code, index) in hollandCode" :key="index" class="code-badge" :style="{backgroundColor: getColorByCode(code)}">
              {{ code }}
            </span>
          </div>
          
          <div class="animal-result">
            <h3>您的职业动物人格：{{ getAnimalByCode(hollandCode[0]).name }}</h3>
            <div class="animal-display">
              <div class="animal-icon large" :class="`animal-${hollandCode[0].toLowerCase()}`">
                {{ getAnimalByCode(hollandCode[0]).emoji }}
              </div>
              <p>{{ getAnimalByCode(hollandCode[0]).description }}</p>
            </div>
          </div>
        </div>
      </div>
      
      <div class="visualization-section">
        <div class="chart-container">
          <h3>兴趣类型雷达图</h3>
          <div class="radar-chart">
            <canvas ref="radarChart"></canvas>
          </div>
          <!-- <el-card>
            <div ref="radarChart"></div>
          </el-card> -->
        </div>
        
        <div class="chart-container">
          <h3>能力成长曲线</h3>
          <div class="line-chart">
            <canvas ref="lineChart"></canvas>
          </div>
          <!-- <el-card>
            <div ref="radarChart"></div>
          </el-card> -->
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
      
      <div class="case-library-section" v-if="isAdmin">
        <h3>案例库管理</h3>
        <div class="case-upload">
          <el-upload
            class="rural-upload"
            action="/api/cases/upload"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            multiple
          >
            <el-button class="rural-button">上传职业案例</el-button>
            <template #tip>
              <div class="el-upload__tip">支持图片、视频和文档格式，单个文件不超过50MB</div>
            </template>
          </el-upload>
        </div>

        <div class="case-list" v-if="cases.length > 0">
          <el-table :data="cases" class="rural-table">
            <el-table-column prop="title" label="案例标题" />
            <el-table-column prop="type" label="案例类型" />
            <el-table-column prop="createTime" label="创建时间" />
            <el-table-column label="操作">
              <template #default="scope">
                <el-button
                  size="small"
                  @click="editCase(scope.row)"
                >编辑</el-button>
                <el-button
                  size="small"
                  type="danger"
                  @click="deleteCase(scope.row)"
                >删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <el-dialog
          v-model="dialogVisible"
          title="案例信息编辑"
          width="50%"
          class="rural-dialog"
        >
          <el-form :model="caseForm" label-width="100px">
            <el-form-item label="案例标题">
              <el-input v-model="caseForm.title" />
            </el-form-item>
            <el-form-item label="所需技能">
              <el-select
                v-model="caseForm.skills"
                multiple
                filterable
                allow-create
                default-first-option
                placeholder="请选择或输入技能"
              >
                <el-option
                  v-for="skill in skillOptions"
                  :key="skill"
                  :label="skill"
                  :value="skill"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="典型任务">
              <el-input
                type="textarea"
                v-model="caseForm.tasks"
                :rows="3"
              />
            </el-form-item>
            <el-form-item label="发展瓶颈">
              <el-input
                type="textarea"
                v-model="caseForm.bottlenecks"
                :rows="3"
              />
            </el-form-item>
          </el-form>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="dialogVisible = false">取消</el-button>
              <el-button type="primary" @click="saveCase">保存</el-button>
            </span>
          </template>
        </el-dialog>
      </div>

      <div class="action-buttons">
        <el-button class="rural-button" @click="goToHome">返回首页</el-button>
        <el-button type="primary" class="rural-button" @click="goToQASystem">进入智能问答系统</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed, watch, nextTick } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { useStore } from 'vuex';
import * as echarts from 'echarts';

const router = useRouter();
const route = useRoute();
const store = useStore();

// 图表引用
const radarChart = ref(null);
const lineChart = ref(null);

// 管理员权限控制
const isAdmin = ref(false); // 实际项目中应该从用户信息或权限系统获取

// 案例库管理相关
const cases = ref([]);
const dialogVisible = ref(false);
const caseForm = ref({
  title: '',
  skills: [],
  tasks: '',
  bottlenecks: ''
});

const skillOptions = ref([
  '农业技术',
  '手工艺',
  '乡村建设',
  '文化传承',
  '经营管理',
  '社区服务'
]);

// 案例上传相关方法
const handleUploadSuccess = (response) => {
  if (response.success) {
    ElMessage.success('上传成功');
    fetchCases(); // 重新获取案例列表
  } else {
    ElMessage.error(response.message || '上传失败');
  }
};

const beforeUpload = (file) => {
  const isValidSize = file.size / 1024 / 1024 < 50;
  if (!isValidSize) {
    ElMessage.error('文件大小不能超过50MB!');
    return false;
  }
  return true;
};

// 案例管理方法
const fetchCases = async () => {
  try {
    const response = await fetch('/api/cases');
    const data = await response.json();
    cases.value = data;
  } catch (error) {
    console.error('获取案例列表失败:', error);
    ElMessage.error('获取案例列表失败');
  }
};

const editCase = (row) => {
  caseForm.value = { ...row };
  dialogVisible.value = true;
};

const deleteCase = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这个案例吗？', '提示', {
      type: 'warning'
    });
    const response = await fetch(`/api/cases/${row.id}`, {
      method: 'DELETE'
    });
    if (response.ok) {
      ElMessage.success('删除成功');
      fetchCases();
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除案例失败:', error);
      ElMessage.error('删除案例失败');
    }
  }
};

const saveCase = async () => {
  try {
    const response = await fetch('/api/cases', {
      method: caseForm.value.id ? 'PUT' : 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(caseForm.value)
    });
    if (response.ok) {
      ElMessage.success('保存成功');
      dialogVisible.value = false;
      fetchCases();
    }
  } catch (error) {
    console.error('保存案例失败:', error);
    ElMessage.error('保存案例失败');
  }
};

// 从Vuex获取测试结果数据
const testResults = computed(() => store.getters.testResults || {
  R: 65, I: 80, A: 75, S: 90, E: 70, C: 60
});

// 霍兰德代码（按分数从高到低排序）
const hollandCode = computed(() => {
  const scores = Object.entries(testResults.value);
  scores.sort((a, b) => b[1] - a[1]);
  return scores.map(item => item[0]).slice(0, 3);
});

// 推荐职业
const recommendedCareers = computed(() => {
  const topCode = hollandCode.value[0];
  const careers = {
    R: ['农业技术员', '手工艺人', '乡村建筑工匠', '农机操作师'],
    I: ['乡村教师', '农业研究员', '生态环保技术员', '乡村医生'],
    A: ['民间艺术传承人', '乡村设计师', '文化活动策划师', '乡村摄影师'],
    S: ['乡村社工', '农村电商服务员', '乡村旅游向导', '社区服务人员'],
    E: ['农村创业者', '合作社管理员', '乡村营销专员', '农产品销售员'],
    C: ['乡村财会人员', '农村信息员', '农村金融服务员', '村务管理员']
  };
  return careers[topCode] || [];
});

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
// const animalCharacters = [
//   {
//     code: 'R',
//     name: '务实的水牛',
//     emoji: '🐃',
//     description: '踏实肯干，专注于具体任务，喜欢用双手创造价值。'
//   },
//   {
//     code: 'I',
//     name: '好奇的猫头鹰',
//     emoji: '🦉',
//     description: '善于思考和分析，喜欢探索未知，追求知识和真理。'
//   },
//   {
//     code: 'A',
//     name: '灵动的孔雀',
//     emoji: '🦚',
//     description: '富有创造力和表现力，追求美感，喜欢非常规的思维方式。'
//   },
//   {
//     code: 'S',
//     name: '温和的绵羊',
//     emoji: '🐑',
//     description: '乐于助人，善解人意，喜欢与人合作，关注他人福祉。'
//   },
//   {
//     code: 'E',
//     name: '果敢的雄狮',
//     emoji: '🦁',
//     description: '有领导能力，善于说服他人，喜欢冒险和竞争。'
//   },
//   {
//     code: 'C',
//     name: '细致的蜜蜂',
//     emoji: '🐝',
//     description: '做事有条理，注重细节，喜欢按规则和程序办事。'
//   }
// ];

// 根据代码获取动物角色
function getAnimalByCode(code) {
  return animalCharacters.find(animal => animal.code === code) || animalCharacters[0];
}

// 根据代码获取颜色
function getColorByCode(code) {
  const colors = {
    R: '#FF6B6B', // 红色
    I: '#4ECDC4', // 青色
    A: '#FFD166', // 黄色
    S: '#6B5CA5', // 紫色
    E: '#FA8334', // 橙色
    C: '#61C9A8'  // 绿色
  };
  return colors[code] || '#CCCCCC';
}

// // 初始化雷达图
// function initRadarChart() {
//   const chart = echarts.init(radarChart.value);
//   const option = {
//     color: ['#d9b38c'],
//     radar: {
//       indicator: [
//         { name: '实用型(R)', max: 100 },
//         { name: '研究型(I)', max: 100 },
//         { name: '艺术型(A)', max: 100 },
//         { name: '社会型(S)', max: 100 },
//         { name: '企业型(E)', max: 100 },
//         { name: '常规型(C)', max: 100 }
//       ],
//       radius: '65%',
//       center: ['50%', '50%'],
//       axisName: {
//         color: '#5d4037',
//         fontFamily: "'STKaiti', 'KaiTi', serif"
//       },
//       splitArea: {
//         areaStyle: {
//           color: ['rgba(139, 69, 19, 0.1)']
//         }
//       },
//       axisLine: {
//         lineStyle: {
//           color: 'rgba(139, 69, 19, 0.2)'
//         }
//       },
//       splitLine: {
//         lineStyle: {
//           color: 'rgba(139, 69, 19, 0.2)'
//         }
//       }
//     },
//     series: [{
//       type: 'radar',
//       data: [{
//         value: [
//           testResults.value.R, 
//           testResults.value.I, 
//           testResults.value.A,
//           testResults.value.S,
//           testResults.value.E,
//           testResults.value.C
//         ],
//         areaStyle: {
//           color: 'rgba(217, 179, 140, 0.2)'
//         },
//         lineStyle: {
//           color: '#d9b38c'
//         },
//         symbolSize: 8,
//         itemStyle: {
//           color: '#8b4513'
//         }
//       }]
//     }]
//   };
//   // const option = {
//   //   radar: {
//   //     indicator: [
//   //       { name: '实用型(R)', max: 100 },
//   //       { name: '研究型(I)', max: 100 },
//   //       { name: '艺术型(A)', max: 100 },
//   //       { name: '社会型(S)', max: 100 },
//   //       { name: '企业型(E)', max: 100 },
//   //       { name: '常规型(C)', max: 100 }
//   //     ],
//   //     radius: '65%',
//   //     axisName: {
//   //       color: '#5d4037',
//   //       fontFamily: "'STKaiti', 'KaiTi', serif"
//   //     },
//   //     splitArea: {
//   //       areaStyle: {
//   //         color: ['rgba(139, 69, 19, 0.1)']
//   //       }
//   //     },
//   //     axisLine: {
//   //       lineStyle: {
//   //         color: 'rgba(139, 69, 19, 0.2)'
//   //       }
//   //     },
//   //     splitLine: {
//   //       lineStyle: {
//   //         color: 'rgba(139, 69, 19, 0.2)'
//   //       }
//   //     }
//   //   },
//   //   series: [{
//   //     type: 'radar',
//   //     data: [{
//   //       value: [
//   //         testResults.value.R, 
//   //         testResults.value.I, 
//   //         testResults.value.A,
//   //         testResults.value.S,
//   //         testResults.value.E,
//   //         testResults.value.C
//   //       ],
//   //       areaStyle: {
//   //         color: 'rgba(217, 179, 140, 0.2)'
//   //       },
//   //       lineStyle: {
//   //         color: '#d9b38c'
//   //       },
//   //       symbolSize: 8,
//   //       itemStyle: {
//   //         color: '#8b4513'
//   //       }
//   //     }]
//   //   }]
//   // };
  
//   chart.setOption(option);
//   return chart;
// }


// function initRadarChart() {
//   const chart = echarts.init(radarChart.value);
  
//   const option = {
//     // 新增标题样式
//     title: {
//       text: '职业性格测评结果',
//       left: 'center',
//       textStyle: {
//         color: '#654321',
//         fontSize: 20,
//         fontFamily: 'Microsoft YaHei',
//         fontWeight: 'bold'
//       }
//     },
    
//     radar: {
//       indicator: [
//         { name: '实用型(R)', max: 100 },
//         { name: '研究型(I)', max: 100 },
//         { name: '艺术型(A)', max: 100 },
//         { name: '社会型(S)', max: 100 },
//         { name: '企业型(E)', max: 100 },
//         { name: '常规型(C)', max: 100 }
//       ],
//       radius: '75%',  // 增大半径
//       center: ['50%', '55%'],  // 调整中心位置
      
//       // 增强坐标轴样式
//       axisName: {
//         color: '#654321',
//         fontSize: 14,
//         fontFamily: 'Microsoft YaHei',
//         fontWeight: 'normal',
//         borderRadius: 4,
//         padding: [3, 5]
//       },
      
//       // 优化背景网格
//       splitArea: {
//         areaStyle: {
//           color: ['rgba(210,180,140,0.3)', 'rgba(245,245,220,0.2)'],  // 双色交替
//         }
//       },
      
//       // 改进轴线样式
//       axisLine: {
//         lineStyle: {
//           color: '#cdaa7d',
//           width: 2,
//           type: 'dashed'
//         }
//       },
      
//       // 优化分割线
//       splitLine: {
//         lineStyle: {
//           color: '#cdaa7d',
//           width: 1.5,
//           type: 'dotted'
//         }
//       }
//     },
    
//     // 新增渐变颜色系列
//     series: [{
//       type: 'radar',
//       data: [{
//         value: [
//           testResults.value.R, 
//           testResults.value.I, 
//           testResults.value.A,
//           testResults.value.S,
//           testResults.value.E,
//           testResults.value.C
//         ],
//         name: '能力维度',
//         // 增强区域样式
//         areaStyle: {
//           color: new echarts.graphic.RadialGradient(0.5, 0.5, 0.7, [{
//             offset: 0,
//             color: 'rgba(255,215,0,0.8)'
//           }, {
//             offset: 1,
//             color: 'rgba(218,165,32,0.3)'
//           }])
//         },
//         // 改进线条样式
//         lineStyle: {
//           color: '#daa520',
//           width: 3,
//           shadowColor: 'rgba(218,165,32,0.5)',
//           shadowBlur: 10,
//           shadowOffsetY: 3
//         },
//         // 优化数据点
//         symbol: 'circle',
//         symbolSize: 12,
//         itemStyle: {
//           color: '#ffffff',
//           borderColor: '#daa520',
//           borderWidth: 2,
//           shadowColor: 'rgba(218,165,32,0.5)',
//           shadowBlur: 5
//         }
//       }]
//     }],
    
//     // 新增动画配置
//     animation: true,
//     animationDuration: 2000,
//     animationEasing: 'elasticOut',
    
//     // 添加提示框样式
//     tooltip: {
//       trigger: 'item',
//       backgroundColor: 'rgba(245,245,220,0.95)',
//       borderColor: '#daa520',
//       borderWidth: 1,
//       textStyle: {
//         color: '#654321',
//         fontSize: 14
//       }
//     }
//   };
  
//   chart.setOption(option);
//   return chart;
// }



//初始化雷达图
function initRadarChart() {
  const chart = echarts.init(radarChart.value);
  
  const option = {
    radar: {
      indicator: [
        { name: '实用型(R)', max: 100 },
        { name: '研究型(I)', max: 100 },
        { name: '艺术型(A)', max: 100 },
        { name: '社会型(S)', max: 100 },
        { name: '企业型(E)', max: 100 },
        { name: '常规型(C)', max: 100 }
      ],
      radius: '65%',
      axisName: {
        color: '#5d4037',
        fontFamily: "'STKaiti', 'KaiTi', serif"
      },
      splitArea: {
        areaStyle: {
          color: ['rgba(139, 69, 19, 0.1)']
        }
      },
      axisLine: {
        lineStyle: {
          color: 'rgba(139, 69, 19, 0.2)'
        }
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(139, 69, 19, 0.2)'
        }
      }
    },
    series: [{
      type: 'radar',
      data: [{
        value: [
          testResults.value.R, 
          testResults.value.I, 
          testResults.value.A,
          testResults.value.S,
          testResults.value.E,
          testResults.value.C
        ],
        areaStyle: {
          color: 'rgba(217, 179, 140, 0.2)'
        },
        lineStyle: {
          color: '#d9b38c'
        },
        symbolSize: 8,
        itemStyle: {
          color: '#8b4513'
        }
      }]
    }]
  };
  
  chart.setOption(option);
  return chart;
}


//只要求美化图表
// 初始化能力成长曲线图
function initLineChart() {
  const chart = echarts.init(lineChart.value);
  
  // 模拟历史数据
  const historicalData = [
    { month: '1月', R: 40, I: 50, A: 45, S: 60, E: 35, C: 30 },
    { month: '2月', R: 45, I: 55, A: 50, S: 65, E: 40, C: 35 },
    { month: '3月', R: 50, I: 60, A: 55, S: 70, E: 45, C: 40 },
    { month: '4月', R: 55, I: 65, A: 60, S: 75, E: 50, C: 45 },
    { month: '5月', R: 60, I: 70, A: 65, S: 80, E: 55, C: 50 },
    { month: '6月', R: 65, I: 80, A: 75, S: 90, E: 70, C: 60 }
  ];
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['实用型(R)', '研究型(I)', '艺术型(A)', '社会型(S)', '企业型(E)', '常规型(C)'],
      textStyle: {
        color: '#5d4037',
        fontFamily: "'STKaiti', 'KaiTi', serif"
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: historicalData.map(data => data.month),
      axisLine: {
        lineStyle: {
          color: 'rgba(139, 69, 19, 0.2)'
        }
      },
      axisLabel: {
        color: '#5d4037'
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        lineStyle: {
          color: 'rgba(139, 69, 19, 0.2)'
        }
      },
      axisLabel: {
        color: '#5d4037'
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(139, 69, 19, 0.1)'
        }
      }
    },
    series: [
      {
        name: '实用型(R)',
        type: 'line',
        data: historicalData.map(data => data.R),
        lineStyle: {
          color: '#FF6B6B'
        },
        areaStyle: {
          color: 'rgba(255, 107, 107, 0.1)'
        },
        smooth: true
      },
      {
        name: '研究型(I)',
        type: 'line',
        data: historicalData.map(data => data.I),
        lineStyle: {
          color: '#4ECDC4'
        },
        areaStyle: {
          color: 'rgba(78, 205, 196, 0.1)'
        },
        smooth: true
      },
      {
        name: '艺术型(A)',
        type: 'line',
        data: historicalData.map(data => data.A),
        lineStyle: {
          color: '#FFD166'
        },
        areaStyle: {
          color: 'rgba(255, 209, 102, 0.1)'
        },
        smooth: true
      },
      {
        name: '社会型(S)',
        type: 'line',
        data: historicalData.map(data => data.S),
        lineStyle: {
          color: '#6B5CA5'
        },
        areaStyle: {
          color: 'rgba(107, 92, 165, 0.1)'
        },
        smooth: true
      },
      {
        name: '企业型(E)',
        type: 'line',
        data: historicalData.map(data => data.E),
        lineStyle: {
          color: '#FA8334'
        },
        areaStyle: {
          color: 'rgba(250, 131, 52, 0.1)'
        },
        smooth: true
      },
      {
        name: '常规型(C)',
        type: 'line',
        data: historicalData.map(data => data.C),
        lineStyle: {
          color: '#61C9A8'
        },
        areaStyle: {
          color: 'rgba(97, 201, 168, 0.1)'
        },
        smooth: true
      }
    ]
  };
  
  chart.setOption(option);
  return chart;
}







// // 初始化能力成长曲线图
// function initLineChart() {
//   const chart = echarts.init(lineChart.value);
  
//   // 模拟历史数据
//   const historicalData = [
//     { month: '1月', R: 40, I: 50, A: 45, S: 60, E: 35, C: 30 },
//     { month: '2月', R: 45, I: 55, A: 50, S: 65, E: 40, C: 35 },
//     { month: '3月', R: 50, I: 60, A: 55, S: 70, E: 45, C: 40 },
//     { month: '4月', R: 55, I: 65, A: 60, S: 75, E: 50, C: 45 },
//     { month: '5月', R: 60, I: 70, A: 65, S: 80, E: 55, C: 50 },
//     { month: '6月', R: 65, I: 80, A: 75, S: 90, E: 70, C: 60 }
//   ];
  
//   // const option = {
//   //   tooltip: {
//   //     trigger: 'axis'
//   //   },
//   //   legend: {
//   //     data: ['实用型(R)', '研究型(I)', '艺术型(A)', '社会型(S)', '企业型(E)', '常规型(C)'],
//   //     textStyle: {
//   //       color: '#5d4037',
//   //       fontFamily: "'STKaiti', 'KaiTi', serif"
//   //     }
//   //   },
//   //   grid: {
//   //     left: '3%',
//   //     right: '4%',
//   //     bottom: '3%',
//   //     containLabel: true
//   //   },
//   //   xAxis: {
//   //     type: 'category',
//   //     boundaryGap: false,
//   //     data: historicalData.map(data => data.month),
//   //     axisLine: {
//   //       lineStyle: {
//   //         color: 'rgba(139, 69, 19, 0.2)'
//   //       }
//   //     },
//   //     axisLabel: {
//   //       color: '#5d4037'
//   //     }
//   //   },
//   //   yAxis: {
//   //     type: 'value',
//   //     axisLine: {
//   //       lineStyle: {
//   //         color: 'rgba(139, 69, 19, 0.2)'
//   //       }
//   //     },
//   //     axisLabel: {
//   //       color: '#5d4037'
//   //     },
//   //     splitLine: {
//   //       lineStyle: {
//   //         color: 'rgba(139, 69, 19, 0.1)'
//   //       }
//   //     }
//   //   },
//   //   series: [
//   //     {
//   //       name: '实用型(R)',
//   //       type: 'line',
//   //       data: historicalData.map(data => data.R),
//   //       lineStyle: {
//   //         color: '#FF6B6B'
//   //       },
//   //       areaStyle: {
//   //         color: 'rgba(255, 107, 107, 0.1)'
//   //       },
//   //       smooth: true
//   //     },
//   //     {
//   //       name: '研究型(I)',
//   //       type: 'line',
//   //       data: historicalData.map(data => data.I),
//   //       lineStyle: {
//   //         color: '#4ECDC4'
//   //       },
//   //       areaStyle: {
//   //         color: 'rgba(78, 205, 196, 0.1)'
//   //       },
//   //       smooth: true
//   //     },
//   //     {
//   //       name: '艺术型(A)',
//   //       type: 'line',
//   //       data: historicalData.map(data => data.A),
//   //       lineStyle: {
//   //         color: '#FFD166'
//   //       },
//   //       areaStyle: {
//   //         color: 'rgba(255, 209, 102, 0.1)'
//   //       },
//   //       smooth: true
//   //     },
//   //     {
//   //       name: '社会型(S)',
//   //       type: 'line',
//   //       data: historicalData.map(data => data.S),
//   //       lineStyle: {
//   //         color: '#6B5CA5'
//   //       },
//   //       areaStyle: {
//   //         color: 'rgba(107, 92, 165, 0.1)'
//   //       },
//   //       smooth: true
//   //     },
//   //     {
//   //       name: '企业型(E)',
//   //       type: 'line',
//   //       data: historicalData.map(data => data.E),
//   //       lineStyle: {
//   //         color: '#FA8334'
//   //       },
//   //       areaStyle: {
//   //         color: 'rgba(250, 131, 52, 0.1)'
//   //       },
//   //       smooth: true
//   //     },
//   //     {
//   //       name: '常规型(C)',
//   //       type: 'line',
//   //       data: historicalData.map(data => data.C),
//   //       lineStyle: {
//   //         color: '#61C9A8'
//   //       },
//   //       areaStyle: {
//   //         color: 'rgba(97, 201, 168, 0.1)'
//   //       },
//   //       smooth: true
//   //     }
//   //   ]
//   // };
  
//   const option = {
//     // title: {
//     //   text: '能力成长趋势',
//     //   left: 'center',
//     //   textStyle: {
//     //     color: '#5d4037',
//     //     fontSize: 18,
//     //     fontWeight: 'bold'
//     //   }
//     // },
//     tooltip: {
//       trigger: 'axis',
//       axisPointer: {
//         type: 'shadow'
//       }
//     },
//     legend: {
//       data: ['实用型(R)', '研究型(I)', '艺术型(A)', '社会型(S)', '企业型(E)', '常规型(C)'],
//       top: 30,
//       textStyle: {
//         color: '#5d4037',
//         fontFamily: 'Microsoft YaHei'
//       }
//     },
//     grid: {
//       left: '3%',
//       right: '4%',
//       top: 80,
//       bottom: '3%',
//       containLabel: true
//     },
//     toolbox: {
//       feature: {
//         saveAsImage: {
//           title: '保存为图片',
//           pixelRatio: 2
//         }
//       },
//       right: 20,
//       top: 20
//     },
//     xAxis: {
//       type: 'category',
//       boundaryGap: false,
//       data: historicalData.map(data => data.month),
//       axisLine: {
//         lineStyle: {
//           color: '#5d4037',
//           width: 2
//         }
//       },
//       axisLabel: {
//         color: '#5d4037'
//       }
//     },
//     yAxis: {
//       type: 'value',
//       axisLine: {
//         show: false
//       },
//       axisLabel: {
//         color: '#5d4037'
//       },
//       splitLine: {
//         lineStyle: {
//           color: 'rgba(93, 64, 55, 0.1)'
//         }
//       }
//     },
//     series: [
//       {
//         name: '实用型(R)',
//         type: 'line',
//         stack: '总量',
//         data: historicalData.map(data => data.R),
//         lineStyle: {
//           width: 3,
//           color: '#FF6B6B'
//         },
//         areaStyle: {
//           color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
//             { offset: 0, color: 'rgba(255, 107, 107, 0.5)' },
//             { offset: 1, color: 'rgba(255, 107, 107, 0.1)' }
//           ])
//         },
//         symbol: 'circle',
//         symbolSize: 8,
//         smooth: true
//       },
//       {
//         name: '研究型(I)',
//         type: 'line',
//         stack: '总量',
//         data: historicalData.map(data => data.I),
//         lineStyle: {
//           width: 3,
//           color: '#4ECDC4'
//         },
//         areaStyle: {
//           color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
//             { offset: 0, color: 'rgba(78, 205, 196, 0.5)' },
//             { offset: 1, color: 'rgba(78, 205, 196, 0.1)' }
//           ])
//         },
//         symbol: 'circle',
//         symbolSize: 8,
//         smooth: true
//       },
//       {
//         name: '艺术型(A)',
//         type: 'line',
//         stack: '总量',
//         data: historicalData.map(data => data.A),
//         lineStyle: {
//           width: 3,
//           color: '#FFD166'
//         },
//         areaStyle: {
//           color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
//             { offset: 0, color: 'rgba(255, 209, 102, 0.5)' },
//             { offset: 1, color: 'rgba(255, 209, 102, 0.1)' }
//           ])
//         },
//         symbol: 'circle',
//         symbolSize: 8,
//         smooth: true
//       },
//       {
//         name: '社会型(S)',
//         type: 'line',
//         stack: '总量',
//         data: historicalData.map(data => data.S),
//         lineStyle: {
//           width: 3,
//           color: '#6B5CA5'
//         },
//         areaStyle: {
//           color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
//             { offset: 0, color: 'rgba(107, 92, 165, 0.5)' },
//             { offset: 1, color: 'rgba(107, 92, 165, 0.1)' }
//           ])
//         },
//         symbol: 'circle',
//         symbolSize: 8,
//         smooth: true
//       },
//       {
//         name: '企业型(E)',
//         type: 'line',
//         stack: '总量',
//         data: historicalData.map(data => data.E),
//         lineStyle: {
//           width: 3,
//           color: '#FA8334'
//         },
//         areaStyle: {
//           color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
//             { offset: 0, color: 'rgba(250, 131, 52, 0.5)' },
//             { offset: 1, color: 'rgba(250, 131, 52, 0.1)' }
//           ])
//         },
//         symbol: 'circle',
//         symbolSize: 8,
//         smooth: true
//       },
//       {
//         name: '常规型(C)',
//         type: 'line',
//         stack: '总量',
//         data: historicalData.map(data => data.C),
//         lineStyle: {
//           width: 3,
//           color: '#61C9A8'
//         },
//         areaStyle: {
//           color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
//             { offset: 0, color: 'rgba(97, 201, 168, 0.5)' },
//             { offset: 1, color: 'rgba(97, 201, 168, 0.1)' }
//           ])
//         },
//         symbol: 'circle',
//         symbolSize: 8,
//         smooth: true
//       }
//     ],
//     animationDuration: 1500,
//     animationEasing: 'cubicOut'
//   };




//   chart.setOption(option);
//   return chart;
// }

// function initLineChart() {
//   const chart = echarts.init(lineChart.value);
  
//   // 模拟历史数据
//   const historicalData = [
//     { month: '1月', R: 40, I: 50, A: 45, S: 60, E: 35, C: 30 },
//     { month: '2月', R: 45, I: 55, A: 50, S: 65, E: 40, C: 35 },
//     { month: '3月', R: 50, I: 60, A: 55, S: 70, E: 45, C: 40 },
//     { month: '4月', R: 55, I: 65, A: 60, S: 75, E: 50, C: 45 },
//     { month: '5月', R: 60, I: 70, A: 65, S: 80, E: 55, C: 50 },
//     { month: '6月', R: 65, I: 80, A: 75, S: 90, E: 70, C: 60 }
//   ];

//   const option = {
//     title: {
//       text: '能力成长趋势分析',
//       left: 'center',
//       textStyle: {
//         color: '#654321',
//         fontSize: 20,
//         fontFamily: 'Microsoft YaHei',
//         fontWeight: 'bold',
//         letterSpacing: 2
//       }
//     },

//     tooltip: {
//       trigger: 'axis',
//       backgroundColor: 'rgba(255,250,240,0.96)',
//       borderColor: '#d4af37',
//       borderWidth: 1,
//       textStyle: {
//         color: '#654321',
//         fontSize: 14
//       },
//       axisPointer: {
//         type: 'shadow',
//         label: {
//           backgroundColor: '#d4af37'
//         }
//       }
//     },

//     legend: {
//       data: ['实用型(R)', '研究型(I)', '艺术型(A)', '社会型(S)', '企业型(E)', '常规型(C)'],
//       top: 30,
//       textStyle: {
//         color: '#654321',
//         fontSize: 12,
//         fontFamily: 'Microsoft YaHei'
//       },
//       itemWidth: 16,
//       itemHeight: 8,
//       itemGap: 12
//     },

//     grid: {
//       left: '5%',
//       right: '5%',
//       top: 100,
//       bottom: '8%',
//       containLabel: true
//     },

//     xAxis: {
//       type: 'category',
//       boundaryGap: false,
//       data: historicalData.map(data => data.month),
//       axisLine: {
//         lineStyle: {
//           color: '#cdaa7d',
//           width: 2
//         }
//       },
//       axisLabel: {
//         color: '#654321',
//         fontSize: 12,
//         margin: 16
//       },
//       axisTick: {
//         show: true,
//         length: 6,
//         lineStyle: {
//           color: '#cdaa7d'
//         }
//       }
//     },

//     yAxis: {
//       type: 'value',
//       axisLine: {
//         show: false
//       },
//       axisLabel: {
//         color: '#654321',
//         fontSize: 12
//       },
//       splitLine: {
//         lineStyle: {
//           color: 'rgba(205,170,125,0.15)',
//           type: 'dashed'
//         }
//       }
//     },

//     series: [
//       {
//         name: '实用型(R)',
//         type: 'line',
//         data: historicalData.map(data => data.R),
//         lineStyle: {
//           width: 3,
//           color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [{
//             offset: 0,
//             color: '#ff7f5c'
//           }, {
//             offset: 1,
//             color: '#ffb347'
//           }]),
//           shadowColor: 'rgba(255,115,100,0.3)',
//           shadowBlur: 10,
//           shadowOffsetY: 8
//         },
//         areaStyle: {
//           color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{
//             offset: 0,
//             color: 'rgba(255,127,92,0.25)'
//           }, {
//             offset: 1,
//             color: 'rgba(255,179,71,0.05)'
//           }])
//         },
//         symbol: 'circle',
//         symbolSize: 8,
//         itemStyle: {
//           color: '#ffffff',
//           borderColor: '#ff7f5c',
//           borderWidth: 2
//         },
//         smooth: true,
//         animationDelay: 100
//       },
//       {
//         name: '研究型(I)',
//         type: 'line',
//         data: historicalData.map(data => data.I),
//         lineStyle: {
//           width: 3,
//           color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [{
//             offset: 0,
//             color: '#4ecdc4'
//           }, {
//             offset: 1,
//             color: '#45b7af'
//           }]),
//           shadowColor: 'rgba(78,205,196,0.3)',
//           shadowBlur: 10,
//           shadowOffsetY: 8
//         },
//         areaStyle: {
//           color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{
//             offset: 0,
//             color: 'rgba(78,205,196,0.25)'
//           }, {
//             offset: 1,
//             color: 'rgba(69,183,175,0.05)'
//           }])
//         },
//         symbol: 'circle',
//         symbolSize: 8,
//         itemStyle: {
//           color: '#ffffff',
//           borderColor: '#4ecdc4',
//           borderWidth: 2
//         },
//         smooth: true,
//         animationDelay: 200
//       },
//       {
//         name: '艺术型(A)',
//         type: 'line',
//         data: historicalData.map(data => data.A),
//         lineStyle: {
//           width: 3,
//           color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [{
//             offset: 0,
//             color: '#ffd166'
//           }, {
//             offset: 1,
//             color: '#f7b731'
//           }]),
//           shadowColor: 'rgba(255,209,102,0.3)',
//           shadowBlur: 10,
//           shadowOffsetY: 8
//         },
//         areaStyle: {
//           color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{
//             offset: 0,
//             color: 'rgba(255,209,102,0.25)'
//           }, {
//             offset: 1,
//             color: 'rgba(247,183,49,0.05)'
//           }])
//         },
//         symbol: 'circle',
//         symbolSize: 8,
//         itemStyle: {
//           color: '#ffffff',
//           borderColor: '#ffd166',
//           borderWidth: 2
//         },
//         smooth: true,
//         animationDelay: 300
//       },
//       {
//         name: '社会型(S)',
//         type: 'line',
//         data: historicalData.map(data => data.S),
//         lineStyle: {
//           width: 3,
//           color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [{
//             offset: 0,
//             color: '#6b5ca5'
//           }, {
//             offset: 1,
//             color: '#9b59b6'
//           }]),
//           shadowColor: 'rgba(107,92,165,0.3)',
//           shadowBlur: 10,
//           shadowOffsetY: 8
//         },
//         areaStyle: {
//           color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{
//             offset: 0,
//             color: 'rgba(107,92,165,0.25)'
//           }, {
//             offset: 1,
//             color: 'rgba(155,89,182,0.05)'
//           }])
//         },
//         symbol: 'circle',
//         symbolSize: 8,
//         itemStyle: {
//           color: '#ffffff',
//           borderColor: '#6b5ca5',
//           borderWidth: 2
//         },
//         smooth: true,
//         animationDelay: 400
//       },
//       {
//         name: '企业型(E)',
//         type: 'line',
//         data: historicalData.map(data => data.E),
//         lineStyle: {
//           width: 3,
//           color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [{
//             offset: 0,
//             color: '#fa8334'
//           }, {
//             offset: 1,
//             color: '#fd7e14'
//           }]),
//           shadowColor: 'rgba(250,131,52,0.3)',
//           shadowBlur: 10,
//           shadowOffsetY: 8
//         },
//         areaStyle: {
//           color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{
//             offset: 0,
//             color: 'rgba(250,131,52,0.25)'
//           }, {
//             offset: 1,
//             color: 'rgba(253,126,20,0.05)'
//           }])
//         },
//         symbol: 'circle',
//         symbolSize: 8,
//         itemStyle: {
//           color: '#ffffff',
//           borderColor: '#fa8334',
//           borderWidth: 2
//         },
//         smooth: true,
//         animationDelay: 500
//       },
//       {
//         name: '常规型(C)',
//         type: 'line',
//         data: historicalData.map(data => data.C),
//         lineStyle: {
//           width: 3,
//           color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [{
//             offset: 0,
//             color: '#61c9a8'
//           }, {
//             offset: 1,
//             color: '#48b884'
//           }]),
//           shadowColor: 'rgba(97,201,168,0.3)',
//           shadowBlur: 10,
//           shadowOffsetY: 8
//         },
//         areaStyle: {
//           color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{
//             offset: 0,
//             color: 'rgba(97,201,168,0.25)'
//           }, {
//             offset: 1,
//             color: 'rgba(72,184,132,0.05)'
//           }])
//         },
//         symbol: 'circle',
//         symbolSize: 8,
//         itemStyle: {
//           color: '#ffffff',
//           borderColor: '#61c9a8',
//           borderWidth: 2
//         },
//         smooth: true,
//         animationDelay: 600
//       }
//     ],

//     animation: true,
//     animationDuration: 1500,
//     animationEasing: 'cubicOut',
//     animationDelay: function(idx) {
//       return idx * 100;
//     }
//   };

//   chart.setOption(option);
//   return chart;
// }

// 页面导航
function goToHome() {
  router.push('/');
}

function goToQASystem() {
  router.push('/qa-system');
}

// 监听路由变化
watch(
  () => route.path,
  (newPath, oldPath) => {
    if (newPath === '/test-result') {
      // 重新获取数据并更新图表
      nextTick(() => {
        initCharts();
      });
    }
  }
);

// 存储图表实例的引用
let radarChartInstance = null;
let lineChartInstance = null;

// 初始化图表的方法
const initCharts = () => {
  // 先销毁已有的图表实例
  if (radarChartInstance) {
    radarChartInstance.dispose();
    radarChartInstance = null;
  }
  if (lineChartInstance) {
    lineChartInstance.dispose();
    lineChartInstance = null;
  }
  
  // 确保DOM元素已经渲染
  if (radarChart.value && lineChart.value) {
    radarChartInstance = initRadarChart();
    lineChartInstance = initLineChart();
  }
  
  return { radarChartInstance, lineChartInstance };
};

// 响应式调整图表大小的处理函数
const handleResize = () => {
  if (radarChartInstance) radarChartInstance.resize();
  if (lineChartInstance) lineChartInstance.resize();
};

onMounted(() => {
  // 初始化图表
  nextTick(() => {
    initCharts();
  });
  
  // 添加窗口大小变化监听
  window.addEventListener('resize', handleResize);
});

onUnmounted(() => {
  // 移除窗口大小变化监听
  window.removeEventListener('resize', handleResize);
  
  // 销毁图表实例
  if (radarChartInstance) {
    radarChartInstance.dispose();
    radarChartInstance = null;
  }
  if (lineChartInstance) {
    lineChartInstance.dispose();
    lineChartInstance = null;
  }
});

</script>

<style scoped>
.test-result-container {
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

.result-summary {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 2rem;
  padding: 20px;
  background-color: rgba(255, 255, 255, 0.5);
  border-radius: 8px;
  border: 1px solid #d9b38c;
}

.holland-code-section {
  text-align: center;
}

.code-display {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin: 15px 0;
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
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.animal-result {
  margin-top: 20px;
}

.animal-display {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 20px;
  margin-top: 10px;
}

.animal-icon {
  font-size: 2rem;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f0e6d2;
  border-radius: 50%;
  border: 2px solid #d9b38c;
}

.animal-icon.large {
  font-size: 3rem;
  width: 80px;
  height: 80px;
}

.animal-r { background-color: rgba(255, 107, 107, 0.2); }
.animal-i { background-color: rgba(78, 205, 196, 0.2); }
.animal-a { background-color: rgba(255, 209, 102, 0.2); }
.animal-s { background-color: rgba(107, 92, 165, 0.2); }
.animal-e { background-color: rgba(250, 131, 52, 0.2); }
.animal-c { background-color: rgba(97, 201, 168, 0.2); }

.visualization-section {
  display: flex;
  flex-wrap: wrap;
  gap: 30px;
  margin-bottom: 2rem;
}

.chart-container {
  flex: 1;
  min-width: 300px;
  background-color: rgba(255, 255, 255, 0.7);
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border: 1px solid #d9b38c;
}

.chart-container h3 {
  color: #8b4513;
  text-align: center;
  margin-bottom: 15px;
}

.radar-chart, .line-chart {
  height: 500px;
  margin-top: 100px;
  position: relative;
}

.career-suggestions {
  background-color: rgba(255, 255, 255, 0.7);
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 2rem;
  border: 1px solid #d9b38c;
}

.career-suggestions h3 {
  color: #8b4513;
  margin-bottom: 15px;
}

.rural-list {
  list-style-type: none;
  padding: 0;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 10px;
}

.rural-list li {
  background-color: rgba(217, 179, 140, 0.2);
  padding: 10px 15px;
  border-radius: 4px;
  border-left: 3px solid #d9b38c;
}

.case-library-section {
  background-color: rgba(255, 255, 255, 0.7);
  border-radius: 8px;
  padding: 20px;
  margin: 2rem 0;
  border: 1px solid #d9b38c;
}

.case-library-section h3 {
  color: #8b4513;
  margin-bottom: 20px;
  position: relative;
  padding-left: 20px;
}

.case-library-section h3::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 20px;
  background-color: #d9b38c;
  border-radius: 2px;
}

.case-upload {
  border: 2px dashed #d9b38c;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  background-color: rgba(217, 179, 140, 0.1);
  margin-bottom: 20px;
}

.el-upload__tip {
  color: #8b4513;
  margin-top: 10px;
  font-size: 0.9rem;
}

.rural-table {
  margin-top: 20px;
  border: 1px solid #d9b38c;
  border-radius: 8px;
  overflow: hidden;
}

.rural-table .el-table__header th {
  background-color: rgba(217, 179, 140, 0.2);
  color: #8b4513;
  font-family: 'STKaiti', 'KaiTi', serif;
}

.rural-table .el-table__row {
  background-color: rgba(255, 255, 255, 0.8);
}

.rural-table .el-table__row:hover {
  background-color: rgba(217, 179, 140, 0.1);
}

.rural-dialog .el-dialog__header {
  background-color: rgba(217, 179, 140, 0.2);
  padding: 15px 20px;
  margin: 0;
  border-bottom: 1px solid #d9b38c;
}

.rural-dialog .el-dialog__title {
  color: #8b4513;
  font-family: 'STKaiti', 'KaiTi', serif;
  font-size: 1.2rem;
}

.rural-dialog .el-dialog__body {
  padding: 20px;
  background-color: #f9f6e9;
}

.rural-dialog .el-form-item__label {
  color: #8b4513;
  font-family: 'STKaiti', 'KaiTi', serif;
}

.rural-dialog .el-input__inner,
.rural-dialog .el-textarea__inner {
  border-color: #d9b38c;
  background-color: rgba(255, 255, 255, 0.8);
}

.rural-dialog .el-dialog__footer {
  background-color: rgba(217, 179, 140, 0.1);
  padding: 15px 20px;
  border-top: 1px solid #d9b38c;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
}

.rural-button {
  background-color: #d9b38c;
  color: #fff;
  border: none;
  border-radius: 4px;
  padding: 10px 20px;
  font-family: 'STKaiti', 'KaiTi', serif;
  transition: background-color 0.3s;
}

.rural-button:hover {
  background-color: #c19a78;
}

@media (max-width: 768px) {
  .visualization-section {
    flex-direction: column;
  }
  
  .chart-container {
    width: 100%;
  }
  
  .action-buttons {
    flex-direction: column;
  }
}
</style>