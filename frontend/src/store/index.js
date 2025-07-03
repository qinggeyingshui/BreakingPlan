import { createStore } from 'vuex'

const store = createStore({
  state() {
    return {
      // 用户认证相关状态
      user: null,
      token: localStorage.getItem('token') || null,
      loading: false,
      
      // 霍兰德测评相关状态
      hollandTest: {
        currentStep: 'intro', // intro, test, result
        currentQuestionIndex: 0,
        answers: [],
        results: {
          R: 0, // 实用型
          I: 0, // 研究型
          A: 0, // 艺术型
          S: 0, // 社会型
          E: 0, // 企业型
          C: 0  // 常规型
        },
        topCodes: []
      }
    }
  },
  
  mutations: {
    // 用户认证相关mutations
    setLoading(state, loading) {
      state.loading = loading;
    },
    
    setUser(state, user) {
      state.user = user;
    },
    
    setToken(state, token) {
      state.token = token;
      if (token) {
        localStorage.setItem('token', token);
      } else {
        localStorage.removeItem('token');
      }
    },
    
    logout(state) {
      state.user = null;
      state.token = null;
      localStorage.removeItem('token');
    },
    
    // 设置当前测评步骤
    setCurrentStep(state, step) {
      state.hollandTest.currentStep = step;
    },
    
    // 设置当前问题索引
    setCurrentQuestionIndex(state, index) {
      state.hollandTest.currentQuestionIndex = index;
    },
    
    // 记录答案
    recordAnswer(state, { index, answer }) {
      // 确保answers数组有足够长度
      while (state.hollandTest.answers.length <= index) {
        state.hollandTest.answers.push('');
      }
      state.hollandTest.answers[index] = answer;
    },
    
    // 更新测评结果
    updateResults(state, results) {
      state.hollandTest.results = { ...results };
    },
    
    // 设置排序后的顶部代码
    setTopCodes(state, codes) {
      state.hollandTest.topCodes = [...codes];
    },
    
    // 重置测评
    resetTest(state) {
      state.hollandTest.currentStep = 'intro';
      state.hollandTest.currentQuestionIndex = 0;
      state.hollandTest.answers = [];
      state.hollandTest.results = {
        R: 0, I: 0, A: 0, S: 0, E: 0, C: 0
      };
      state.hollandTest.topCodes = [];
    }
  },
  
  actions: {
    // 用户登录
    async login({ commit }, loginData) {
      commit('setLoading', true);
      try {
        const response = await fetch('http://localhost:8888/api/user/login', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify(loginData)
        });
        
        if (!response.ok) {
          const errorData = await response.json();
          throw new Error(errorData.message || '登录失败');
        }
        
        const result = await response.json();
        
        if (result.code !== 200) {
          throw new Error(result.message || '登录失败');
        }
        
        // 保存token和用户信息
        commit('setToken', result.data.token);
        commit('setUser', result.data.user);
        
        return result.data;
      } catch (error) {
        throw error;
      } finally {
        commit('setLoading', false);
      }
    },
    
    // 用户注册
    async register({ commit }, registerData) {
      commit('setLoading', true);
      try {
        const response = await fetch('http://localhost:8888/api/user/register', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify(registerData)
        });
        
        if (!response.ok) {
          const errorData = await response.json();
          throw new Error(errorData.message || '注册失败');
        }
        
        const result = await response.json();
        
        if (result.code !== 200) {
          throw new Error(result.message || '注册失败');
        }
        
        return result.data;
      } catch (error) {
        throw error;
      } finally {
        commit('setLoading', false);
      }
    },
    
    // 用户登出
    logout({ commit }) {
      commit('logout');
    },
    
    // 开始测评
    startTest({ commit }) {
      commit('resetTest');
      commit('setCurrentStep', 'test');
      commit('setCurrentQuestionIndex', 0);
    },
    
    // 下一题
    nextQuestion({ state, commit }, answer) {
      const currentIndex = state.hollandTest.currentQuestionIndex;
      
      // 记录答案
      commit('recordAnswer', { index: currentIndex, answer });
      
      // 更新结果
      const results = { ...state.hollandTest.results };
      results[answer] += 10;
      commit('updateResults', results);
      
      // 前进到下一题
      commit('setCurrentQuestionIndex', currentIndex + 1);
    },
    
    // 上一题
    prevQuestion({ state, commit }) {
      const currentIndex = state.hollandTest.currentQuestionIndex;
      if (currentIndex > 0) {
        // 减去上一个答案的分数
        const prevAnswer = state.hollandTest.answers[currentIndex];
        if (prevAnswer) {
          const results = { ...state.hollandTest.results };
          results[prevAnswer] -= 10;
          commit('updateResults', results);
        }
        
        // 返回上一题
        commit('setCurrentQuestionIndex', currentIndex - 1);
      }
    },
    
    // 完成测试
    finishTest({ state, commit }) {
      // 标准化结果，使总和为100%
      const results = { ...state.hollandTest.results };
      const total = Object.values(results).reduce((sum, val) => sum + val, 0);
      
      if (total > 0) {
        for (const key in results) {
          results[key] = Math.round((results[key] / total) * 100);
        }
      }
      
      commit('updateResults', results);
      
      // 计算排序后的前三个代码
      const sortedCodes = Object.entries(results)
        .sort((a, b) => b[1] - a[1])
        .map(entry => entry[0]);
      
      commit('setTopCodes', sortedCodes.slice(0, 3));
      
      // 保存到本地存储
      localStorage.setItem('hollandCode', JSON.stringify(sortedCodes.slice(0, 3)));
      
      // 设置为结果页面
      commit('setCurrentStep', 'result');
    }
  },
  
  getters: {
    // 获取当前步骤
    currentStep(state) {
      return state.hollandTest.currentStep;
    },
    
    // 获取当前问题索引
    currentQuestionIndex(state) {
      return state.hollandTest.currentQuestionIndex;
    },
    
    // 获取当前答案
    currentAnswer(state) {
      const index = state.hollandTest.currentQuestionIndex;
      return state.hollandTest.answers[index] || '';
    },
    
    // 获取所有答案
    allAnswers(state) {
      return state.hollandTest.answers;
    },
    
    // 获取测评结果
    testResults(state) {
      return state.hollandTest.results;
    },
    
    // 获取排序后的前三个代码
    topThreeCodes(state) {
      return state.hollandTest.topCodes;
    }
  }
})

export default store