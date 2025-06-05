<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h2>职业兴趣问答平台</h2>
        <p>AI驱动的个性化职业测评</p>
      </div>
      
      <el-form :model="loginForm" :rules="rules" ref="loginFormRef" class="login-form">
        <el-form-item prop="username">
          <el-input 
            v-model="loginForm.username" 
            placeholder="用户名" 
            prefix-icon="User"
          ></el-input>
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="密码" 
            prefix-icon="Lock"
            @keyup.enter="handleLogin"
          ></el-input>
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            :loading="loading" 
            class="login-button" 
            @click="handleLogin"
          >登录</el-button>
        </el-form-item>
        
        <div class="login-options">
          <el-checkbox v-model="rememberMe">记住我</el-checkbox>
          <router-link to="/register">注册账号</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

export default {
  name: 'Login',
  setup() {
    const store = useStore()
    const router = useRouter()
    const loginFormRef = ref(null)
    
    const loginForm = reactive({
      username: '',
      password: ''
    })
    
    const rules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
      ]
    }
    
    const rememberMe = ref(false)
    const loading = computed(() => store.state.loading)
    
    // 从本地存储中恢复用户名
    onMounted(() => {
      const savedUsername = localStorage.getItem('rememberedUsername')
      if (savedUsername) {
        loginForm.username = savedUsername
        rememberMe.value = true
      }
    })
    
    // const handleLogin = () => {
    //   loginFormRef.value.validate(async (valid) => {
    //     if (!valid) return
    //
    //     try {
    //       await store.dispatch('login', loginForm)
    //
    //       // 如果选择记住我，保存用户名到本地存储
    //       if (rememberMe.value) {
    //         localStorage.setItem('rememberedUsername', loginForm.username)
    //       } else {
    //         localStorage.removeItem('rememberedUsername')
    //       }
    //
    //       ElMessage.success('登录成功')
    //       router.push('/student/dashboard')
    //     } catch (error) {
    //       ElMessage.error(error.response?.data?.message || '登录失败，请检查用户名和密码')
    //     }
    //   })
    // }
    const handleLogin = () => {
      loginFormRef.value.validate(async (valid) => {
        if (!valid) return

        try {
          // 模拟网络延迟
          await new Promise(resolve => setTimeout(resolve, 1000))

          // 模拟不同角色的登录逻辑
          if (loginForm.username && loginForm.password === '123456') {
            // 模拟保存用户名
            if (rememberMe.value) {
              localStorage.setItem('rememberedUsername', loginForm.username)
            } else {
              localStorage.removeItem('rememberedUsername')
            }
            
            // 根据用户名判断角色并跳转到相应页面
            let role = ''
            let redirectPath = ''
            
            if (loginForm.username === 'admin') {
              role = 'ADMIN'
              redirectPath = '/home'
            } else if (loginForm.username === 'teacher') {
              role = 'TEACHER'
              redirectPath = '/home' // 暂时使用学生页面，实际项目中应该有教师页面
            } else {
              role = 'STUDENT'
              redirectPath = '/home'
            }
            
            ElMessage.success('登录成功')
            store.commit('setUser', { 
              username: loginForm.username,
              role: role
            })
            router.push(redirectPath).then(() => {
              console.log('✅ 页面跳转成功')
            }).catch(err => {
              console.error('❌ 路由跳转失败：', err)
            })
          } else {
            ElMessage.error('用户名或密码错误')
          }
        } catch (error) {
          ElMessage.error('模拟登录异常，请稍后再试')
        }
      })
    }

    return {
      loginFormRef,
      loginForm,
      rules,
      rememberMe,
      loading,
      handleLogin
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  width: 100vw;
  position: absolute; /* 强制定位 */
  top: 0;
  left: 0;
  background: linear-gradient(135deg, #a3c791 0%, #b8cc8b 50%, #ddd27f 100%);
}

.login-box {
  width: 400px;
  padding: 40px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-header h2 {
  font-size: 28px;
  color: #333;
  margin-bottom: 10px;
}

.login-header p {
  font-size: 16px;
  color: #666;
}

.login-form {
  margin-top: 20px;
}

.login-button {
  width: 100%;
  padding: 12px 0;
  font-size: 16px;
}

.login-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 15px;
}

.login-options a {
  color: #409eff;
  text-decoration: none;
}
</style>
